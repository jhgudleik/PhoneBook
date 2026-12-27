package com.example.phonebook;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;

import com.example.phonebook.data.AppDatabase;
import com.example.phonebook.data.Contact;
import com.example.phonebook.data.ImageStore;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Экран добавления (contactId == -1) или редактирования контакта.
 */
public class ContactActivity extends AppCompatActivity {

    /** Дополнительный параметр: id редактируемого контакта, либо -1 для нового. */
    public static final String EXTRA_CONTACT_ID = "extra_contact_id";

    private static final long NEW_CONTACT = -1L;

    private AppDatabase database;
    private ExecutorService executor;

    private long contactId = NEW_CONTACT;
    private Contact existing;
    /** Путь к аватару, который уже сохранён в БД (null — аватара не было). */
    private String originalAvatarPath;
    /** Путь к аватару, выбранному пользователем в этой сессии. */
    private String chosenAvatarPath;
    /** true — выбранное фото уже привязано к контакту, удалять его в onDestroy нельзя. */
    private boolean avatarCommitted;

    private boolean contactLoaded;
    private boolean finishing;

    private TextView avatarInitials;
    private ShapeableImageView avatarImage;
    private EditText inputName;
    private EditText inputPhone;
    private EditText inputEmail;
    private EditText inputTelegram;
    private MaterialButton btnDelete;

    /** Выбор картинки из галереи (без разрешений — системный photo picker / GetContent). */
    private final ActivityResultLauncher<String> photoLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    onPhotoPicked(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact);

        database = AppDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();

        contactId = getIntent().getLongExtra(EXTRA_CONTACT_ID, NEW_CONTACT);

        setupToolbar();
        bindViews();
        setupButtons();

        if (contactId != NEW_CONTACT) {
            btnDelete.setVisibility(View.VISIBLE);
            observeContact();
        } else {
            showAvatarPreview(null, "?");
        }
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(contactId == NEW_CONTACT
                    ? R.string.new_contact
                    : R.string.edit_contact);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void bindViews() {
        avatarInitials = findViewById(R.id.avatarInitials);
        avatarImage = findViewById(R.id.avatarImage);
        inputName = findViewById(R.id.inputName);
        inputPhone = findViewById(R.id.inputPhone);
        inputEmail = findViewById(R.id.inputEmail);
        inputTelegram = findViewById(R.id.inputTelegram);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void setupButtons() {
        findViewById(R.id.btnPickPhoto).setOnClickListener(v -> photoLauncher.launch("image/*"));
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    /** Подписываемся на контакт из Room: данные придут, когда БД отдаст результат. */
    private void observeContact() {
        database.contactDao().getById(contactId).observe(this, new Observer<Contact>() {
            @Override
            public void onChanged(Contact contact) {
                if (contact == null || contactLoaded) {
                    return;
                }
                contactLoaded = true;
                existing = contact;
                originalAvatarPath = contact.getAvatarPath();

                inputName.setText(contact.getName());
                inputPhone.setText(contact.getPhone());
                inputEmail.setText(contact.getEmail());
                inputTelegram.setText(contact.getTelegram());

                Bitmap bitmap = ImageStore.load(originalAvatarPath, 256);
                showAvatarPreview(bitmap, bitmap == null ? contact.getInitials() : null);
            }
        });
    }

    private void onPhotoPicked(Uri uri) {
        executor.execute(() -> {
            String path = ImageStore.save(getApplicationContext(), uri);
            Bitmap preview = ImageStore.load(path, 256);
            runOnUiThread(() -> {
                if (isFinishing() || finishing) {
                    // Экран уже закрывается — сразу убираем лишний файл.
                    ImageStore.delete(path);
                    return;
                }
                if (path == null) {
                    Toast.makeText(ContactActivity.this, R.string.photo_error, Toast.LENGTH_SHORT).show();
                    return;
                }
                chosenAvatarPath = path;
                showAvatarPreview(preview, null);
            });
        });
    }

    /** Показывает фото-аватар, а при его отсутствии — круг с инициалами. */
    private void showAvatarPreview(Bitmap bitmap, String fallbackInitials) {
        if (bitmap != null) {
            avatarInitials.setVisibility(View.GONE);
            avatarImage.setVisibility(View.VISIBLE);
            avatarImage.setImageBitmap(bitmap);
        } else {
            avatarImage.setVisibility(View.GONE);
            avatarImage.setImageDrawable(null);
            avatarInitials.setVisibility(View.VISIBLE);
            if (fallbackInitials != null) {
                avatarInitials.setText(fallbackInitials);
            }
        }
    }

    private void save() {
        String name = inputName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            inputName.setError(getString(R.string.name_required));
            inputName.requestFocus();
            return;
        }

        Contact contact = existing != null ? existing : new Contact();
        contact.setName(name);
        contact.setPhone(trimToNull(inputPhone));
        contact.setEmail(trimToNull(inputEmail));
        contact.setTelegram(trimToNull(inputTelegram));

        String newAvatarPath = chosenAvatarPath != null ? chosenAvatarPath : originalAvatarPath;
        contact.setAvatarPath(newAvatarPath);
        avatarCommitted = true;
        finishing = true;

        final String previousAvatarPath = originalAvatarPath;
        executor.execute(() -> {
            if (existing != null) {
                database.contactDao().update(contact);
            } else {
                database.contactDao().insert(contact);
            }
            // Старый аватар больше не нужен, если он был заменён новым.
            if (previousAvatarPath != null && !previousAvatarPath.equals(newAvatarPath)) {
                ImageStore.delete(previousAvatarPath);
            }
            runOnUiThread(this::finish);
        });
    }

    private void confirmDelete() {
        String name = existing != null && existing.getName() != null
                ? existing.getName()
                : getString(R.string.new_contact);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, name))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    avatarCommitted = true;
                    finishing = true;
                    final String avatarPath = originalAvatarPath;
                    executor.execute(() -> {
                        database.contactDao().deleteById(contactId);
                        ImageStore.delete(avatarPath);
                        runOnUiThread(this::finish);
                    });
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onDestroy() {
        finishing = true;
        // Если выбранный так и не был сохранён — не оставляем мусор в памяти.
        if (!avatarCommitted && chosenAvatarPath != null) {
            final String path = chosenAvatarPath;
            executor.execute(() -> ImageStore.delete(path));
        }
        executor.shutdown();
        super.onDestroy();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private static String trimToNull(EditText field) {
        String value = field.getText().toString().trim();
        return value.isEmpty() ? null : value;
    }
}
