package com.example.mynoteskeepingapp.Dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.mynoteskeepingapp.model.Notes;
import java.util.List;

@Dao
public interface NotesDao {
    @Query("SELECT * FROM Notes_Database")
    LiveData<List<Notes>> getAllNotes();

    @Query("SELECT * FROM Notes_Database ORDER BY notes_priority DESC")
    LiveData<List<Notes>> highToLow();

    @Query("SELECT * FROM Notes_Database ORDER BY notes_priority ASC")
    LiveData<List<Notes>> lowToHigh();

    @Insert
    void insertNotes(Notes... notes);

    @Query("DELETE FROM Notes_Database WHERE Notes_Database.id=:id")
    void deleteNotes(int id);

    @Update
    void updateNotes(Notes notes);

    // ========== THÊM MỚI CHO REMINDER ==========
    @Query("SELECT * FROM Notes_Database WHERE reminder_active = 1 AND reminder_time > 0 AND reminder_time > :currentTime")
    LiveData<List<Notes>> getActiveReminders(long currentTime);

    @Query("SELECT * FROM Notes_Database WHERE reminder_active = 1 AND reminder_time > 0")
    List<Notes> getAllActiveRemindersSync(); // Dùng cho Worker

    @Query("UPDATE Notes_Database SET reminder_active = 0 WHERE id = :noteId")
    void deactivateReminder(int noteId);
    @Query("SELECT * FROM Notes_Database WHERE id = :id")
    Notes getNoteById(int id);
}