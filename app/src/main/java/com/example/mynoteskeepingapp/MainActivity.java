package com.example.mynoteskeepingapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.example.mynoteskeepingapp.Adapter.NotesAdapter;
import com.example.mynoteskeepingapp.activity.InsertNotesActivity;
import com.example.mynoteskeepingapp.activity.TrashActivity;
import com.example.mynoteskeepingapp.model.Notes;
import com.example.mynoteskeepingapp.viewmodel.BackupViewModel;
import com.example.mynoteskeepingapp.viewmodel.NotesViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;
import androidx.appcompat.view.ActionMode;

public class MainActivity extends AppCompatActivity implements NotesAdapter.OnSelectionChangedListener {
    private androidx.appcompat.view.ActionMode actionMode;
    NotesViewModel notesViewModel;
    FloatingActionButton floatingActionButton;
    androidx.recyclerview.widget.RecyclerView recyclerView;
    NotesAdapter notesAdapter;

    TextView nofilter, hightolow, lowtohigh;
    List<Notes> allFilterNotes;
    private int currentFilter = 0;
    private String currentLayout = "grid";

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
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        currentLayout = prefs.getString("layout", "grid");
        loadData(0);
    }

    private void loadData(int filterType) {
        if (filterType == 0) {
            notesViewModel.getAllNotes.observe(this, notes -> {
                allFilterNotes = notes;
                setNotesAdapter(notes);
            });
        } else if (filterType == 1) {
            notesViewModel.highToLow.observe(this, notes -> {
                allFilterNotes = notes;
                setNotesAdapter(notes);
            });
        } else if (filterType == 2) {
            notesViewModel.lowToHigh.observe(this, notes -> {
                allFilterNotes = notes;
                setNotesAdapter(notes);
            });
        }
    }

    public void setNotesAdapter(List<Notes> notes) {
        if (currentLayout.equals("grid")) {
            // Grid: 2 cột, kiểu staggered (so le)
            recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
        } else {
            // List: 1 cột, LinearLayoutManager
            recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
        }
        notesAdapter = new NotesAdapter(MainActivity.this, notes, (note, position) -> {
            note.isPinned = !note.isPinned;
            notesViewModel.updateNote(note);
            loadData(currentFilter);
        });
        notesAdapter.setOnSelectionChangedListener(this);
        recyclerView.setAdapter(notesAdapter);
    }

    public void startActionMode() {
        if (actionMode != null) return;
        actionMode = startSupportActionMode(new androidx.appcompat.view.ActionMode.Callback() {
            @Override
            public boolean onCreateActionMode(ActionMode mode, Menu menu) {
                mode.getMenuInflater().inflate(R.menu.menu_multi_select, menu);

                // Tô màu trắng cho tất cả icon
                for (int i = 0; i < menu.size(); i++) {
                    MenuItem item = menu.getItem(i);
                    Drawable icon = item.getIcon();
                    if (icon != null) {
                        icon = DrawableCompat.wrap(icon);
                        DrawableCompat.setTint(icon, Color.WHITE);
                        item.setIcon(icon);
                    }
                }
                return true;
            }

            @Override
            public boolean onPrepareActionMode(androidx.appcompat.view.ActionMode mode, Menu menu) {
                return false;
            }

            @Override
            public boolean onActionItemClicked(androidx.appcompat.view.ActionMode mode, MenuItem item) {
                List<Notes> selected = notesAdapter.getSelectedNotes();
                if (selected.isEmpty()) return true;
                int id = item.getItemId();
                if (id == R.id.action_pin_selected) {
                    for (Notes note : selected) {
                        note.isPinned = true;
                        notesViewModel.updateNote(note);
                    }
                    loadData(currentFilter);
                    mode.finish();
                    return true;
                } else if (id == R.id.action_move_selected) {
                    //List<Notes> selected = notesAdapter.getSelectedNotes();
                    if (selected.isEmpty()) return true;

                    // Tạo nội dung chia sẻ từ các ghi chú đã chọn
                    StringBuilder shareContent = new StringBuilder();
                    for (Notes note : selected) {
                        shareContent.append("📌 ").append(note.notesTitle).append("\n");
                        if (note.notesSubTitle != null && !note.notesSubTitle.isEmpty()) {
                            shareContent.append("✏️ ").append(note.notesSubTitle).append("\n");
                        }
                        shareContent.append("📝 ").append(note.notes).append("\n");
                        shareContent.append("📅 ").append(note.notesDate).append("\n");
                        shareContent.append("────────────────────\n\n");
                    }

                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    shareIntent.putExtra(Intent.EXTRA_TEXT, shareContent.toString());
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Chia sẻ ghi chú từ My Notes App");
                    startActivity(Intent.createChooser(shareIntent, "Chia sẻ qua"));

                    mode.finish(); // thoát chế độ chọn sau khi chia sẻ
                    return true;
                } else if (id == R.id.action_delete_selected) {
                    showDeleteConfirmation(selected);
                    return true;
                }
                return false;
            }

            @Override
            public void onDestroyActionMode(androidx.appcompat.view.ActionMode mode) {
                actionMode = null;
                notesAdapter.setMultiSelectMode(false);
            }
        });
        notesAdapter.setMultiSelectMode(true);
    }
    private void showDeleteConfirmation(List<Notes> selectedNotes) {
        new AlertDialog.Builder(this)
                .setTitle("Xoá ghi chú")
                .setMessage("Bạn có chắc muốn xoá " + selectedNotes.size() + " ghi chú? (sẽ được chuyển vào thùng rác)")
                .setPositiveButton("Xoá", (dialog, which) -> {
                    BackupViewModel backupViewModel = new ViewModelProvider.AndroidViewModelFactory(getApplication()).create(BackupViewModel.class);
                    for (Notes note : selectedNotes) {
                        notesViewModel.deleteNoteWithBackup(note, backupViewModel);
                    }
                    loadData(currentFilter);
                    if (actionMode != null) actionMode.finish();
                    Toast.makeText(this, "Đã xoá " + selectedNotes.size() + " ghi chú", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    @Override
    public void onSelectionChanged(int count) {
        if (actionMode != null) {
            actionMode.setTitle(count + " selected");
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.search_notes, menu);
        MenuItem searchItem = menu.findItem(R.id.app_bar_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView != null) {
            searchView.setQueryHint("Search Notes here...");
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) { return false; }
                @Override
                public boolean onQueryTextChange(String newText) {
                    notesFilter(newText);
                    return false;
                }
            });
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_trash) {
            startActivity(new Intent(MainActivity.this, TrashActivity.class));
            return true;
        } else if (id == R.id.action_grid) {
            if (!currentLayout.equals("grid")) {
                currentLayout = "grid";
                loadData(currentFilter); // reload lại dữ liệu, setNotesAdapter sẽ dùng grid
                Toast.makeText(this, "Chế độ lưới (2 cột)", Toast.LENGTH_SHORT).show();
            }
            SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("layout", "grid");
            editor.apply();
            return true;
        } else if (id == R.id.action_list) {
            if (!currentLayout.equals("list")) {
                currentLayout = "list";
                loadData(currentFilter);
                Toast.makeText(this, "Chế độ danh sách (1 cột)", Toast.LENGTH_SHORT).show();
            }
            SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("layout", "list");
            editor.apply();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void notesFilter(String newText) {
        ArrayList<Notes> filterNotes = new ArrayList<>();
        for (Notes note : allFilterNotes) {
            if (note.notesTitle.toLowerCase().contains(newText.toLowerCase()) ||
                    note.notesSubTitle.toLowerCase().contains(newText.toLowerCase())) {
                filterNotes.add(note);
            }
        }
        if (notesAdapter != null) notesAdapter.searchNotes(filterNotes);
    }
}