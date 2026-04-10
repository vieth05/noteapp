package com.example.mynoteskeepingapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.mynoteskeepingapp.model.BackupNote;
import com.example.mynoteskeepingapp.model.Notes;
import com.example.mynoteskeepingapp.repository.NotesRepository;

import java.util.List;

public class NotesViewModel extends AndroidViewModel {
    public NotesRepository repository;
    public LiveData<List<Notes>> getAllNotes;
    public LiveData<List<Notes>> highToLow;
    public LiveData<List<Notes>> lowToHigh;

    public NotesViewModel(@NonNull Application application) {
        super(application);
        repository = new NotesRepository(application);  // Initialize the class-level repository
        getAllNotes = repository.getAllNotesData();
        highToLow = repository.getHightolow();
        lowToHigh = repository.getLowtohigh();
    }

    public void insertNote(Notes notes) {
        repository.insertNotes(notes);
    }

    public void deleteNote(int id) {
        repository.deleteNotes(id);
    }

    public void updateNote(Notes notes) {
        repository.updateNotes(notes);
    }

    // Trong NotesViewModel.java
    public void deleteNoteWithBackup(Notes note, BackupViewModel backupViewModel) {
        BackupNote backup = new BackupNote();
        backup.originalId = note.id;
        backup.notesTitle = note.notesTitle;
        backup.notesSubTitle = note.notesSubTitle;
        backup.notesDate = note.notesDate;
        backup.notes = note.notes;
        backup.notesPriority = note.notesPriority;
        backup.deletedTime = System.currentTimeMillis();
        backupViewModel.insertBackup(backup);
        repository.deleteNotes(note.id);
    }
}
