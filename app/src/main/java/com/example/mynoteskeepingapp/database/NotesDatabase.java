package com.example.mynoteskeepingapp.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.example.mynoteskeepingapp.Dao.BackupDao;
import com.example.mynoteskeepingapp.Dao.NotesDao;
import com.example.mynoteskeepingapp.model.BackupNote;
import com.example.mynoteskeepingapp.model.Notes;

@Database(entities = {Notes.class, BackupNote.class}, version = 2, exportSchema = false)
public abstract class NotesDatabase extends RoomDatabase {
    public abstract NotesDao notesDao();
    public abstract BackupDao backupDao();

    private static NotesDatabase INSTANCE;

    public static NotesDatabase getDatabaseInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            NotesDatabase.class, "Notes_Database")
                    .addMigrations(MIGRATION_1_2)
                    .allowMainThreadQueries()
                    .build();
        }
        return INSTANCE;
    }

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // Thêm cột is_pinned cho bảng Notes (dùng cho tính năng ghim)
            database.execSQL("ALTER TABLE Notes_Database ADD COLUMN is_pinned INTEGER NOT NULL DEFAULT 0");
            // Tạo bảng backup_notes
            database.execSQL("CREATE TABLE IF NOT EXISTS `backup_notes` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`original_id` INTEGER NOT NULL, " +
                    "`notes_title` TEXT, " +
                    "`notes_subtitle` TEXT, " +
                    "`notes_date` TEXT, " +
                    "`notes` TEXT, " +
                    "`notes_priority` TEXT, " +
                    "`deleted_time` INTEGER NOT NULL)");
        }
    };
}