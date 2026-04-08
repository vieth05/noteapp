package com.example.mynoteskeepingapp.activity;

import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import com.example.mynoteskeepingapp.R;
import com.example.mynoteskeepingapp.databinding.ActivityInsertNotesBinding;
import com.example.mynoteskeepingapp.model.Notes;
import com.example.mynoteskeepingapp.utils.ReminderDialogHelper;
import com.example.mynoteskeepingapp.utils.ReminderScheduler;
import com.example.mynoteskeepingapp.viewmodel.NotesViewModel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class InsertNotesActivity extends AppCompatActivity {

    ActivityInsertNotesBinding binding;
    String title, subTitle, notes;
    NotesViewModel notesViewModel;
    String priority = "1";

    // Biến cho reminder
    private long reminderTime = 0;
    private TextView tvReminderStatus;
    private Button btnSetReminder;
    private ImageView icReminder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityInsertNotesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set status bar
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.status_bar_color));

        // Khởi tạo ViewModel
        notesViewModel = new ViewModelProvider.AndroidViewModelFactory(
                InsertNotesActivity.this.getApplication()
        ).create(NotesViewModel.class);

        // Khởi tạo views cho reminder
        tvReminderStatus = findViewById(R.id.tvReminderStatus);
        btnSetReminder = findViewById(R.id.btnSetReminder);
        icReminder = findViewById(R.id.icReminder);

        // Xử lý chọn priority
        binding.greenPriority.setOnClickListener(v -> {
            priority = "1";
            binding.greenPriority.setImageResource(R.drawable.baseline_check_24);
            binding.yellowPriority.setImageResource(0);
            binding.redPriority.setImageResource(0);
        });

        binding.yellowPriority.setOnClickListener(v -> {
            priority = "2";
            binding.yellowPriority.setImageResource(R.drawable.baseline_check_24);
            binding.greenPriority.setImageResource(0);
            binding.redPriority.setImageResource(0);
        });

        binding.redPriority.setOnClickListener(v -> {
            priority = "3";
            binding.redPriority.setImageResource(R.drawable.baseline_check_24);
            binding.greenPriority.setImageResource(0);
            binding.yellowPriority.setImageResource(0);
        });

        // Xử lý set reminder
        btnSetReminder.setOnClickListener(v -> {
            new ReminderDialogHelper(InsertNotesActivity.this, new ReminderDialogHelper.OnReminderSetListener() {
                @Override
                public void onReminderSet(long timestamp) {
                    reminderTime = timestamp;
                    SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy - h:mm a", Locale.getDefault());
                    String formattedTime = sdf.format(new Date(timestamp));
                    tvReminderStatus.setText("🔔 " + formattedTime);
                    tvReminderStatus.setTextColor(ContextCompat.getColor(InsertNotesActivity.this, R.color.red));
                    icReminder.setColorFilter(ContextCompat.getColor(InsertNotesActivity.this, R.color.red));

                    Toast.makeText(InsertNotesActivity.this,
                            "Reminder set for " + formattedTime, Toast.LENGTH_LONG).show();
                }

                @Override
                public void onReminderCancelled() {
                    reminderTime = 0;
                    tvReminderStatus.setText("No reminder set");
                    tvReminderStatus.setTextColor(ContextCompat.getColor(InsertNotesActivity.this, R.color.black_og));
                    icReminder.setColorFilter(null);

                    Toast.makeText(InsertNotesActivity.this, "Reminder cancelled", Toast.LENGTH_SHORT).show();
                }
            }).show();
        });

        // Xử lý nút done
        binding.doneNotesBtn.setOnClickListener(v -> {
            title = binding.notesTitle.getText().toString().trim();
            subTitle = binding.notesSubtitle.getText().toString().trim();
            notes = binding.notesData.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter title", Toast.LENGTH_SHORT).show();
                return;
            }

            if (notes.isEmpty()) {
                Toast.makeText(this, "Please enter note content", Toast.LENGTH_SHORT).show();
                return;
            }

            CreateNotes(title, subTitle, notes);
        });
    }

    private void CreateNotes(String title, String subTitle, String notes) {
        Date date = new Date();
        CharSequence sequence = DateFormat.format("MMMM d, yyyy", date.getTime());

        Notes notes1 = new Notes();
        notes1.notesTitle = title;
        notes1.notesSubTitle = subTitle;
        notes1.notesDate = sequence.toString();
        notes1.notes = notes;
        notes1.notesPriority = priority;
        notes1.reminderTime = reminderTime;
        notes1.reminderActive = reminderTime > 0;

        notesViewModel.insertNote(notes1);

        // Khởi động reminder scheduler (chỉ cần 1 lần)
        ReminderScheduler.scheduleReminderCheck(this);

        if (reminderTime > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm - dd/MM/yyyy", Locale.getDefault());
            String timeStr = sdf.format(new Date(reminderTime));
            Toast.makeText(this, "✅ Note added! Reminder will notify at: " + timeStr, Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "✅ Note added successfully!", Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}