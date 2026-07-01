package com.example.remember.database;


import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.remember.models.Diary;
import java.util.ArrayList;
import java.util.List;


public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "remember.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_RECORDS = "records";
    public static final String TABLE_DIARY = "diary";
    public static final String TABLE_USER = "user";

    public static final String COL_ID = "id";
    public static final String COL_TYPE = "type";
    public static final String COL_AMOUNT = "amount";
    public static final String COL_CATEGORY = "category";
    public static final String COL_NOTE = "note";
    public static final String COL_DATE = "date";
    public static final String COL_USER_ID = "user_id";

    public static final String COL_TITLE = "title";
    public static final String COL_CONTENT = "content";
    public static final String COL_WEATHER = "weather";
    public static final String COL_MOOD = "mood";

    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static final String COL_CONSUME_TIME = "consume_time";

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createRecordsTable = "CREATE TABLE " + TABLE_RECORDS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_ID + " TEXT, " +
                COL_TYPE + " TEXT, " +
                COL_AMOUNT + " REAL, " +
                COL_CATEGORY + " TEXT, " +
                COL_NOTE + " TEXT, " +
                COL_DATE + " TEXT, " +
                COL_CONSUME_TIME + " INTEGER" +   // 新增列
                ")";
        db.execSQL(createRecordsTable);

        String createDiaryTable = "CREATE TABLE " + TABLE_DIARY + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT NOT NULL, " +
                COL_CONTENT + " TEXT, " +
                COL_DATE + " TEXT NOT NULL, " +
                COL_WEATHER + " TEXT, " +
                COL_MOOD + " TEXT, " +
                COL_USER_ID + " TEXT DEFAULT '1')";
        db.execSQL(createDiaryTable);

        String createUserTable = "CREATE TABLE " + TABLE_USER + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT UNIQUE NOT NULL, " +
                COL_PASSWORD + " TEXT NOT NULL)";
        db.execSQL(createUserTable);

        insertTestData(db);
    }

    private void insertTestData(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + TABLE_USER + " (" + COL_USERNAME + "," + COL_PASSWORD + ") VALUES ('test','123456')");
        db.execSQL("INSERT INTO " + TABLE_RECORDS + " (" + COL_TYPE + "," + COL_AMOUNT + "," + COL_CATEGORY + "," + COL_NOTE + "," + COL_DATE + ") VALUES ('expense',68.00,'餐饮','午餐','2024-01-15')");
        db.execSQL("INSERT INTO " + TABLE_RECORDS + " (" + COL_TYPE + "," + COL_AMOUNT + "," + COL_CATEGORY + "," + COL_NOTE + "," + COL_DATE + ") VALUES ('expense',35.50,'交通','打车','2024-01-15')");
        db.execSQL("INSERT INTO " + TABLE_RECORDS + " (" + COL_TYPE + "," + COL_AMOUNT + "," + COL_CATEGORY + "," + COL_NOTE + "," + COL_DATE + ") VALUES ('income',5000.00,'工资','1月工资','2024-01-10')");
        db.execSQL("INSERT INTO " + TABLE_RECORDS + " (" + COL_TYPE + "," + COL_AMOUNT + "," + COL_CATEGORY + "," + COL_NOTE + "," + COL_DATE + ") VALUES ('expense',199.00,'购物','买衣服','2024-01-12')");
        db.execSQL("INSERT INTO " + TABLE_RECORDS + " (" + COL_TYPE + "," + COL_AMOUNT + "," + COL_CATEGORY + "," + COL_NOTE + "," + COL_DATE + ") VALUES ('income',200.00,'红包','朋友还钱','2024-01-14')");
        db.execSQL("INSERT INTO " + TABLE_DIARY + " (" + COL_TITLE + "," + COL_CONTENT + "," + COL_DATE + "," + COL_WEATHER + "," + COL_MOOD + ") VALUES ('美好的一天','今天天气很好，心情也不错','2024-01-15','晴','开心')");
        db.execSQL("INSERT INTO " + TABLE_DIARY + " (" + COL_TITLE + "," + COL_CONTENT + "," + COL_DATE + "," + COL_WEATHER + "," + COL_MOOD + ") VALUES ('忙碌的周一','工作很忙，但很充实','2024-01-08','多云','一般')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // 检查 consume_time 列是否已存在
            Cursor cursor = db.rawQuery("PRAGMA table_info(" + TABLE_RECORDS + ")", null);
            boolean columnExists = false;
            while (cursor.moveToNext()) {
                String columnName = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                if (COL_CONSUME_TIME.equals(columnName)) {
                    columnExists = true;
                    break;
                }
            }
            cursor.close();

            if (!columnExists) {
                db.execSQL("ALTER TABLE " + TABLE_RECORDS + " ADD COLUMN " + COL_CONSUME_TIME + " INTEGER DEFAULT 0");
            }
        }
    }

    public List<Diary> getAllDiaries() {
        List<Diary> diaryList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_DIARY + " ORDER BY " + COL_DATE + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                Diary diary = new Diary();
                diary.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                diary.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
                diary.setContent(cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTENT)));
                diary.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)));
                diary.setWeather(cursor.getString(cursor.getColumnIndexOrThrow(COL_WEATHER)));
                diary.setMood(cursor.getString(cursor.getColumnIndexOrThrow(COL_MOOD)));
                diaryList.add(diary);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return diaryList;
    }
}