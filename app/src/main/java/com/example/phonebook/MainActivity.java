package com.example.phonebook;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.phonebook.data.AppDatabase;
import com.example.phonebook.data.Contact;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Главный экран: список контактов из базы Room, поиск и кнопка добавления.
 */
public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CALL_PERMISSION = 1001;

    private AppDatabase database;
    private ContactAdapter adapter;
    private TextView emptyText;

    /** Номер, ожидающий звонка после получения разрешения CALL_PHONE. */
    private Uri pendingCallUri;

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
        adapter = new ContactAdapter(this, this::showContactActions);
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

    /**
     * Диалог действий по контакту: позвонить / редактировать / отмена.
     */
    private void showContactActions(@NonNull Contact contact) {
        String phone = contact.getPhone() == null ? "" : contact.getPhone().trim();

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this)
                .setTitle(contact.getName())
                .setMessage(phone.isEmpty() ? getString(R.string.phone_missing) : phone)
                .setPositiveButton(R.string.call, (dialog, which) -> placeCall(phone))
                .setNeutralButton(R.string.edit, (dialog, which) -> openContact(contact))
                .setNegativeButton(R.string.cancel, null);

        AlertDialog dialog = builder.show();
        if (phone.isEmpty()) {
            // Нечего набирать — блокируем кнопку звонка.
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
        }
    }

    /**
     * Вызывает номер стандартными средствами телефона:
     * с разрешением CALL_PHONE — прямой вызов (ACTION_CALL),
     * без него — системный набор номера (ACTION_DIAL).
     */
    private void placeCall(@NonNull String phone) {
        String digits = phone.replaceAll("[^0-9+*#]", "");
        if (digits.isEmpty()) {
            return;
        }
        Uri uri = Uri.fromParts("tel", digits, null);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {
            startCall(new Intent(Intent.ACTION_CALL, uri));
        } else {
            pendingCallUri = uri;
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE},
                    REQUEST_CALL_PERMISSION);
        }
    }

    private void startCall(@NonNull Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.call_error, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_CALL_PERMISSION || pendingCallUri == null) {
            return;
        }
        Uri uri = pendingCallUri;
        pendingCallUri = null;

        boolean granted = grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        if (granted) {
            startCall(new Intent(Intent.ACTION_CALL, uri));
        } else {
            // Пользователь отказал в доступе — хотя бы открываем набор номера.
            startCall(new Intent(Intent.ACTION_DIAL, uri));
        }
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
