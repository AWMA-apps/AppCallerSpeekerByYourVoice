package com.doroob.usyc.app.cpp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;

import com.doroob.usyc.VarContact;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by user on 22/03/2017.
 */
public class SavedNumsDB extends SQLiteOpenHelper {
    public static String DBname = "bers.db";
    public static int s;

    public SavedNumsDB(Context context) {
        super(context, DBname, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE `nums` (\n" +
                "\t`id`\tINTEGER,\n" +
                "\t`name`\tTEXT,\n" +
                "\t`number`\tTEXT,\n" +
                "\t`his_number`\tTEXT,\n" +
                "\tPRIMARY KEY(`id`)\n" +
                ");");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS nums");
        onCreate(db);
    }

    public boolean add_num(String name, String number, String HisNum) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("his_number", HisNum);
        contentValues.put("name", name);
        contentValues.put("number", number);
        long result = db.insert("nums", null, contentValues);
        if (result == -1) return false;
        else return true;
    }

    public Integer delete(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("nums", "his_number = ?", new String[]{name});
    }

    public String GetNumByName(String N) {
        SQLiteDatabase database = this.getReadableDatabase();
        Cursor cursor = database.rawQuery("select his_number from nums where name like '" + N + "'", null);
        cursor.moveToFirst();
        String numbere = cursor.getString(cursor.getColumnIndex("his_number"));
        cursor.close();
        return numbere;
    }

    public List<VarContact> varContactList() {
        SQLiteDatabase database = this.getReadableDatabase();
        List<VarContact> list = new ArrayList<>();
        Cursor cursor = database.rawQuery("select * from nums", null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            list.add(new VarContact(cursor.getString(1), cursor.getString(3), cursor.getString(2)
                    , Uri.parse(cursor.getString(0))));
        }
        cursor.close();
        return list;
    }

    public String GetNameByNumber(String N) {
        SQLiteDatabase database = this.getReadableDatabase();
        Cursor cursor = database.rawQuery("select name from nums where number like '" + N + "'", null);
        cursor.moveToFirst();
        String path = cursor.getString(cursor.getColumnIndex("name"));
        cursor.close();
        return path;
    }

    public boolean numberIsFound(String num) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res = db.rawQuery("select * from nums where number like '%" + num + "%'", null);
        res.moveToFirst();
        while (!res.isAfterLast()) {
            return true;
        }
        return false;
    }

    public Integer ChickIfNameFound(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res = db.rawQuery("select * from nums where name like '" + name + "%'", null);
        res.moveToFirst();
        while (!res.isAfterLast()) {
            return 1;
        }
        return 0;
    }

    // +966 50 456 3444         ... 77 191 8532  ... 00967 771 918 532
    public String correct(String num) {
        char[] nu;
        if (num != null)
            nu = num.toCharArray();
        else return num;

        int m = 0;
        String slash;
        StringBuilder sb = new StringBuilder();
        for (int i = nu.length - 1; i > 0; i--) {
            if (nu[i] == ' ') continue;
            slash = String.valueOf(nu[i]);//s=2
            if ("1234567890".contains(slash)) ;
            else continue;
            sb.append(nu[i]);
            if (m == 7) break;
            m++;
        }
        return String.valueOf(sb);
    }

    public int GetSize() {
        s = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res = db.rawQuery("select * from nums", null);
        res.moveToFirst();
        while (!res.isAfterLast()) {
            s++;
            res.moveToNext();
        }
        return s;
    }

    public String Names(int nxt) {
        // String name = "ini";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res = db.rawQuery("select * from nums", null);
        res.moveToFirst();
        for (int x = 0; x < nxt; x++) {
            res.moveToNext();
        }
        return res.getString(1);
    }
}
