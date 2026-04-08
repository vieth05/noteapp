package com.example.mynoteskeepingapp.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Notes_Database")
public class Notes {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "notes_title")
    public String notesTitle;

    @ColumnInfo(name = "notes_subtitle")
    public String notesSubTitle;

    @ColumnInfo(name = "notes_date")
    public String notesDate;

    @ColumnInfo(name = "notes")
    public String notes;

    @ColumnInfo(name = "notes_priority")
    public String notesPriority;

    // ========== THÊM MỚI CHO REMINDER ==========
    @ColumnInfo(name = "reminder_time")
    public long reminderTime; // Timestamp của thời gian nhắc nhở (0 = không có reminder)

    @ColumnInfo(name = "reminder_active")
    public boolean reminderActive; // true = còn hiệu lực, false = đã nhắc hoặc tắt

    // Constructor mặc định
    public Notes() {
        this.reminderTime = 0;
        this.reminderActive = false;
    }
}