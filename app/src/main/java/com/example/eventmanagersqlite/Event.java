
package com.example.eventmanagersqlite;

/**
 * Represents an event managed by the Event Manager application.
 *
 * Exercise 3 introduces SQLite persistence, event status tracking,
 * editing and deletion of existing events.
 *
 * The database ID uniquely identifies each stored event.
 * A new event uses ID 0 until SQLite assigns its database ID.
 */
public class Event {

    private final long id;
    private final String name;
    private final String date;
    private final String location;
    private final String organiser;
    private final String type;
    private final String status;

    /**
     * Creates an event with its database ID and complete details.
     * Used when retrieving existing events from SQLite.
     */
    public Event(
            long id,
            String name,
            String date,
            String location,
            String organiser,
            String type,
            String status
    ) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
        this.status = status;
    }

    /**
     * Creates a new event before it is inserted into SQLite.
     * SQLite will generate its database ID during insertion.
     */
    public Event(
            String name,
            String date,
            String location,
            String organiser,
            String type,
            String status
    ) {
        this(
                0,
                name,
                date,
                location,
                organiser,
                type,
                status
        );
    }

    /**
     * Creates a new event with a default status ("Upcoming").
     */
    public Event(
            String name,
            String date,
            String location,
            String organiser,
            String type
    ) {
        this(
                0,
                name,
                date,
                location,
                organiser,
                type,
                "Upcoming"
        );
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public String getOrganiser() {
        return organiser;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }
}
