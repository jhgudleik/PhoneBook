package com.example.phonebook.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * DAO контактов. LiveData автоматически уведомляет UI об изменениях таблицы.
 */
@Dao
public interface ContactDao {

    /** Вставляет контакт и возвращает его новый id. */
    @Insert
    long insert(Contact contact);

    @Insert
    void insertAll(List<Contact> contacts);

    @Update
    void update(Contact contact);

    @Query("DELETE FROM contacts WHERE id = :id")
    void deleteById(long id);

    /** Все контакты, отсортированные по имени (без учёта регистра). */
    @Query("SELECT * FROM contacts ORDER BY name COLLATE NOCASE ASC")
    LiveData<List<Contact>> getAll();

    /** Один контакт; наблюдение завершится после его удаления (emission = null). */
    @Query("SELECT * FROM contacts WHERE id = :id")
    LiveData<Contact> getById(long id);

    @Query("SELECT COUNT(*) FROM contacts")
    int count();
}
