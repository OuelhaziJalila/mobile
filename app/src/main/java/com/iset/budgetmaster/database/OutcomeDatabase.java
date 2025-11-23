package com.iset.budgetmaster.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class OutcomeDatabase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "BudgetMaster.db";
    private static final int DATABASE_VERSION = 1;

    // OUTCOME (dépenses/revenus)
    public static final String TABLE_OUTCOME = "outcome";
    public static final String OUT_ID = "id";
    public static final String OUT_AMOUNT = "amount";
    public static final String OUT_CATEGORY = "category";
    public static final String OUT_DATE = "date";
    public static final String OUT_LABEL = "label";

    // INVESTMENTS
    public static final String TABLE_INV = "investments";
    public static final String INV_ID = "id";
    public static final String INV_AMOUNT = "amount";
    public static final String INV_DATE = "date";
    public static final String INV_LABEL = "label";

    public OutcomeDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_OUTCOME + " (" +
                OUT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                OUT_AMOUNT + " REAL, " +
                OUT_CATEGORY + " TEXT, " +
                OUT_DATE + " TEXT, " +
                OUT_LABEL + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_INV + " (" +
                INV_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                INV_AMOUNT + " REAL, " +
                INV_DATE + " TEXT, " +
                INV_LABEL + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OUTCOME);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INV);
        onCreate(db);
    }

    // -------------------- OUTCOME INSERT --------------------
    public boolean insertOutcome(double amount, String category, String date, String label) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(OUT_AMOUNT, amount);
        cv.put(OUT_CATEGORY, category);
        cv.put(OUT_DATE, date);
        cv.put(OUT_LABEL, label);

        long res = db.insert(TABLE_OUTCOME, null, cv);
        return res != -1;
    }

    // -------------------- INVESTMENTS INSERT --------------------
    public boolean insertInvestment(double amount, String date, String label) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(INV_AMOUNT, amount);
        cv.put(INV_DATE, date);
        cv.put(INV_LABEL, label);

        long res = db.insert(TABLE_INV, null, cv);
        return res != -1;
    }

    // -------------------- READ ALL INVESTMENTS --------------------
    public Cursor getAllInvestmentsCursor() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_INV + " ORDER BY " + INV_ID + " DESC", null);
    }

    // -------------------- TOTAL OUTCOME --------------------
    public double getTotalOutcome() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(" + OUT_AMOUNT + ") FROM " + TABLE_OUTCOME, null);

        if (c.moveToFirst()) {
            return c.isNull(0) ? 0 : c.getDouble(0);
        }
        return 0;
    }

    // -------------------- TOTAL INVESTMENTS --------------------
    public double getTotalInvestments() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(" + INV_AMOUNT + ") FROM " + TABLE_INV, null);

        if (c.moveToFirst()) {
            return c.isNull(0) ? 0 : c.getDouble(0);
        }
        return 0;
    }

    // -------------------- READ ALL DISTINCT LABELS FROM OUTCOME --------------------
    public Cursor getAllOutcomeLabelsCursor() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT DISTINCT " + OUT_LABEL + " FROM " + TABLE_OUTCOME, null);
    }

    // -------------------- READ ALL DISTINCT LABELS FROM INVESTMENTS --------------------
    public Cursor getAllInvestmentLabelsCursor() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT DISTINCT " + INV_LABEL + " FROM " + TABLE_INV, null);
    }

    // -------------------- SUM INVESTMENTS GROUPED BY LABEL --------------------
    public Cursor getInvestmentSumByLabel() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT " + INV_LABEL + ", SUM(" + INV_AMOUNT + ") " +
                        "FROM " + TABLE_INV + " GROUP BY " + INV_LABEL,
                null
        );
    }
}
