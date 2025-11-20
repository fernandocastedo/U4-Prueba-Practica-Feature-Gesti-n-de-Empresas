package com.example.examenapi_sqlite.Database.Dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.examenapi_sqlite.Database.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class SyncQueueDAO {

    private SQLiteDatabase db;

    public SyncQueueDAO(SQLiteDatabase db) {
        this.db = db;
    }

    public long addToSyncQueue(String tableName, Integer recordId, String action, String data) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_SYNC_TABLE_NAME, tableName);
        values.put(DatabaseHelper.COL_SYNC_RECORD_ID, recordId);
        values.put(DatabaseHelper.COL_SYNC_ACTION, action);
        values.put(DatabaseHelper.COL_SYNC_DATA, data);
        values.put(DatabaseHelper.COL_SYNC_CREATED_AT, System.currentTimeMillis());
        values.put(DatabaseHelper.COL_SYNC_ATTEMPTS, 0);

        return db.insert(DatabaseHelper.TABLE_SYNC_QUEUE, null, values);
    }

    public List<SyncQueueItem> getPendingSyncItems() {
        List<SyncQueueItem> items = new ArrayList<>();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_SYNC_QUEUE,
                null,
                null,
                null,
                null,
                null,
                DatabaseHelper.COL_SYNC_CREATED_AT + " ASC",
                "100" // Limitar a 100 items por vez
        );

        if (cursor.moveToFirst()) {
            do {
                SyncQueueItem item = new SyncQueueItem();
                item.id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SYNC_ID));
                item.tableName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SYNC_TABLE_NAME));
                int recordIdIndex = cursor.getColumnIndex(DatabaseHelper.COL_SYNC_RECORD_ID);
                if (!cursor.isNull(recordIdIndex)) {
                    item.recordId = cursor.getInt(recordIdIndex);
                }
                item.action = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SYNC_ACTION));
                item.data = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SYNC_DATA));
                item.createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SYNC_CREATED_AT));
                item.attempts = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SYNC_ATTEMPTS));
                items.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();

        return items;
    }

    public void incrementAttempts(long syncId) {
        ContentValues values = new ContentValues();
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_SYNC_QUEUE,
                new String[]{DatabaseHelper.COL_SYNC_ATTEMPTS},
                DatabaseHelper.COL_SYNC_ID + " = ?",
                new String[]{String.valueOf(syncId)},
                null,
                null,
                null
        );

        int attempts = 0;
        if (cursor.moveToFirst()) {
            attempts = cursor.getInt(0);
        }
        cursor.close();

        values.put(DatabaseHelper.COL_SYNC_ATTEMPTS, attempts + 1);
        db.update(DatabaseHelper.TABLE_SYNC_QUEUE, values,
                DatabaseHelper.COL_SYNC_ID + " = ?",
                new String[]{String.valueOf(syncId)});
    }

    public void removeFromQueue(long syncId) {
        db.delete(DatabaseHelper.TABLE_SYNC_QUEUE,
                DatabaseHelper.COL_SYNC_ID + " = ?",
                new String[]{String.valueOf(syncId)});
    }

    public void clearQueue() {
        db.delete(DatabaseHelper.TABLE_SYNC_QUEUE, null, null);
    }

    public int getQueueSize() {
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_SYNC_QUEUE, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public static class SyncQueueItem {
        public long id;
        public String tableName;
        public Integer recordId;
        public String action; // CREATE, UPDATE, DELETE
        public String data; // JSON
        public long createdAt;
        public int attempts;
    }
}