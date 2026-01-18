package com.github.bibhassahu.contactmanager;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ContactDao {
    @Insert
    void insert(Contact contact);
    @Delete
    void delete(Contact contact);
    @Query("DELETE FROM contacts")
    void deleteAll();
    @Query("SELECT * FROM contacts ORDER BY timestamp DESC")
    List<Contact> getAllContacts();
    @Query("SELECT * FROM contacts WHERE name LIKE '%' || :searchQuery || '%' OR phone LIKE '%' || :searchQuery || '%' ORDER BY name ASC")
    List<Contact> searchContacts(String searchQuery);
}
