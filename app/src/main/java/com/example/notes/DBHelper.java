package com.example.notes;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "notes.db";
    public static final int DB_VERSION = 1;

    public static final String TABLE_NOTES = "notes";
    public static final String COL_ID = "_id";
    public static final String COL_NUMBER = "number";
    public static final String COL_TEXT = "text";
    public static final String COL_DATE = "date";

    public static final String TABLE_SETTINGS = "settings";
    public static final String COL_SETTING_ID = "_id";
    public static final String COL_MAX_LENGTH = "max_length";


    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NOTES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NUMBER + " INTEGER NOT NULL, " +
                COL_TEXT + " TEXT NOT NULL, " +
                COL_DATE + " TEXT NOT NULL" +
                ");");

        db.execSQL("CREATE TABLE " + TABLE_SETTINGS + " (" +
                COL_SETTING_ID + " INTEGER PRIMARY KEY, " +
                COL_MAX_LENGTH + " INTEGER" +
                ");");

        db.execSQL("INSERT INTO " + TABLE_SETTINGS +
                " (" + COL_SETTING_ID + ", " + COL_MAX_LENGTH + ") VALUES (1, 200);");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SETTINGS);
        onCreate(db);
    }
}
