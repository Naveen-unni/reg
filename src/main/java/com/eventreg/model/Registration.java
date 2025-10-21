package com.eventreg.model;

public class Registration {
    private Long id;
    private Long eventId;
    private String name;
    private String email;

    public Registration() {}

    public Registration(Long id, Long eventId, String name, String email) {
        this.id = id;
        this.eventId = eventId;
        this.name = name;
        this.email = email;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}