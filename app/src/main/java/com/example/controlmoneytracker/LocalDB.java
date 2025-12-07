package com.example.controlmoneytracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class LocalDB extends SQLiteOpenHelper {

    private static final String DB_NAME = "moneytracker.db";
    private static final int DB_VERSION = 1;

    // table transactions
    public static final String T_TRAN = "transactions";
    public static final String T_COL_ID = "id";
    public static final String T_COL_TYPE = "type";
    public static final String T_COL_AMOUNT = "amount";
    public static final String T_COL_CATEGORY = "category";
    public static final String T_COL_DESC = "description";
    public static final String T_COL_DATE = "date";
    public static final String T_COL_PAYMENT = "payment_method";

    // table categories (optional)
    public static final String T_CAT = "categories";
    public static final String C_COL_ID = "id";
    public static final String C_COL_NAME = "name";
    public static final String C_COL_TYPE = "type";
    public static final String C_COL_ICON = "icon";

    public LocalDB(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sqlTrans = "CREATE TABLE " + T_TRAN + " (" +
                T_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                T_COL_TYPE + " TEXT, " +
                T_COL_AMOUNT + " REAL, " +
                T_COL_CATEGORY + " TEXT, " +
                T_COL_DESC + " TEXT, " +
                T_COL_DATE + " TEXT, " +
                T_COL_PAYMENT + " TEXT" +
                ")";
        db.execSQL(sqlTrans);

        String sqlCat = "CREATE TABLE " + T_CAT + " (" +
                C_COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                C_COL_NAME + " TEXT, " +
                C_COL_TYPE + " TEXT, " +
                C_COL_ICON + " TEXT" +
                ")";
        db.execSQL(sqlCat);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + T_TRAN);
        db.execSQL("DROP TABLE IF EXISTS " + T_CAT);
        onCreate(db);
    }

    // --------------------
    // TRANSACTIONS CRUD
    // --------------------
    public long insertTransaction(Transaction t) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(T_COL_TYPE, t.getType());
        cv.put(T_COL_AMOUNT, t.getAmount());
        cv.put(T_COL_CATEGORY, t.getCategory());
        cv.put(T_COL_DESC, t.getDescription());
        cv.put(T_COL_DATE, t.getDate());
        cv.put(T_COL_PAYMENT, t.getPaymentMethod());
        return db.insert(T_TRAN, null, cv);
    }

    public Transaction getTransactionById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(T_TRAN, null, T_COL_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        if (c != null && c.moveToFirst()) {
            Transaction t = new Transaction(
                    c.getInt(c.getColumnIndexOrThrow(T_COL_ID)),
                    c.getString(c.getColumnIndexOrThrow(T_COL_TYPE)),
                    c.getDouble(c.getColumnIndexOrThrow(T_COL_AMOUNT)),
                    c.getString(c.getColumnIndexOrThrow(T_COL_CATEGORY)),
                    c.getString(c.getColumnIndexOrThrow(T_COL_DESC)),
                    c.getString(c.getColumnIndexOrThrow(T_COL_DATE)),
                    c.getString(c.getColumnIndexOrThrow(T_COL_PAYMENT))
            );
            c.close();
            return t;
        }
        if (c != null) c.close();
        return null;
    }

    public int updateTransaction(Transaction t) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(T_COL_TYPE, t.getType());
        cv.put(T_COL_AMOUNT, t.getAmount());
        cv.put(T_COL_CATEGORY, t.getCategory());
        cv.put(T_COL_DESC, t.getDescription());
        cv.put(T_COL_DATE, t.getDate());
        cv.put(T_COL_PAYMENT, t.getPaymentMethod());
        return db.update(T_TRAN, cv, T_COL_ID + "=?", new String[]{String.valueOf(t.getId())});
    }

    public int deleteTransaction(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(T_TRAN, T_COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(T_TRAN, null, null, null, null, null, T_COL_ID + " DESC");
        if (c.moveToFirst()) {
            do {
                Transaction t = new Transaction(
                        c.getInt(c.getColumnIndexOrThrow(T_COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(T_COL_TYPE)),
                        c.getDouble(c.getColumnIndexOrThrow(T_COL_AMOUNT)),
                        c.getString(c.getColumnIndexOrThrow(T_COL_CATEGORY)),
                        c.getString(c.getColumnIndexOrThrow(T_COL_DESC)),
                        c.getString(c.getColumnIndexOrThrow(T_COL_DATE)),
                        c.getString(c.getColumnIndexOrThrow(T_COL_PAYMENT))
                );
                list.add(t);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    // --------------------
    // CATEGORIES CRUD (BÁSICO - opcional)
    // --------------------
    public long insertCategory(String name, String type, String icon) {
        ContentValues cv = new ContentValues();
        cv.put(C_COL_NAME, name);
        cv.put(C_COL_TYPE, type);
        cv.put(C_COL_ICON, icon);
        return getWritableDatabase().insert(T_CAT, null, cv);
    }

    // other category methods can be added similarly...
}


