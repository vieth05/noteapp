package com.example.mynoteskeepingapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.example.mynoteskeepingapp.Adapter.NotesAdapter;
import com.example.mynoteskeepingapp.activity.InsertNotesActivity;
import com.example.mynoteskeepingapp.model.Notes;
import com.example.mynoteskeepingapp.viewmodel.NotesViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final int NOTIFICATION_PERMISSION_CODE = 1001;

    NotesViewModel notesViewModel;
    FloatingActionButton floatingActionButton;
    RecyclerView recyclerView;
    NotesAdapter notesAdapter;

    TextView nofilter,hightolow,lowtohigh;
    List<Notes> allFilterNotes;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String token = task.getResult();
                        if (token != null && !token.isEmpty()) {
                            Log.d("FCM_TOKEN", "✅ Token: " + token);
                            Toast.makeText(MainActivity.this, "Token: " + token, Toast.LENGTH_LONG).show();
                        } else {
                            Log.e("FCM_TOKEN", "❌ Token is null or empty");
                            Toast.makeText(MainActivity.this, "Token is null", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Exception e = task.getException();
                        Log.e("FCM_TOKEN", "❌ Failed to get token", e);
                        Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Window window = getWindow();
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.status_bar_color));
        // Optional: Set light or dark status bar icons
        WindowInsetsControllerCompat windowInsetsController = ViewCompat.getWindowInsetsController(window.getDecorView());
        if (windowInsetsController != null) {
            windowInsetsController.setAppearanceLightStatusBars(false); // false for light icons on dark background, true for dark icons on light background
        }

        nofilter = findViewById(R.id.noFilter);
        hightolow = findViewById(R.id.highToLow);
        lowtohigh = findViewById(R.id.lowToHigh);

        nofilter.setBackgroundResource(R.drawable.filter_selected_shape);

        recyclerView = findViewById(R.id.notesRecycler);
        notesViewModel = new ViewModelProvider.AndroidViewModelFactory(MainActivity.this.getApplication()).create(NotesViewModel.class);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        nofilter.setOnClickListener(v -> {
            loadData(0);
            nofilter.setBackgroundResource(R.drawable.filter_selected_shape);
            hightolow.setBackgroundResource(R.drawable.filter_btn_shape);
            lowtohigh.setBackgroundResource(R.drawable.filter_btn_shape);
        });
        hightolow.setOnClickListener(v -> {
            loadData(1);
            nofilter.setBackgroundResource(R.drawable.filter_btn_shape);
            hightolow.setBackgroundResource(R.drawable.filter_selected_shape);
            lowtohigh.setBackgroundResource(R.drawable.filter_btn_shape);
        });
        lowtohigh.setOnClickListener(v -> {
            loadData(2);
            nofilter.setBackgroundResource(R.drawable.filter_btn_shape);
            hightolow.setBackgroundResource(R.drawable.filter_btn_shape);
            lowtohigh.setBackgroundResource(R.drawable.filter_selected_shape);
        });

        floatingActionButton = findViewById(R.id.notesAddBtn);
        floatingActionButton.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this,InsertNotesActivity.class));
        });

        notesViewModel.getAllNotes.observe(this, new Observer<List<Notes>>() {
            @Override
            public void onChanged(List<Notes> notes) {
                allFilterNotes = notes;
                setNotesAdapter(notes);
            }
        });
        checkAndRequestNotificationPermission();


    }
    private void checkAndRequestNotificationPermission() {
        // Chỉ cần xin quyền trên Android 13 (API 33) trở lên
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                // Nếu chưa có quyền thì xin
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE
                );
            }
        }
    }

    // Xử lý kết quả sau khi người dùng chọn cho phép/từ chối
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
    private void loadData(int i) {
        if(i == 0){
            notesViewModel.getAllNotes.observe(this, new Observer<List<Notes>>() {
                @Override
                public void onChanged(List<Notes> notes) {
                    allFilterNotes = notes;
                    setNotesAdapter(notes);
                }
            });
        } else if (i == 1) {
            notesViewModel.highToLow.observe(this, new Observer<List<Notes>>() {
                @Override
                public void onChanged(List<Notes> notes) {
                    allFilterNotes = notes;
                    setNotesAdapter(notes);
                }
            });
        } else if (i == 2) {
            notesViewModel.lowToHigh.observe(this, new Observer<List<Notes>>() {
                @Override
                public void onChanged(List<Notes> notes) {
                    allFilterNotes = notes;
                    setNotesAdapter(notes);
                }
            });
        }
    }

    public void setNotesAdapter(List<Notes> notes){
        recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2,StaggeredGridLayoutManager.VERTICAL));
        notesAdapter = new NotesAdapter(MainActivity.this,notes);
        recyclerView.setAdapter(notesAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.search_notes, menu);
        MenuItem menuItem = menu.findItem(R.id.app_bar_search);
        SearchView searchView =(SearchView)menuItem.getActionView();
        assert searchView != null;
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
        return super.onCreateOptionsMenu(menu);
    }

    private void notesFilter(String newText) {
        ArrayList<Notes> filterNotes = new ArrayList<>();
        for (Notes notes: this.allFilterNotes) {
            if(notes.notesTitle.contains(newText) || notes.notesSubTitle.contains(newText)){
                filterNotes.add(notes);
            }
            this.notesAdapter.searchNotes(filterNotes);
        }
    }
}
