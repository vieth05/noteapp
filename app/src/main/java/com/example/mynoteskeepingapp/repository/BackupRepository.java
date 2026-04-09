package com.example.mynoteskeepingapp.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.mynoteskeepingapp.Dao.BackupDao;
import com.example.mynoteskeepingapp.database.NotesDatabase;
import com.example.mynoteskeepingapp.model.BackupNote;
import java.util.List;

public class BackupRepository {
    private BackupDao backupDao;
    private LiveData<List<BackupNote>> allBackups;

    public BackupRepository(Application application) {
        NotesDatabase db = NotesDatabase.getDatabaseInstance(application);
        backupDao = db.backupDao();
        allBackups = backupDao.getAllBackups();
    }

    public LiveData<List<BackupNote>> getAllBackups() { return allBackups; }
    public void insertBackup(BackupNote backupNote) { backupDao.insertBackup(backupNote); }
    public void deleteBackup(int backupId) { backupDao.deleteBackup(backupId); }
}