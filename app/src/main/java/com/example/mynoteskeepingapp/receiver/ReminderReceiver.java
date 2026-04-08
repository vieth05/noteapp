package com.example.mynoteskeepingapp.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String TAG = "REMINDER_RECEIVER";

    @Override
    public void onReceive(Context context, Intent intent) {
        // Log rõ ràng
        Log.e(TAG, "=========================================");
        Log.e(TAG, "🔥🔥🔥 RECEIVER CALLED AT: " + System.currentTimeMillis());
        Log.e(TAG, "🔥🔥🔥 TIME: " + new java.util.Date());
        Log.e(TAG, "=========================================");

        // Hiển thị Toast để test (cách chắc chắn nhất)
        Toast.makeText(context, "REMINDER TRIGGERED!", Toast.LENGTH_LONG).show();

        int noteId = intent.getIntExtra("NOTE_ID", -1);
        String title = intent.getStringExtra("NOTE_TITLE");
        String subtitle = intent.getStringExtra("NOTE_SUBTITLE");

        Log.e(TAG, "Note ID: " + noteId);
        Log.e(TAG, "Title: " + title);

        // Hiển thị notification
        showNotification(context, noteId, title, subtitle);
    }

    private void showNotification(Context context, int noteId, String title, String subtitle) {
        Log.e(TAG, "Showing notification for: " + title);

        android.app.NotificationManager manager = (android.app.NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);

        Intent intent = new Intent(context, com.example.mynoteskeepingapp.MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getActivity(
                context,
                noteId,
                intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE
        );

        androidx.core.app.NotificationCompat.Builder builder =
                new androidx.core.app.NotificationCompat.Builder(context, "reminder_channel")
                        .setSmallIcon(com.example.mynoteskeepingapp.R.drawable.baseline_check_24)
                        .setContentTitle("📝 " + title)
                        .setContentText(subtitle != null && !subtitle.isEmpty() ? subtitle : "Time to check your note!")
                        .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent);

        if (manager != null) {
            manager.notify(noteId, builder.build());
            Log.e(TAG, "Notification sent! ID: " + noteId);
        } else {
            Log.e(TAG, "Notification Manager is NULL!");
        }
    }
}