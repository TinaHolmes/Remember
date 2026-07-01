package com.example.remember.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.remember.models.Record;
import com.example.remember.models.Diary;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static DatabaseManager instance;
    private DatabaseHelper dbHelper;

    private DatabaseManager(Context context) {
        dbHelper = new DatabaseHelper(context.getApplicationContext());
    }

    public static synchronized DatabaseManager getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseManager(context);
        }
        return instance;
    }

    // 获取可读数据库
    private SQLiteDatabase getReadableDatabase() {
        return dbHelper.getReadableDatabase();
    }

    // 获取可写数据库
    private SQLiteDatabase getWritableDatabase() {
        return dbHelper.getWritableDatabase();
    }

    // ==================== 记账相关方法 ====================

    public List<Record> getAllRecords(String userId) {
        List<Record> records = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("records", null, "user_id = ?",
                new String[]{userId},
                null, null, "date DESC");
        if (cursor.moveToFirst()) {
            do {
                Record record = new Record();
                record.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
                record.setUserId(cursor.getString(cursor.getColumnIndexOrThrow("user_id")));
                record.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow("amount")));
                record.setType(cursor.getString(cursor.getColumnIndexOrThrow("type")));
                record.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("category")));
                record.setDate(cursor.getString(cursor.getColumnIndexOrThrow("date")));
                record.setNote(cursor.getString(cursor.getColumnIndexOrThrow("note")));
                int consumeTimeColumnIndex = cursor.getColumnIndex("consume_time");
                if (consumeTimeColumnIndex != -1) {
                    record.setConsumeTime(cursor.getLong(consumeTimeColumnIndex));
                }
                records.add(record);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return records;
    }

    public long addRecord(Record record) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_TYPE, record.getType());
        values.put(DatabaseHelper.COL_AMOUNT, record.getAmount());
        values.put(DatabaseHelper.COL_CATEGORY, record.getCategory());
        values.put(DatabaseHelper.COL_NOTE, record.getNote());
        values.put(DatabaseHelper.COL_DATE, record.getDate());
        values.put(DatabaseHelper.COL_USER_ID, record.getUserId());
        values.put("consume_time", record.getConsumeTime());
        return db.insert(DatabaseHelper.TABLE_RECORDS, null, values);
    }

    public int updateRecord(Record record) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_TYPE, record.getType());
        values.put(DatabaseHelper.COL_AMOUNT, record.getAmount());
        values.put(DatabaseHelper.COL_CATEGORY, record.getCategory());
        values.put(DatabaseHelper.COL_NOTE, record.getNote());
        values.put(DatabaseHelper.COL_DATE, record.getDate());
        values.put("consume_time", record.getConsumeTime());
        return db.update(DatabaseHelper.TABLE_RECORDS, values,
                DatabaseHelper.COL_ID + "=?", new String[]{String.valueOf(record.getId())});
    }

    public void deleteRecord(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_RECORDS,
                DatabaseHelper.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<Record> getAllRecordsByUser(String userId) {
        List<Record> records = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_RECORDS, null,
                DatabaseHelper.COL_USER_ID + "=?", new String[]{userId},
                null, null, DatabaseHelper.COL_DATE + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Record record = new Record();
                record.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)));
                record.setType(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TYPE)));
                record.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_AMOUNT)));
                record.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY)));
                record.setNote(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE)));
                record.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE)));
                record.setUserId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID)));
                int consumeTimeColumnIndex = cursor.getColumnIndex("consume_time");
                if (consumeTimeColumnIndex != -1) {
                    record.setConsumeTime(cursor.getLong(consumeTimeColumnIndex));
                }
                records.add(record);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return records;
    }

    public List<Record> getRecordsByDate(String userId, String dateFilter) {
        List<Record> records = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor;

        if (dateFilter == null) {
            cursor = db.query(
                    DatabaseHelper.TABLE_RECORDS,
                    null,
                    DatabaseHelper.COL_USER_ID + "=?",
                    new String[]{userId},
                    null,
                    null,
                    DatabaseHelper.COL_DATE + " DESC"
            );
        } else {
            cursor = db.query(
                    DatabaseHelper.TABLE_RECORDS,
                    null,
                    DatabaseHelper.COL_USER_ID + "=? AND " + DatabaseHelper.COL_DATE + " LIKE ?",
                    new String[]{userId, dateFilter + "%"},
                    null,
                    null,
                    DatabaseHelper.COL_DATE + " DESC"
            );
        }

        if (cursor.moveToFirst()) {
            do {
                Record record = new Record();
                record.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)));
                record.setType(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TYPE)));
                record.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_AMOUNT)));
                record.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY)));
                record.setNote(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTE)));
                record.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE)));
                record.setUserId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID)));
                int consumeTimeColumnIndex = cursor.getColumnIndex("consume_time");
                if (consumeTimeColumnIndex != -1) {
                    record.setConsumeTime(cursor.getLong(consumeTimeColumnIndex));
                }
                records.add(record);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return records;
    }

    public double getTotalIncome(String userId, String dateFilter) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor;
        if (dateFilter == null) {
            cursor = db.rawQuery(
                    "SELECT SUM(" + DatabaseHelper.COL_AMOUNT + ") FROM " + DatabaseHelper.TABLE_RECORDS
                            + " WHERE " + DatabaseHelper.COL_TYPE + "='income' AND " + DatabaseHelper.COL_USER_ID + "=?",
                    new String[]{userId}
            );
        } else {
            cursor = db.rawQuery(
                    "SELECT SUM(" + DatabaseHelper.COL_AMOUNT + ") FROM " + DatabaseHelper.TABLE_RECORDS
                            + " WHERE " + DatabaseHelper.COL_TYPE + "='income' AND " + DatabaseHelper.COL_USER_ID + "=? AND "
                            + DatabaseHelper.COL_DATE + " LIKE ?",
                    new String[]{userId, dateFilter + "%"}
            );
        }
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    public double getTotalExpense(String userId, String dateFilter) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor;
        if (dateFilter == null) {
            cursor = db.rawQuery(
                    "SELECT SUM(" + DatabaseHelper.COL_AMOUNT + ") FROM " + DatabaseHelper.TABLE_RECORDS
                            + " WHERE " + DatabaseHelper.COL_TYPE + "='expense' AND " + DatabaseHelper.COL_USER_ID + "=?",
                    new String[]{userId}
            );
        } else {
            cursor = db.rawQuery(
                    "SELECT SUM(" + DatabaseHelper.COL_AMOUNT + ") FROM " + DatabaseHelper.TABLE_RECORDS
                            + " WHERE " + DatabaseHelper.COL_TYPE + "='expense' AND " + DatabaseHelper.COL_USER_ID + "=? AND "
                            + DatabaseHelper.COL_DATE + " LIKE ?",
                    new String[]{userId, dateFilter + "%"}
            );
        }
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    public int getRecordCount(String userId, String dateFilter) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor;
        if (dateFilter == null) {
            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_RECORDS +
                            " WHERE " + DatabaseHelper.COL_USER_ID + "=?",
                    new String[]{userId});
        } else {
            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_RECORDS +
                            " WHERE " + DatabaseHelper.COL_USER_ID + "=? AND " +
                            DatabaseHelper.COL_DATE + " LIKE ?",
                    new String[]{userId, dateFilter + "%"});
        }
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // ==================== 日记相关方法 ====================

    public long addDiary(Diary diary) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_TITLE, diary.getTitle());
        values.put(DatabaseHelper.COL_CONTENT, diary.getContent());
        values.put(DatabaseHelper.COL_DATE, diary.getDate());
        values.put(DatabaseHelper.COL_WEATHER, diary.getWeather());
        values.put(DatabaseHelper.COL_MOOD, diary.getMood());
        values.put(DatabaseHelper.COL_USER_ID, diary.getUserId());
        return db.insert(DatabaseHelper.TABLE_DIARY, null, values);
    }

    public int updateDiary(Diary diary) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_TITLE, diary.getTitle());
        values.put(DatabaseHelper.COL_CONTENT, diary.getContent());
        values.put(DatabaseHelper.COL_DATE, diary.getDate());
        values.put(DatabaseHelper.COL_WEATHER, diary.getWeather());
        values.put(DatabaseHelper.COL_MOOD, diary.getMood());
        return db.update(DatabaseHelper.TABLE_DIARY, values,
                DatabaseHelper.COL_ID + "=?", new String[]{String.valueOf(diary.getId())});
    }

    public void deleteDiary(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(DatabaseHelper.TABLE_DIARY,
                DatabaseHelper.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<Diary> getAllDiariesByUser(String userId) {
        List<Diary> diaries = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_DIARY, null,
                DatabaseHelper.COL_USER_ID + "=?", new String[]{userId},
                null, null, DatabaseHelper.COL_DATE + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Diary diary = new Diary();
                diary.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)));
                diary.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TITLE)));
                diary.setContent(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONTENT)));
                diary.setDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE)));
                diary.setWeather(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_WEATHER)));
                diary.setMood(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MOOD)));
                diary.setUserId(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID)));
                diaries.add(diary);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return diaries;
    }

    public int getDiaryCount(String userId, String dateFilter) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor;
        if (dateFilter == null) {
            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_DIARY +
                            " WHERE " + DatabaseHelper.COL_USER_ID + "=?",
                    new String[]{userId});
        } else {
            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_DIARY +
                            " WHERE " + DatabaseHelper.COL_USER_ID + "=? AND " +
                            DatabaseHelper.COL_DATE + " LIKE ?",
                    new String[]{userId, dateFilter + "%"});
        }
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // ==================== 用户相关方法 ====================

    public long register(String username, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USERNAME, username);
        values.put(DatabaseHelper.COL_PASSWORD, password);
        return db.insert(DatabaseHelper.TABLE_USER, null, values);
    }

    public int login(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_USER,
                new String[]{DatabaseHelper.COL_ID},
                DatabaseHelper.COL_USERNAME + "=? AND " + DatabaseHelper.COL_PASSWORD + "=?",
                new String[]{username, password}, null, null, null);
        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }
        cursor.close();
        return userId;
    }

    public boolean checkUserExists(String username) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_USER, null,
                DatabaseHelper.COL_USERNAME + "=?", new String[]{username},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public void updateUsername(String oldName, String newName) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USERNAME, newName);
        db.update(DatabaseHelper.TABLE_USER,
                values,
                DatabaseHelper.COL_USERNAME + "=?",
                new String[]{oldName});
    }

    public void updatePassword(String username, String newPassword) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_PASSWORD, newPassword);
        db.update(DatabaseHelper.TABLE_USER,
                values,
                DatabaseHelper.COL_USERNAME + "=?",
                new String[]{username});
    }
}