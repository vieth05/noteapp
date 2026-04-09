package com.example.mynoteskeepingapp.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mynoteskeepingapp.R;
import com.example.mynoteskeepingapp.Adapter.TrashNotesAdapter;
import com.example.mynoteskeepingapp.model.BackupNote;
import com.example.mynoteskeepingapp.model.Notes;
import com.example.mynoteskeepingapp.viewmodel.BackupViewModel;
import com.example.mynoteskeepingapp.viewmodel.NotesViewModel;

public class TrashActivity extends AppCompatActivity implements TrashNotesAdapter.OnTrashItemClickListener {

    private RecyclerView recyclerView;
    private TextView emptyText;
    private TrashNotesAdapter adapter;
    private BackupViewModel backupViewModel;
    private NotesViewModel notesViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trash);

        Toolbar toolbar = findViewById(R.id.trash_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.trashRecycler);
        emptyText = findViewById(R.id.emptyTrashText);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        backupViewModel = new ViewModelProvider.AndroidViewModelFactory(getApplication()).create(BackupViewModel.class);
        notesViewModel = new ViewModelProvider.AndroidViewModelFactory(getApplication()).create(NotesViewModel.class);

        backupViewModel.getAllBackups().observe(this, backupNotes -> {
            if (backupNotes == null || backupNotes.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                emptyText.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyText.setVisibility(View.GONE);
                if (adapter == null) {
                    adapter = new TrashNotesAdapter(backupNotes, this);
                    recyclerView.setAdapter(adapter);
                } else {
                    adapter.updateList(backupNotes);
                }
            }
        });
    }

    @Override
    public void onRestoreClick(BackupNote backupNote) {
        Notes restoredNote = new Notes();
        restoredNote.notesTitle = backupNote.notesTitle;
        restoredNote.notesSubTitle = backupNote.notesSubTitle;
        restoredNote.notesDate = backupNote.notesDate;
        restoredNote.notes = backupNote.notes;
        restoredNote.notesPriority = backupNote.notesPriority;
        //restoredNote.isPinned = false;
        notesViewModel.insertNote(restoredNote);
        backupViewModel.deleteBackup(backupNote.id);
        Toast.makeText(this, "Đã khôi phục", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeletePermanentClick(BackupNote backupNote) {
        backupViewModel.deleteBackup(backupNote.id);
        Toast.makeText(this, "Đã xoá vĩnh viễn", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}