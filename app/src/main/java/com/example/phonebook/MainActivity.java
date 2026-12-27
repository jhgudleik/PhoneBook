package com.example.phonebook;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.phonebook.data.AppDatabase;
import com.example.phonebook.data.Contact;

import java.util.ArrayList;
import java.util.List;

/**
 * Главный экран: список контактов из базы Room, поиск и кнопка добавления.
 */
public class MainActivity extends AppCompatActivity {

    private AppDatabase database;
    private ContactAdapter adapter;
    private TextView emptyText;

    /** Полный список контактов из БД; отображается с учётом поискового фильтра. */
    private final List<Contact> allContacts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        database = AppDatabase.getInstance(this);
        emptyText = findViewById(R.id.emptyText);

        RecyclerView recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactAdapter(this, this::openContact);
        recycler.setAdapter(adapter);

        findViewById(R.id.fabAdd).setOnClickListener(v -> openContact(null));

        EditText searchInput = findViewById(R.id.searchInput);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Room уведомит наблюдателя при любом изменении таблицы contacts.
        database.contactDao().getAll().observe(this, contacts -> {
            allContacts.clear();
            if (contacts != null) {
                allContacts.addAll(contacts);
            }
            applyFilter(searchInput.getText().toString());
        });
    }

    private void openContact(Contact contact) {
        Intent intent = new Intent(this, ContactActivity.class);
        if (contact != null) {
            intent.putExtra(ContactActivity.EXTRA_CONTACT_ID, contact.getId());
        }
        startActivity(intent);
    }

    /** Фильтрует список по строке поиска и обновляет пустое состояние. */
    private void applyFilter(String query) {
        List<Contact> visible = new ArrayList<>();
        String trimmed = query.trim();
        for (Contact contact : allContacts) {
            if (contact.matches(trimmed)) {
                visible.add(contact);
            }
        }
        adapter.setContacts(visible);

        if (visible.isEmpty()) {
            emptyText.setText(allContacts.isEmpty()
                    ? R.string.empty_contacts
                    : R.string.empty_search);
            emptyText.setVisibility(View.VISIBLE);
        } else {
            emptyText.setVisibility(View.GONE);
        }
    }
}
