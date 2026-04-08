package com.example.mynoteskeepingapp.utils;

import android.app.Dialog;
import android.content.Context;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentActivity;

import com.example.mynoteskeepingapp.R;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class ReminderDialogHelper {

    private Context context;
    private OnReminderSetListener listener;
    private Calendar selectedDateTime;
    private TextView tvSelectedTime;
    private Dialog dialog;

    public interface OnReminderSetListener {
        void onReminderSet(long timestamp);
        void onReminderCancelled();
    }

    public ReminderDialogHelper(Context context, OnReminderSetListener listener) {
        this.context = context;
        this.listener = listener;
        this.selectedDateTime = Calendar.getInstance();
    }

    public void show() {
        // Tạo dialog
        dialog = new Dialog(context);
        dialog.setContentView(R.layout.dialog_reminder_picker);

        // Set kích thước dialog
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        // Ánh xạ views
        tvSelectedTime = dialog.findViewById(R.id.tvSelectedTime);
        Button btnSelectDate = dialog.findViewById(R.id.btnSelectDate);
        Button btnSelectTime = dialog.findViewById(R.id.btnSelectTime);
        Button btnSet = dialog.findViewById(R.id.btnSetReminder);
        Button btnCancel = dialog.findViewById(R.id.btnCancelReminder);

        // Hiển thị thời gian mặc định (hiện tại + 1 giờ)
        selectedDateTime.add(Calendar.HOUR_OF_DAY, 1);
        updateDisplayTime();

        // Xử lý chọn ngày
        btnSelectDate.setOnClickListener(v -> showDatePicker());

        // Xử lý chọn giờ
        btnSelectTime.setOnClickListener(v -> showTimePicker());

        // Xử lý nút Set
        btnSet.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReminderSet(selectedDateTime.getTimeInMillis());
            }
            if (dialog != null && dialog.isShowing()) {
                dialog.dismiss();
            }
        });

        // Xử lý nút Cancel
        btnCancel.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReminderCancelled();
            }
            if (dialog != null && dialog.isShowing()) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private void showDatePicker() {
        // Tạo DatePicker
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();

        // Xử lý khi chọn ngày
        datePicker.addOnPositiveButtonClickListener(selection -> {
            // Chuyển đổi từ UTC sang Local time
            Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            calendar.setTimeInMillis(selection);

            Calendar localCalendar = Calendar.getInstance();
            localCalendar.set(Calendar.YEAR, calendar.get(Calendar.YEAR));
            localCalendar.set(Calendar.MONTH, calendar.get(Calendar.MONTH));
            localCalendar.set(Calendar.DAY_OF_MONTH, calendar.get(Calendar.DAY_OF_MONTH));

            selectedDateTime.set(Calendar.YEAR, localCalendar.get(Calendar.YEAR));
            selectedDateTime.set(Calendar.MONTH, localCalendar.get(Calendar.MONTH));
            selectedDateTime.set(Calendar.DAY_OF_MONTH, localCalendar.get(Calendar.DAY_OF_MONTH));

            updateDisplayTime();
        });

        // Hiển thị DatePicker
        if (context instanceof FragmentActivity) {
            datePicker.show(((FragmentActivity) context).getSupportFragmentManager(), "DATE_PICKER");
        }
    }

    private void showTimePicker() {
        // Tạo TimePicker
        MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(selectedDateTime.get(Calendar.HOUR_OF_DAY))
                .setMinute(selectedDateTime.get(Calendar.MINUTE))
                .setTitleText("Select Time")
                .build();

        // Xử lý khi chọn giờ
        timePicker.addOnPositiveButtonClickListener(dialog -> {
            selectedDateTime.set(Calendar.HOUR_OF_DAY, timePicker.getHour());
            selectedDateTime.set(Calendar.MINUTE, timePicker.getMinute());
            updateDisplayTime();
        });

        // Hiển thị TimePicker
        if (context instanceof FragmentActivity) {
            timePicker.show(((FragmentActivity) context).getSupportFragmentManager(), "TIME_PICKER");
        }
    }

    private void updateDisplayTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d, yyyy - h:mm a", Locale.getDefault());
        tvSelectedTime.setText("Reminder: " + sdf.format(selectedDateTime.getTime()));
    }
}