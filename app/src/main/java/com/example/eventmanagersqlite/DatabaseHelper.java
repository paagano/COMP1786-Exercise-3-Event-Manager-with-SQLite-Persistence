package com.example.eventmanagersqlite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

/**
 * Database helper for the Event Manager app.
 *
 * This class sits on top of Android's SQLiteOpenHelper and handles all
 * communication with the SQLite database. It is responsible for creating
 * the "events" table the first time the app runs, and it provides simple
 * methods to insert, read, update and delete events.
 *
 * All event data is stored on the device, so it survives app restarts
 * and the user closing the app.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Name of the SQLite database file on the device.
    private static final String DATABASE_NAME = "event_manager.db";

    // Database schema version. Bump this when the table structure changes
    // so that onUpgrade() can migrate old data.
    private static final int DATABASE_VERSION = 1;

    // Name of the table that stores the events.
    private static final String TABLE_EVENTS = "events";

    // Column names used in the events table.
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_LOCATION = "location";
    private static final String COLUMN_ORGANISER = "organiser";
    private static final String COLUMN_TYPE = "type";
    private static final String COLUMN_STATUS = "status";

    /*
     * SQL used to create the events table.
     *
     * The id column is an auto-incrementing primary key, so SQLite assigns
     * a unique integer to every row automatically. Every other column is
     * declared NOT NULL to make sure an event cannot be saved with missing
     * details.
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
     * Creates a helper that points at the app's SQLite database.
     *
     * The database is not opened right away. SQLiteOpenHelper only opens
     * (or creates) it the first time getReadableDatabase() or
     * getWritableDatabase() is called.
     */
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Called once, the first time the database is created.
     *
     * We simply run the CREATE TABLE statement so the events table exists
     * before any of the CRUD methods are used.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_EVENTS_TABLE);
    }

    /**
     * Called when the database version number is increased.
     *
     * There is nothing to migrate yet because we only have version 1.
     * When a future version changes the table structure, the migration
     * logic (for example, ALTER TABLE or copying data into a new table)
     * should be added here.
     */
    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {
        // No migration needed for version 1.
    }

    /**
     * Inserts a new event into the events table.
     *
     * Takes the Event object to save, and returns the auto-generated
     * row ID, or -1 if the insert failed.
     */
    public long insertEvent(Event event) {

        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = eventToContentValues(event);

        return db.insert(TABLE_EVENTS, null, values);
    }

    /**
     * Reads every event from the database.
     *
     * Rows are returned newest first (highest ID first), which matches the
     * order the events are usually displayed in the UI. Returns a list of
     * all stored events.
     */
    public ArrayList<Event> getAllEvents() {

        ArrayList<Event> events = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        // Sort by ID descending so the most recently added event is first.
        String orderBy = COLUMN_ID + " DESC";

        /*
         * The cursor is used in a try-with-resources block so it is closed
         * automatically, even if an exception is thrown while reading rows.
         */
        try (Cursor cursor = db.query(
                TABLE_EVENTS,
                null,
                null,
                null,
                null,
                null,
                orderBy
        )) {

            // Look up column indexes once, outside the loop, for efficiency.
            int idIndex = cursor.getColumnIndexOrThrow(COLUMN_ID);
            int nameIndex = cursor.getColumnIndexOrThrow(COLUMN_NAME);
            int dateIndex = cursor.getColumnIndexOrThrow(COLUMN_DATE);
            int locationIndex = cursor.getColumnIndexOrThrow(COLUMN_LOCATION);
            int organiserIndex = cursor.getColumnIndexOrThrow(COLUMN_ORGANISER);
            int typeIndex = cursor.getColumnIndexOrThrow(COLUMN_TYPE);
            int statusIndex = cursor.getColumnIndexOrThrow(COLUMN_STATUS);

            // Walk through each row and turn it into an Event object.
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
     * Updates an existing event, matching it by its database ID.
     *
     * Takes the event that carries the new values and the existing ID,
     * and returns true if a row was actually updated.
     */
    public boolean updateEvent(Event event) {

        // An event without a valid ID was never saved, so there is nothing
        // to update.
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
     * Deletes the event that matches the given database ID.
     *
     * Takes the ID of the event to remove, and returns true if a row was
     * actually deleted.
     */
    public boolean deleteEvent(long eventId) {

        // Invalid IDs cannot match any row, so stop early.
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
     * Builds the ContentValues used by insert and update.
     *
     * The ID is deliberately left out: SQLite generates it on insert, and
     * on update the ID is passed separately in the WHERE clause.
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