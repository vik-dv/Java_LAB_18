package com.example.smarthome.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "smarthome.db";
    private static final int    DB_VERSION = 2; // подняли версию из-за новой колонки

    public static final String TABLE_SETTINGS  = "settings";
    public static final String COL_ID          = "id";
    public static final String COL_TEMPERATURE = "temperature";
    public static final String COL_BRIGHTNESS  = "brightness";

    private static final int ROW_ID = 1;

    private static final int DEFAULT_TEMPERATURE = 22;
    private static final int DEFAULT_BRIGHTNESS  = 70;

    public DatabaseHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_SETTINGS + " ("
                + COL_ID + " INTEGER PRIMARY KEY, "
                + COL_TEMPERATURE + " INTEGER NOT NULL, "
                + COL_BRIGHTNESS + " INTEGER NOT NULL"
                + ")";
        db.execSQL(createTable);

        ContentValues values = new ContentValues();
        values.put(COL_ID, ROW_ID);
        values.put(COL_TEMPERATURE, DEFAULT_TEMPERATURE);
        values.put(COL_BRIGHTNESS, DEFAULT_BRIGHTNESS);
        db.insert(TABLE_SETTINGS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Простейшая миграция: пересоздаём таблицу.
        // В реальном проекте лучше ALTER TABLE.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SETTINGS);
        onCreate(db);
    }
    /** Сбросить настройки к значениям по умолчанию. */
    public void resetSettings() {
        saveSettings(DEFAULT_TEMPERATURE, DEFAULT_BRIGHTNESS);
    }

    /** Сохранить температуру. */
    public void saveTemperature(int temperature) {
        ContentValues values = new ContentValues();
        values.put(COL_TEMPERATURE, temperature);
        updateRow(values);
    }

    /** Сохранить яркость. */
    public void saveBrightness(int brightness) {
        ContentValues values = new ContentValues();
        values.put(COL_BRIGHTNESS, brightness);
        updateRow(values);
    }

    /** Сохранить оба значения сразу. */
    public void saveSettings(int temperature, int brightness) {
        ContentValues values = new ContentValues();
        values.put(COL_TEMPERATURE, temperature);
        values.put(COL_BRIGHTNESS, brightness);
        updateRow(values);
    }

    /** Прочитать последнюю температуру. */
    public int getTemperature() {
        return readInt(COL_TEMPERATURE, DEFAULT_TEMPERATURE);
    }

    /** Прочитать последнюю яркость. */
    public int getBrightness() {
        return readInt(COL_BRIGHTNESS, DEFAULT_BRIGHTNESS);
    }

    // ---------- Внутренние методы ----------

    private void updateRow(ContentValues values) {
        SQLiteDatabase db = getWritableDatabase();
        int updated = db.update(
                TABLE_SETTINGS,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(ROW_ID)}
        );

        // На случай, если строки ещё нет — вставляем
        if (updated == 0) {
            values.put(COL_ID, ROW_ID);
            db.insert(TABLE_SETTINGS, null, values);
        }
        db.close();
    }

    private int readInt(String column, int defaultValue) {
        SQLiteDatabase db = getReadableDatabase();
        int result = defaultValue;

        Cursor cursor = db.query(
                TABLE_SETTINGS,
                new String[]{column},
                COL_ID + " = ?",
                new String[]{String.valueOf(ROW_ID)},
                null, null, null
        );

        if (cursor.moveToFirst()) {
            result = cursor.getInt(cursor.getColumnIndexOrThrow(column));
        }
        cursor.close();
        db.close();
        return result;
    }
}