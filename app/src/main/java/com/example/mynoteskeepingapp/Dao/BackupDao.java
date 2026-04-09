package com.example.mynoteskeepingapp.Dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.mynoteskeepingapp.model.BackupNote;
import java.util.List;

@Dao
public interface BackupDao {
    @Insert
    void insertBackup(BackupNote backupNote);

    @Query("SELECT * FROM backup_notes ORDER BY deleted_time DESC")
    LiveData<List<BackupNote>> getAllBackups();

    @Query("DELETE FROM backup_notes WHERE id = :backupId")
    void deleteBackup(int backupId);
}