package com.example.phonebook.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;

/**
 * Единственная точка доступа к базе данных Room (singleton).
 */
@Database(entities = {Contact.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract ContactDao contactDao();

    private static volatile AppDatabase instance;

    /**
     * При первом создании базы заполняем её демо-контактами,
     * чтобы список на экране сразу был не пустым.
     */
    private static final RoomDatabase.Callback SEED_CALLBACK = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            Executors.newSingleThreadExecutor().execute(() -> {
                AppDatabase database = instance;
                if (database == null) {
                    return;
                }
                ContactDao dao = database.contactDao();
                if (dao.count() == 0) {
                    dao.insertAll(sampleContacts());
                }
            });
        }
    };

    public static AppDatabase getInstance(@NonNull Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "phonebook.db")
                            .addCallback(SEED_CALLBACK)
                            .build();
                }
            }
        }
        return instance;
    }

    private static List<Contact> sampleContacts() {
        return Arrays.asList(
                new Contact("Иван Петров", "+7 912 345-67-89", "ivan.petrov@mail.ru", "@ivan_petrov", null),
                new Contact("Мария Сидорова", "+7 903 111-22-33", "maria.sidorova@gmail.com", "@maria_s", null),
                new Contact("Алексей Кузнецов", "+7 916 555-44-33", "a.kuznetsov@yandex.ru", "@alex_kuz", null),
                new Contact("Елена Волкова", "+7 925 777-88-99", "elena.volkova@bk.ru", "@elenavolkova", null),
                new Contact("Дмитрий Смирнов", "+7 999 200-30-40", "d.smirnov@list.ru", "@d_smirnov", null)
        );
    }
}
