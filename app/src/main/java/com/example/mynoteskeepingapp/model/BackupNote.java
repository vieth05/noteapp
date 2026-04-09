package com.example.mynoteskeepingapp.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "backup_notes")
public class BackupNote {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "original_id")
    public int originalId;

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

    @ColumnInfo(name = "deleted_time")
    public long deletedTime;
}