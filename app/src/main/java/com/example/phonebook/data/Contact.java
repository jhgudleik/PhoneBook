package com.example.phonebook.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Контакт телефонной книги. Хранится в таблице {@code contacts} базы данных Room.
 */
@Entity(tableName = "contacts")
public class Contact {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    private String name = "";

    private String phone;
    private String email;
    private String telegram;

    /**
     * Путь к файлу аватара во внутренней памяти приложения.
     * {@code null} — аватар не выбран, вместо него отображаются инициалы.
     */
    private String avatarPath;

    public Contact() {
    }

    /** Вспомогательный конструктор для заполнения поля (Room использует конструктор без параметров). */
    @Ignore
    public Contact(@NonNull String name,
                   @Nullable String phone,
                   @Nullable String email,
                   @Nullable String telegram,
                   @Nullable String avatarPath) {        this.name = name;
        this.phone = phone;
        this.email = email;
        this.telegram = telegram;
        this.avatarPath = avatarPath;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    public void setName(@NonNull String name) {
        this.name = name;
    }

    @Nullable
    public String getPhone() {
        return phone;
    }

    public void setPhone(@Nullable String phone) {
        this.phone = phone;
    }

    @Nullable
    public String getEmail() {
        return email;
    }

    public void setEmail(@Nullable String email) {
        this.email = email;
    }

    @Nullable
    public String getTelegram() {
        return telegram;
    }

    public void setTelegram(@Nullable String telegram) {
        this.telegram = telegram;
    }

    @Nullable
    public String getAvatarPath() {
        return avatarPath;
    }

    public void setAvatarPath(@Nullable String avatarPath) {
        this.avatarPath = avatarPath;
    }

    /**
     * Инициалы для отображения, когда аватар не задан (например, «ИП»).
     */
    @NonNull
    public String getInitials() {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return "?";
        }
        StringBuilder initials = new StringBuilder();
        initials.append(Character.toUpperCase(trimmed.charAt(0)));
        String[] parts = trimmed.split("\\s+");
        if (parts.length > 1 && !parts[1].isEmpty()) {
            initials.append(Character.toUpperCase(parts[1].charAt(0)));
        }
        return initials.toString();
    }

    /**
     * Используется поиском по контактам (имя, телефон, email, telegram).
     */
    public boolean matches(@NonNull String query) {
        String q = query.trim();
        if (q.isEmpty()) {
            return true;
        }
        String lower = q.toLowerCase(java.util.Locale.getDefault());
        return contains(name, lower)
                || contains(phone, lower)
                || contains(email, lower)
                || contains(telegram, lower);
    }

    private static boolean contains(@Nullable String value, @NonNull String lowerQuery) {
        return value != null && value.toLowerCase(java.util.Locale.getDefault()).contains(lowerQuery);
    }
}
