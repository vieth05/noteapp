package com.example.mynoteskeepingapp.utils;

import android.content.Context;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.example.mynoteskeepingapp.worker.ReminderWorker;
import java.util.concurrent.TimeUnit;

public class ReminderScheduler {

    private static final String REMINDER_WORK_NAME = "reminder_work";

    public static void scheduleReminderCheck(Context context) {
        PeriodicWorkRequest reminderWork = new PeriodicWorkRequest.Builder(
                ReminderWorker.class,
                15, TimeUnit.MINUTES  // 15 phút kiểm tra 1 lần
        )
                .build();

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                REMINDER_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                reminderWork
        );
    }
}