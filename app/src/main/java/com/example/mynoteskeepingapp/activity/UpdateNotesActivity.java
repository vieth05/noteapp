package com.example.mynoteskeepingapp.activity;

import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.mynoteskeepingapp.R;
import com.example.mynoteskeepingapp.databinding.ActivityUpdateNotesBinding;
import com.example.mynoteskeepingapp.model.Notes;
import com.example.mynoteskeepingapp.utils.ReminderDialogHelper;
import com.example.mynoteskeepingapp.utils.ReminderScheduler;
import com.example.mynoteskeepingapp.viewmodel.NotesViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class UpdateNotesActivity extends AppCompatActivity {

    ActivityUpdateNotesBinding binding;
    String upTitle, upSubTitle, upPriority, upNote;
    NotesViewModel notesViewModel;
    int upId;

    // Biến cho reminder
    long reminderTime;
    boolean reminderActive;
    TextView tvReminderStatus;
    Button btnSetReminder;
    ImageView icReminder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityUpdateNotesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set Toolbar
        Toolbar toolbar = findViewById(R.id.update_toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Edit Note");
        }

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.status_bar_color));

        notesViewModel = new ViewModelProvider.AndroidViewModelFactory(
                UpdateNotesActivity.this.getApplication()
        ).create(NotesViewModel.class);

        // Lấy dữ liệu từ Intent
        upId = getIntent().getIntExtra("ID", 0);
        upTitle = getIntent().getStringExtra("TITLE");
        upSubTitle = getIntent().getStringExtra("SUBTITLE");
        upPriority = getIntent().getStringExtra("PRIORITY");
        upNote = getIntent().getStringExtra("NOTE");
        reminderTime = getIntent().getLongExtra("REMINDER_TIME", 0);
        reminderActive = getIntent().getBooleanExtra("REMINDER_ACTIVE", false);

        // Hiển thị dữ liệu
        binding.upNotesTitle.setText(upTitle);
        binding.upNotesSubTitle.setText(upSubTitle);
        binding.upNoteText.setText(upNote);

        // Hiển thị priority
        if(upPriority.equals("1")){
            binding.greenPriority.setImageResource(R.drawable.baseline_check_24);
        } else if(upPriority.equals("2")){
            binding.yellowPriority.setImageResource(R.drawable.baseline_check_24);
        } else if (upPriority.equals("3")) {
            binding.redPriority.setImageResource(R.drawable.baseline_check_24);
        }

        // Khởi tạo views cho reminder
        tvReminderStatus = findViewById(R.id.tvReminderStatus);
        btnSetReminder = findViewById(R.id.btnSetReminder);
        icReminder = findViewById(R.id.icReminder);

        // Hiển thị trạng thái reminder hiện tại
        if (reminderTime > 0 && reminderActive) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy - h:mm a", Locale.getDefault());
            String formattedTime = sdf.format(new Date(reminderTime));
            tvReminderStatus.setText("🔔 " + formattedTime);
            tvReminderStatus.setTextColor(ContextCompat.getColor(this, R.color.red));
            icReminder.setColorFilter(ContextCompat.getColor(this, R.color.red));
        } else {
            tvReminderStatus.setText("No reminder set");
            reminderTime = 0;
            reminderActive = false;
        }

        // Xử lý set reminder
        btnSetReminder.setOnClickListener(v -> {
            new ReminderDialogHelper(UpdateNotesActivity.this, new ReminderDialogHelper.OnReminderSetListener() {
                @Override
                public void onReminderSet(long timestamp) {
                    reminderTime = timestamp;
                    reminderActive = true;
                    SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy - h:mm a", Locale.getDefault());
                    String formattedTime = sdf.format(new Date(timestamp));
                    tvReminderStatus.setText("🔔 " + formattedTime);
                    tvReminderStatus.setTextColor(ContextCompat.getColor(UpdateNotesActivity.this, R.color.red));
                    icReminder.setColorFilter(ContextCompat.getColor(UpdateNotesActivity.this, R.color.red));

                    Toast.makeText(UpdateNotesActivity.this,
                            "Reminder set for " + formattedTime, Toast.LENGTH_LONG).show();
                }

                @Override
                public void onReminderCancelled() {
                    reminderTime = 0;
                    reminderActive = false;
                    tvReminderStatus.setText("No reminder set");
                    tvReminderStatus.setTextColor(ContextCompat.getColor(UpdateNotesActivity.this, R.color.black_og));
                    icReminder.setColorFilter(null);

                    Toast.makeText(UpdateNotesActivity.this, "Reminder cancelled", Toast.LENGTH_SHORT).show();
                }
            }).show();
        });

        // Xử lý chọn priority
        binding.greenPriority.setOnClickListener(v -> {
            upPriority = "1";
            binding.greenPriority.setImageResource(R.drawable.baseline_check_24);
            binding.yellowPriority.setImageResource(0);
            binding.redPriority.setImageResource(0);
        });

        binding.yellowPriority.setOnClickListener(v -> {
            upPriority = "2";
            binding.yellowPriority.setImageResource(R.drawable.baseline_check_24);
            binding.greenPriority.setImageResource(0);
            binding.redPriority.setImageResource(0);
        });

        binding.redPriority.setOnClickListener(v -> {
            upPriority = "3";
            binding.redPriority.setImageResource(R.drawable.baseline_check_24);
            binding.greenPriority.setImageResource(0);
            binding.yellowPriority.setImageResource(0);
        });

        // Xử lý nút update
        binding.updateNotesBtn.setOnClickListener(v -> {
            String updatedTitle = binding.upNotesTitle.getText().toString().trim();
            String updatedSubTitle = binding.upNotesSubTitle.getText().toString().trim();
            String updatedNotes = binding.upNoteText.getText().toString().trim();

            if (updatedTitle.isEmpty()) {
                Toast.makeText(this, "Please enter title", Toast.LENGTH_SHORT).show();
                return;
            }

            if (updatedNotes.isEmpty()) {
                Toast.makeText(this, "Please enter note content", Toast.LENGTH_SHORT).show();
                return;
            }

            updateNote(updatedTitle, updatedSubTitle, updatedNotes);
        });
    }

    private void updateNote(String updatedTitle, String updatedSubTitle, String updatedNotes) {
        Date date = new Date();
        CharSequence updatedDate = DateFormat.format("MMMM d, yyyy", date.getTime());

        Notes updatedNote = new Notes();
        updatedNote.id = upId;
        updatedNote.notesTitle = updatedTitle;
        updatedNote.notesSubTitle = updatedSubTitle;
        updatedNote.notesDate = updatedDate.toString();
        updatedNote.notes = updatedNotes;
        updatedNote.notesPriority = upPriority;
        updatedNote.reminderTime = reminderTime;
        updatedNote.reminderActive = reminderActive;

        notesViewModel.updateNote(updatedNote);

        // Khởi động reminder scheduler
        ReminderScheduler.scheduleReminderCheck(this);

        if (reminderTime > 0 && reminderActive) {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm - dd/MM/yyyy", Locale.getDefault());
            String timeStr = sdf.format(new Date(reminderTime));
            Toast.makeText(this, "✅ Note updated! Reminder at: " + timeStr, Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "✅ Note updated successfully!", Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.delete_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if(item.getItemId() == R.id.nt_delete){
            BottomSheetDialog sheetDialog = new BottomSheetDialog(UpdateNotesActivity.this, R.style.BottomSheetStyle);
            View view = LayoutInflater.from(UpdateNotesActivity.this).inflate(R.layout.delete_btn_sheet, (LinearLayout) findViewById(R.id.deleteSheet));
            sheetDialog.setContentView(view);
            sheetDialog.show();

            TextView yes = view.findViewById(R.id.delete_yes);
            TextView no = view.findViewById(R.id.delete_no);

            yes.setOnClickListener(v -> {
                notesViewModel.deleteNote(upId);
                Toast.makeText(this, "Note Deleted", Toast.LENGTH_SHORT).show();
                sheetDialog.dismiss();
                finish();
            });

            no.setOnClickListener(v -> {
                sheetDialog.dismiss();
            });
        } else if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}