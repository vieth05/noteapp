package com.example.mynoteskeepingapp.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.mynoteskeepingapp.model.BackupNote;
import com.example.mynoteskeepingapp.repository.BackupRepository;
import java.util.List;

public class BackupViewModel extends AndroidViewModel {
    private BackupRepository repository;
    private LiveData<List<BackupNote>> allBackups;

    public BackupViewModel(@NonNull Application application) {
        super(application);
        repository = new BackupRepository(application);
        allBackups = repository.getAllBackups();
    }

    public LiveData<List<BackupNote>> getAllBackups() { return allBackups; }
    public void insertBackup(BackupNote backupNote) { repository.insertBackup(backupNote); }
    public void deleteBackup(int backupId) { repository.deleteBackup(backupId); }
}