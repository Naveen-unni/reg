package com.eventreg.db;

import com.eventreg.model.Event;
import com.eventreg.model.Registration;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:eventreg.db";

    public DatabaseManager() {
        createTables();
        seedData();
    }

    private void createTables() {
        String eventsSql = "CREATE TABLE IF NOT EXISTS events (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "date TEXT NOT NULL, " +
                "location TEXT NOT NULL, " +
                "description TEXT NOT NULL)";
        String registrationsSql = "CREATE TABLE IF NOT EXISTS registrations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "event_id INTEGER NOT NULL, " +
                "name TEXT NOT NULL, " +
                "email TEXT NOT NULL, " +
                "FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE)";

        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            conn.createStatement().execute(eventsSql);
            conn.createStatement().execute(registrationsSql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void seedData() {
        // Insert sample events if none exist
        List<Event> events = findAllEvents();
        if (events.isEmpty()) {
            List<Event> seedEvents = List.of(
                new Event(null, "Annual Tech Summit 2025", "2025-11-15", "Convention Center, Kochi", "Join industry leaders to explore the future of technology."),
                new Event(null, "Global Marketing Expo", "2025-10-20", "Grand Expo Hall, Kochi", "Discover the latest trends in digital marketing."),
                new Event(null, "Health & Wellness Conference", "2025-12-05", "City Arena, Kochi", "A holistic event focused on mental and physical well-being.")
            );
            for (Event event : seedEvents) {
                saveEvent(event);
            }

            // Seed registrations
            Long event1Id = findAllEvents().get(0).getId();
            Long event3Id = findAllEvents().get(2).getId();
            saveRegistration(new Registration(null, event1Id, "Alice Johnson", "alice@example.com"));
            saveRegistration(new Registration(null, event3Id, "Bob Williams", "bob@example.com"));
            saveRegistration(new Registration(null, event1Id, "Charlie Brown", "charlie@example.com"));
        }
    }

    public List<Event> findAllEvents() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                events.add(new Event(rs.getLong("id"), rs.getString("name"), rs.getString("date"),
                        rs.getString("location"), rs.getString("description")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return events;
    }

    public Event findEventById(Long id) {
        String sql = "SELECT * FROM events WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Event(rs.getLong("id"), rs.getString("name"), rs.getString("date"),
                            rs.getString("location"), rs.getString("description"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Event saveEvent(Event event) {
        if (event.getId() == null) {
            // Insert
            String sql = "INSERT INTO events (name, date, location, description) VALUES (?, ?, ?, ?)";
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, event.getName());
                pstmt.setString(2, event.getDate());
                pstmt.setString(3, event.getLocation());
                pstmt.setString(4, event.getDescription());
                pstmt.executeUpdate();
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        event.setId(keys.getLong(1));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            // Update
            String sql = "UPDATE events SET name = ?, date = ?, location = ?, description = ? WHERE id = ?";
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, event.getName());
                pstmt.setString(2, event.getDate());
                pstmt.setString(3, event.getLocation());
                pstmt.setString(4, event.getDescription());
                pstmt.setLong(5, event.getId());
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return event;
    }

    public void deleteEvent(Long id) {
        String sql = "DELETE FROM events WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Registration> findRegistrationsByEventId(Long eventId) {
        List<Registration> registrations = new ArrayList<>();
        String sql = "SELECT * FROM registrations WHERE event_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, eventId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    registrations.add(new Registration(rs.getLong("id"), rs.getLong("event_id"),
                            rs.getString("name"), rs.getString("email")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return registrations;
    }

    public Registration saveRegistration(Registration registration) {
        String sql = "INSERT INTO registrations (event_id, name, email) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setLong(1, registration.getEventId());
            pstmt.setString(2, registration.getName());
            pstmt.setString(3, registration.getEmail());
            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    registration.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return registration;
    }
}