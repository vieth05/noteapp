package com.example.mynoteskeepingapp;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import com.example.mynoteskeepingapp.utils.NotificationHelper;
import com.example.mynoteskeepingapp.utils.ReminderScheduler;
import com.google.firebase.FirebaseApp;

public class MyApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Khởi tạo Firebase
        FirebaseApp.initializeApp(this);

        // Tạo notification channel cho Android 8.0 trở lên
        createNotificationChannel();

        // Tạo channel cho reminder (nếu NotificationHelper chưa có)
        NotificationHelper.createNotificationChannel(this);

        // Khởi động reminder scheduler để kiểm tra reminder định kỳ
        ReminderScheduler.scheduleReminderCheck(this);
    }

    /**
     * Tạo Notification Channel cho ứng dụng
     * Cần thiết cho Android 8.0 (API 26) trở lên
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Channel cho reminder
            NotificationChannel reminderChannel = new NotificationChannel(
                    "reminder_channel",
                    "Notes Reminder",
                    NotificationManager.IMPORTANCE_HIGH
            );
            reminderChannel.setDescription("Channel for note reminders");
            reminderChannel.enableVibration(true);
            reminderChannel.setVibrationPattern(new long[]{0, 500, 200, 500});

            // Channel cho FCM (Firebase)
            NotificationChannel fcmChannel = new NotificationChannel(
                    "fcm_channel",
                    "Push Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            fcmChannel.setDescription("Channel for push notifications from server");

            // Đăng ký các channel
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(reminderChannel);
                manager.createNotificationChannel(fcmChannel);
            }
        }
    }
}