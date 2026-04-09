package com.example.mynoteskeepingapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.Window;
import android.widget.SearchView;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.example.mynoteskeepingapp.Adapter.NotesAdapter;
import com.example.mynoteskeepingapp.activity.InsertNotesActivity;
import com.example.mynoteskeepingapp.activity.TrashActivity;
import com.example.mynoteskeepingapp.model.Notes;
import com.example.mynoteskeepingapp.viewmodel.NotesViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    NotesViewModel notesViewModel;
    FloatingActionButton floatingActionButton;
    androidx.recyclerview.widget.RecyclerView recyclerView;
    NotesAdapter notesAdapter;

    TextView nofilter, hightolow, lowtohigh;
    List<Notes> allFilterNotes;
    private int currentFilter = 0; // 0: No Filter, 1: High to Low, 2: Low to High

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        Window window = getWindow();
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.status_bar_color));
        WindowInsetsControllerCompat windowInsetsController = ViewCompat.getWindowInsetsController(window.getDecorView());
        if (windowInsetsController != null) {
            windowInsetsController.setAppearanceLightStatusBars(false);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        nofilter = findViewById(R.id.noFilter);
        hightolow = findViewById(R.id.highToLow);
        lowtohigh = findViewById(R.id.lowToHigh);

        recyclerView = findViewById(R.id.notesRecycler);
        notesViewModel = new ViewModelProvider.AndroidViewModelFactory(MainActivity.this.getApplication())
                .create(NotesViewModel.class);

        // Set up filter buttons
        nofilter.setOnClickListener(v -> {
            currentFilter = 0;
            loadData(0);
            nofilter.setBackgroundResource(R.drawable.filter_selected_shape);
            hightolow.setBackgroundResource(R.drawable.filter_btn_shape);
            lowtohigh.setBackgroundResource(R.drawable.filter_btn_shape);
        });

        hightolow.setOnClickListener(v -> {
            currentFilter = 1;
            loadData(1);
            nofilter.setBackgroundResource(R.drawable.filter_btn_shape);
            hightolow.setBackgroundResource(R.drawable.filter_selected_shape);
            lowtohigh.setBackgroundResource(R.drawable.filter_btn_shape);
        });

        lowtohigh.setOnClickListener(v -> {
            currentFilter = 2;
            loadData(2);
            nofilter.setBackgroundResource(R.drawable.filter_btn_shape);
            hightolow.setBackgroundResource(R.drawable.filter_btn_shape);
            lowtohigh.setBackgroundResource(R.drawable.filter_selected_shape);
        });

        floatingActionButton = findViewById(R.id.notesAddBtn);
        floatingActionButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, InsertNotesActivity.class))
        );

        // Load default data (No Filter)
        loadData(0);
    }

    private void loadData(int filterType) {
        if (filterType == 0) {
            notesViewModel.getAllNotes.observe(this, new Observer<List<Notes>>() {
                @Override
                public void onChanged(List<Notes> notes) {
                    allFilterNotes = notes;
                    setNotesAdapter(notes);
                }
            });
        } else if (filterType == 1) {
            notesViewModel.highToLow.observe(this, new Observer<List<Notes>>() {
                @Override
                public void onChanged(List<Notes> notes) {
                    allFilterNotes = notes;
                    setNotesAdapter(notes);
                }
            });
        } else if (filterType == 2) {
            notesViewModel.lowToHigh.observe(this, new Observer<List<Notes>>() {
                @Override
                public void onChanged(List<Notes> notes) {
                    allFilterNotes = notes;
                    setNotesAdapter(notes);
                }
            });
        }
    }

    public void setNotesAdapter(List<Notes> notes) {
        recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        // Tạo adapter với callback xử lý ghim
        notesAdapter = new NotesAdapter(MainActivity.this, notes, new NotesAdapter.OnPinClickListener() {
            @Override
            public void onPinClick(Notes note, int position) {
                // Đảo trạng thái ghim
                note.isPinned = !note.isPinned;
                notesViewModel.updateNote(note);
                // Reload dữ liệu theo filter hiện tại
                loadData(currentFilter);
            }
        });
        recyclerView.setAdapter(notesAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.search_notes, menu);
        MenuItem menuItem = menu.findItem(R.id.app_bar_search);
        SearchView searchView = (SearchView) menuItem.getActionView();
        if (searchView != null) {
            searchView.setQueryHint("Search Notes here...");
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    return false;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    notesFilter(newText);
                    return false;
                }
            });
        }
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_trash) {
            startActivity(new Intent(MainActivity.this, TrashActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void notesFilter(String newText) {
        ArrayList<Notes> filterNotes = new ArrayList<>();
        for (Notes notes : this.allFilterNotes) {
            if (notes.notesTitle.toLowerCase().contains(newText.toLowerCase()) ||
                    notes.notesSubTitle.toLowerCase().contains(newText.toLowerCase())) {
                filterNotes.add(notes);
            }
        }
        if (notesAdapter != null) {
            notesAdapter.searchNotes(filterNotes);
        }
    }
}