package com.example.mynoteskeepingapp.worker;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.example.mynoteskeepingapp.database.NotesDatabase;
import com.example.mynoteskeepingapp.model.Notes;
import com.example.mynoteskeepingapp.utils.NotificationHelper;
import java.util.List;

public class ReminderWorker extends Worker {

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            // Lấy tất cả reminder còn hiệu lực
            List<Notes> reminders = NotesDatabase.getDatabaseInstance(getApplicationContext())
                    .notesDao()
                    .getAllActiveRemindersSync();

            long currentTime = System.currentTimeMillis();

            for (Notes note : reminders) {
                if (note.reminderTime > 0 && note.reminderActive && note.reminderTime <= currentTime) {
                    // Hiển thị notification
                    NotificationHelper.showReminderNotification(
                            getApplicationContext(),
                            note.notesTitle,
                            note.notesSubTitle
                    );

                    // Đánh dấu đã nhắc
                    NotesDatabase.getDatabaseInstance(getApplicationContext())
                            .notesDao()
                            .deactivateReminder(note.id);
                }
            }
            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.failure();
        }
    }
}