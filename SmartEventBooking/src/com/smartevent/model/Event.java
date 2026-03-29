package com.smartevent.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * OOP Model: Represents an Event entity.
 */
public class Event {

    private int id;
    private String name;
    private LocalDate date;
    private LocalTime time;
    private String venue;
    private String category;
    private int totalSeats;
    private int availableSeats;
    private String description;
    private boolean featured;

    // ── Constructors ──────────────────────────────────────────

    public Event() {}

    public Event(String name, LocalDate date, LocalTime time,
                 String venue, String category, int totalSeats, String description) {
        this.name           = name;
        this.date           = date;
        this.time           = time;
        this.venue          = venue;
        this.category       = category;
        this.totalSeats     = totalSeats;
        this.availableSeats = totalSeats;
        this.description    = description;
    }

    // ── Getters & Setters ─────────────────────────────────────

    public int     getId()             { return id; }
    public void    setId(int id)       { this.id = id; }

    public String  getName()           { return name; }
    public void    setName(String n)   { this.name = n; }

    public LocalDate getDate()         { return date; }
    public void    setDate(LocalDate d){ this.date = d; }

    public LocalTime getTime()         { return time; }
    public void    setTime(LocalTime t){ this.time = t; }

    public String  getVenue()          { return venue; }
    public void    setVenue(String v)  { this.venue = v; }

    public String  getCategory()       { return category; }
    public void    setCategory(String c){ this.category = c; }

    public int     getTotalSeats()     { return totalSeats; }
    public void    setTotalSeats(int s){ this.totalSeats = s; }

    public int     getAvailableSeats() { return availableSeats; }
    public void    setAvailableSeats(int s){ this.availableSeats = s; }

    public String  getDescription()    { return description; }
    public void    setDescription(String d){ this.description = d; }

    public boolean isFeatured()        { return featured; }
    public void    setFeatured(boolean f){ this.featured = f; }

    /** Convenience: seats that have been booked. */
    public int getBookedSeats() { return totalSeats - availableSeats; }

    @Override
    public String toString() {
        return String.format("Event[%d] %s (%s) on %s at %s", id, name, category, date, venue);
    }
}
