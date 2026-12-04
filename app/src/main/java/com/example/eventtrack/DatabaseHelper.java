package com.example.eventtrack;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "eventtrack.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_EVENTS = "events";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_EVENTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "date TEXT NOT NULL, " +
                "location TEXT NOT NULL, " +
                "organiser TEXT NOT NULL, " +
                "type TEXT NOT NULL, " +
                "status TEXT NOT NULL)";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {
        // Add database migrations here in future versions.
    }

    private ContentValues getValues(Event event) {

        ContentValues values = new ContentValues();

        values.put("name", event.getName());
        values.put("date", event.getDate());
        values.put("location", event.getLocation());
        values.put("organiser", event.getOrganiser());
        values.put("type", event.getType());
        values.put("status", event.getStatus());

        return values;
    }

    // INSERT EVENT
    public boolean addEvent(Event event) {

        SQLiteDatabase db = getWritableDatabase();

        long result = db.insert(
                TABLE_EVENTS,
                null,
                getValues(event)
        );

        return result != -1;
    }

    // GET ALL EVENTS
    public ArrayList<Event> getAllEvents() {

        ArrayList<Event> events = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_EVENTS,
                null,
                null,
                null,
                null,
                null,
                "id DESC"
        )) {

            while (cursor.moveToNext()) {
                events.add(readEvent(cursor));
            }
        }

        return events;
    }

    // GET EVENT BY ID
    public Event getEventById(int id) {

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_EVENTS,
                null,
                "id = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        )) {

            if (cursor.moveToFirst()) {
                return readEvent(cursor);
            }
        }

        return null;
    }

    private Event readEvent(Cursor cursor) {

        return new Event(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("name")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("date")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("location")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("organiser")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("type")
                ),
                cursor.getString(
                        cursor.getColumnIndexOrThrow("status")
                )
        );
    }

    // UPDATE EVENT
    public boolean updateEvent(Event event) {

        SQLiteDatabase db = getWritableDatabase();

        int result = db.update(
                TABLE_EVENTS,
                getValues(event),
                "id = ?",
                new String[]{
                        String.valueOf(event.getId())
                }
        );

        return result > 0;
    }

    // DELETE EVENT
    public boolean deleteEvent(int id) {

        SQLiteDatabase db = getWritableDatabase();

        int result = db.delete(
                TABLE_EVENTS,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }
}