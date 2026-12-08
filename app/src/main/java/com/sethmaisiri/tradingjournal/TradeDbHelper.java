package com.sethmaisiri.tradingjournal;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** SQLite persistence for the trade journal. */
public class TradeDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "journal.db";
    private static final int DB_VERSION = 1;

    private static final String T = "trades";
    private static final String ID = "id";
    private static final String ASSET = "asset";
    private static final String DIR = "direction";
    private static final String LOTS = "lots";
    private static final String ENTRY = "entry_price";
    private static final String EXIT = "exit_price";
    private static final String PROFIT = "profit";
    private static final String OPENED = "opened_at";
    private static final String NOTES = "notes";

    public TradeDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T + " ("
                + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + ASSET + " TEXT NOT NULL, "
                + DIR + " TEXT NOT NULL, "
                + LOTS + " REAL NOT NULL, "
                + ENTRY + " REAL NOT NULL, "
                + EXIT + " REAL NOT NULL, "
                + PROFIT + " REAL NOT NULL, "
                + OPENED + " INTEGER NOT NULL, "
                + NOTES + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // v1 only. Add ALTER TABLE migrations here when the schema changes.
    }

    public long insert(Trade t) {
        ContentValues v = new ContentValues();
        v.put(ASSET, t.asset.name());
        v.put(DIR, t.direction);
        v.put(LOTS, t.lots);
        v.put(ENTRY, t.entry);
        v.put(EXIT, t.exit);
        v.put(PROFIT, t.profit);
        v.put(OPENED, t.openedAt);
        v.put(NOTES, t.notes);
        return getWritableDatabase().insert(T, null, v);
    }

    public void delete(long id) {
        getWritableDatabase().delete(T, ID + "=?", new String[]{String.valueOf(id)});
    }

    public int count() {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + T, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    /** Newest first. */
    public List<Trade> getAll() {
        List<Trade> out = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(T, null, null, null, null, null, OPENED + " DESC")) {
            while (c.moveToNext()) {
                Trade t = new Trade();
                t.id = c.getLong(c.getColumnIndexOrThrow(ID));
                t.asset = AssetType.fromName(c.getString(c.getColumnIndexOrThrow(ASSET)));
                t.direction = c.getString(c.getColumnIndexOrThrow(DIR));
                t.lots = c.getDouble(c.getColumnIndexOrThrow(LOTS));
                t.entry = c.getDouble(c.getColumnIndexOrThrow(ENTRY));
                t.exit = c.getDouble(c.getColumnIndexOrThrow(EXIT));
                t.profit = c.getDouble(c.getColumnIndexOrThrow(PROFIT));
                t.openedAt = c.getLong(c.getColumnIndexOrThrow(OPENED));
                t.notes = c.getString(c.getColumnIndexOrThrow(NOTES));
                out.add(t);
            }
        }
        return out;
    }
}
