package com.doroob.usyc;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by user on 22/03/2017.
 */
public class NumbersDatabaseClass extends SQLiteOpenHelper {
    public static String DBname = "contacts.db";
    public static int s;

    public NumbersDatabaseClass(Context context) {
        super(context, DBname, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE `nums` (\n" +
                "\t`id`\tINTEGER,\n" +
                "\t`name`\tTEXT,\n" +
                "\t`number`\tTEXT,\n" +
                "\t`photo`\tTEXT,\n" +
                "\t`registered`\tTEXT,\n" +
                "\t`Cid`\tTEXT,\n" +
                "\tPRIMARY KEY(`id`)\n" +
                ");");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS nums");
        onCreate(db);
    }

    public boolean addContacts(String name, String number, String Cid, String photo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", name);
        contentValues.put("number", number);
        contentValues.put("photo", photo);
        contentValues.put("Cid", Cid);
        long result = db.insert("nums", null, contentValues);
        if (result == -1) return false;
        else return true;
    }

    public void updateContacts(String name, String number, String Cid, String photo) {
        StringBuilder sb = new StringBuilder();
        for (char c : name.toCharArray()) if (c == '\'') sb.append(","); else sb.append(c);
        SQLiteDatabase database = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", sb.toString());
        contentValues.put("number", number);
        contentValues.put("photo", photo);
        if (isContactFound(name)) {
            database.update("nums", contentValues, "name = ?", new String[]{name});
        } else {
            contentValues.put("registered", "false");
            database.insert("nums", null, contentValues);
        }
    }

    public void registerContact(String name, String action) {
        SQLiteDatabase database = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("registered", action);
        database.update("nums", contentValues, "name = ?", new String[]{name});
    }

    public void updateContacts(String name, String number) {
        SQLiteDatabase database = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", name);
        contentValues.put("number", number);
        contentValues.put("registered", "true");

        database.update("nums", contentValues, "name = ?", new String[]{name});
    }


    public Integer delete(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("nums", "Cid = ?", new String[]{name});
    }

    public String GetNumByName(String N) {
        SQLiteDatabase database = this.getReadableDatabase();
        Cursor cursor = database.rawQuery("select number from nums where name like '" + N + "'", null);
        cursor.moveToFirst();
        String numbere = cursor.getString(cursor.getColumnIndex("Cid"));
        cursor.close();
        return numbere;
    }

    public String GetNameByNumber(String N) {
        SQLiteDatabase database = this.getReadableDatabase();
        Cursor cursor = database.rawQuery("select name from nums where number like '" + N + "'", null);
        cursor.moveToFirst();
        String path = cursor.getString(cursor.getColumnIndex("name"));
        cursor.close();
        return path;
    }

    public boolean registeredContact(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res = db.rawQuery("select * from nums where name like '%" + name + "%'", null);
        res.moveToFirst();
        boolean reg = res.getString(res.getColumnIndex("registered")).equals("true");
        res.close();
        return reg;
    }

    public boolean contactRegistered(String num) {
        boolean reg = false;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res = db.rawQuery("select * from nums", null);
        res.moveToFirst();
        while (!res.isAfterLast()) {
            String currentCorrectedNum = correct(res.getString(res.getColumnIndex("number")));
            if (currentCorrectedNum.equals(correct(num))) {//its_the_contact
                reg = res.getString(res.getColumnIndex("registered")).equals("true");
                res.close();
                return reg;
            }
            res.moveToNext();
        }
        res.close();
        return reg;
    }

    public List<VarContact> varContacts() {
        List<VarContact> list = new ArrayList<>();
        SQLiteDatabase database = this.getReadableDatabase();
        Cursor cursor = database.rawQuery("select * from nums", null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            String name = cursor.getString(cursor.getColumnIndex("name"));
            String number = cursor.getString(cursor.getColumnIndex("number"));
            String photo = cursor.getString(cursor.getColumnIndex("photo"));
            String cid = cursor.getString(cursor.getColumnIndex("Cid"));
            boolean registered = cursor.getString(cursor.getColumnIndex("registered")).equals("true");
            list.add(new VarContact(name, number, cid, null, Uri.parse(photo), registered, 1));
            cursor.moveToNext();
        }
        cursor.close();
        return list;
    }

    public boolean isContactFound(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res = db.rawQuery("select * from nums where name like '" + name + "%'", null);
        res.moveToFirst();
        while (!res.isAfterLast()) {
            res.close();
            //res.moveToNext();
            return true;
        }
        res.close();
        return false;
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
            if (m == 6) break;
            m++;
        }
        return String.valueOf(sb);
    }

    public int size() {
        Cursor x = this.getReadableDatabase().rawQuery("select * from nums", null);
        int y = x.getCount();
        x.close();
        return y;
    }

    public String Names(int nxt) {
        // String name = "ini";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res = db.rawQuery("select * from nums", null);
        res.moveToFirst();
        for (int x = 0; x < nxt; x++) {
            res.moveToNext();
        }
        res.close();
        return res.getString(1);

    }
}
