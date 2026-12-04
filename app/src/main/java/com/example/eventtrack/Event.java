package com.example.eventtrack;

public class Event {

    private int id;
    private String name;
    private String date;
    private String location;
    private String organiser;
    private String type;
    private String status;

    public Event(int id, String name, String date,
                 String location, String organiser,
                 String type, String status) {

        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
        this.status = status;
    }

    public int getId() {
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