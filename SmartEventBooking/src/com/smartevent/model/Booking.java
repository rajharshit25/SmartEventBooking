package com.smartevent.model;

import java.time.LocalDateTime;

/**
 * OOP Model: Represents a Booking linking a User to an Event.
 */
public class Booking {

    private int           id;
    private int           eventId;
    private int           userId;
    private int           seatsBooked;
    private LocalDateTime bookingDate;
    private String        status;

    // Denormalized display fields
    private String eventName;
    private String userName;
    private String userEmail;

    public Booking() {}

    public Booking(int eventId, int userId, int seatsBooked) {
        this.eventId     = eventId;
        this.userId      = userId;
        this.seatsBooked = seatsBooked;
        this.status      = "CONFIRMED";
        this.bookingDate = LocalDateTime.now();
    }

    public int           getId()              { return id; }
    public void          setId(int id)        { this.id = id; }

    public int           getEventId()         { return eventId; }
    public void          setEventId(int i)    { this.eventId = i; }

    public int           getUserId()          { return userId; }
    public void          setUserId(int i)     { this.userId = i; }

    public int           getSeatsBooked()     { return seatsBooked; }
    public void          setSeatsBooked(int s){ this.seatsBooked = s; }

    public LocalDateTime getBookingDate()     { return bookingDate; }
    public void          setBookingDate(LocalDateTime d){ this.bookingDate = d; }

    public String        getStatus()          { return status; }
    public void          setStatus(String s)  { this.status = s; }

    public String        getEventName()       { return eventName; }
    public void          setEventName(String n){ this.eventName = n; }

    public String        getUserName()        { return userName; }
    public void          setUserName(String n){ this.userName = n; }

    public String        getUserEmail()       { return userEmail; }
    public void          setUserEmail(String e){ this.userEmail = e; }

    @Override
    public String toString() {
        return String.format("Booking[%d] %s booked %d seat(s) for %s [%s]",
                id, userName, seatsBooked, eventName, status);
    }
}
