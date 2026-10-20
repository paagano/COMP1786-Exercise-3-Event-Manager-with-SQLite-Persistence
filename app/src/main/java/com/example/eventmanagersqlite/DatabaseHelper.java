
package com.example.eventmanagersqlite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

/**
 * Manages SQLite storage for the Event Manager application.
 *
 * Responsibilities:
 * 1. Create the events database table.
 * 2. Insert new events.
 * 3. Retrieve all saved events.
 * 4. Update existing events.
 * 5. Delete events by their database ID.
 *
 * Events remain stored when the application is closed or restarted.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Database configuration
    private static final String DATABASE_NAME = "event_manager.db";
    private static final int DATABASE_VERSION = 1;

    // Table name
    private static final String TABLE_EVENTS = "events";

    // Table columns
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_LOCATION = "location";
    private static final String COLUMN_ORGANISER = "organiser";
    private static final String COLUMN_TYPE = "type";
    private static final String COLUMN_STATUS = "status";

    /**
     * SQL statement used to create the events table.
     *
     * The ID is generated automatically by SQLite.
     * The remaining columns store the event details.
     */
    private static final String CREATE_EVENTS_TABLE =
            "CREATE TABLE " + TABLE_EVENTS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_DATE + " TEXT NOT NULL, " +
                    COLUMN_LOCATION + " TEXT NOT NULL, " +
                    COLUMN_ORGANISER + " TEXT NOT NULL, " +
                    COLUMN_TYPE + " TEXT NOT NULL, " +
                    COLUMN_STATUS + " TEXT NOT NULL" +
                    ")";

    /**
     * Opens or creates the application's SQLite database.
     */
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Creates the events table when the database is first created.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_EVENTS_TABLE);
    }

    /**
     * Handles database schema upgrades.
     *
     * We will implement a proper migration here if a future
     * exercise requires changing the existing database structure.
     */
    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {
        // No upgrade is required for database version 1.
    }

    /**
     * Inserts a new event into SQLite.
     *
     * @param event event to store
     * @return generated database ID, or -1 if insertion fails
     */
    public long insertEvent(Event event) {

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = eventToContentValues(event);

        return db.insert(TABLE_EVENTS, null, values);
    }

    /**
     * Retrieves all saved events from SQLite.
     *
     * @return list of events ordered by database ID, newest first
     */
    public ArrayList<Event> getAllEvents() {

        ArrayList<Event> events = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        String orderBy = COLUMN_ID + " DESC";

        try (Cursor cursor = db.query(
                TABLE_EVENTS,
                null,
                null,
                null,
                null,
                null,
                orderBy
        )) {

            int idIndex = cursor.getColumnIndexOrThrow(COLUMN_ID);
            int nameIndex = cursor.getColumnIndexOrThrow(COLUMN_NAME);
            int dateIndex = cursor.getColumnIndexOrThrow(COLUMN_DATE);
            int locationIndex = cursor.getColumnIndexOrThrow(COLUMN_LOCATION);
            int organiserIndex = cursor.getColumnIndexOrThrow(COLUMN_ORGANISER);
            int typeIndex = cursor.getColumnIndexOrThrow(COLUMN_TYPE);
            int statusIndex = cursor.getColumnIndexOrThrow(COLUMN_STATUS);

            while (cursor.moveToNext()) {

                long id = cursor.getLong(idIndex);
                String name = cursor.getString(nameIndex);
                String date = cursor.getString(dateIndex);
                String location = cursor.getString(locationIndex);
                String organiser = cursor.getString(organiserIndex);
                String type = cursor.getString(typeIndex);
                String status = cursor.getString(statusIndex);

                Event event = new Event(
                        id,
                        name,
                        date,
                        location,
                        organiser,
                        type,
                        status
                );

                events.add(event);
            }
        }

        return events;
    }

    /**
     * Updates an existing event using its database ID.
     *
     * @param event event containing the updated values and existing ID
     * @return true if a database record was updated
     */
    public boolean updateEvent(Event event) {

        if (event.getId() <= 0) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = eventToContentValues(event);

        int rowsUpdated = db.update(
                TABLE_EVENTS,
                values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(event.getId())}
        );

        return rowsUpdated > 0;
    }

    /**
     * Deletes an event by its database ID.
     *
     * @param eventId ID of the event to delete
     * @return true if a database record was deleted
     */
    public boolean deleteEvent(long eventId) {

        if (eventId <= 0) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        int rowsDeleted = db.delete(
                TABLE_EVENTS,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(eventId)}
        );

        return rowsDeleted > 0;
    }

    /**
     * Converts an Event object into values suitable for SQLite.
     *
     * The ID is omitted because SQLite generates it automatically.
     */
    private ContentValues eventToContentValues(Event event) {

        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, event.getName());
        values.put(COLUMN_DATE, event.getDate());
        values.put(COLUMN_LOCATION, event.getLocation());
        values.put(COLUMN_ORGANISER, event.getOrganiser());
        values.put(COLUMN_TYPE, event.getType());
        values.put(COLUMN_STATUS, event.getStatus());

        return values;
    }
}
