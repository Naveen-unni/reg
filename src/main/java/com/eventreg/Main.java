package com.eventreg;

import com.eventreg.db.DatabaseManager;
import com.eventreg.model.Event;
import com.eventreg.model.Registration;
import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Handler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    private static final DatabaseManager db = new DatabaseManager();
    private static final Gson gson = new Gson();

    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> {
            // Serve static files from /public
            config.staticFiles.add("/public", io.javalin.http.staticfiles.Location.CLASSPATH);
            // Enable logging
            config.requestLogger.http((ctx, ms) -> {
                logger.info("Request: {} {} - {} ms", ctx.method(), ctx.path(), ms);
            });
        });

        // Enable CORS for all origins manually
        app.before(ctx -> {
            ctx.header("Access-Control-Allow-Origin", "*");
            ctx.header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            ctx.header("Access-Control-Allow-Headers", "Content-Type, Authorization");
            ctx.header("Access-Control-Max-Age", "3600");
        });

        // Handle CORS preflight requests
        app.options("/*", ctx -> {
            ctx.status(200);
        });

        app.start(8080);

        // Serve frontend at root
        app.get("/", ctx -> ctx.redirect("/public/index.html"));

        // API routes
        app.get("/api/events", getAllEvents());
        app.get("/api/events/{id}", getEventById());
        app.post("/api/events", createEvent());
        app.put("/api/events/{id}", updateEvent());
        app.delete("/api/events/{id}", deleteEvent());
        app.get("/api/events/{eventId}/registrations", getRegistrationsByEventId());
        app.post("/api/registrations", createRegistration());

        // Handle 404
        app.error(404, ctx -> {
            ctx.status(404).result("{\"message\": \"Not found\"}");
        });
    }

    private static Handler getAllEvents() {
        return ctx -> {
            ctx.json(db.findAllEvents());
            logger.info("Fetched all events");
        };
    }

    private static Handler getEventById() {
        return ctx -> {
            Long id = Long.parseLong(ctx.pathParam("id"));
            Event event = db.findEventById(id);
            if (event != null) {
                ctx.json(event);
                logger.info("Fetched event with id: {}", id);
            } else {
                ctx.status(404).result("{\"message\": \"Event not found\"}");
                logger.warn("Event not found with id: {}", id);
            }
        };
    }

    private static Handler createEvent() {
        return ctx -> {
            Event event = gson.fromJson(ctx.body(), Event.class);
            Event saved = db.saveEvent(event);
            ctx.status(201).json(saved);
            logger.info("Created event: {}", saved.getName());
        };
    }

    private static Handler updateEvent() {
        return ctx -> {
            Long id = Long.parseLong(ctx.pathParam("id"));
            Event event = db.findEventById(id);
            if (event == null) {
                ctx.status(404).result("{\"message\": \"Event not found\"}");
                logger.warn("Event not found for update with id: {}", id);
                return;
            }
            Event updates = gson.fromJson(ctx.body(), Event.class);
            event.setName(updates.getName());
            event.setDate(updates.getDate());
            event.setLocation(updates.getLocation());
            event.setDescription(updates.getDescription());
            ctx.json(db.saveEvent(event));
            logger.info("Updated event with id: {}", id);
        };
    }

    private static Handler deleteEvent() {
        return ctx -> {
            Long id = Long.parseLong(ctx.pathParam("id"));
            if (db.findEventById(id) == null) {
                ctx.status(404).result("{\"message\": \"Event not found\"}");
                logger.warn("Event not found for deletion with id: {}", id);
                return;
            }
            db.deleteEvent(id);
            ctx.status(204);
            logger.info("Deleted event with id: {}", id);
        };
    }

    private static Handler getRegistrationsByEventId() {
        return ctx -> {
            Long eventId = Long.parseLong(ctx.pathParam("eventId"));
            ctx.json(db.findRegistrationsByEventId(eventId));
            logger.info("Fetched registrations for event id: {}", eventId);
        };
    }

    private static Handler createRegistration() {
        return ctx -> {
            Registration registration = gson.fromJson(ctx.body(), Registration.class);
            ctx.status(201).json(db.saveRegistration(registration));
            logger.info("Created registration for event id: {}", registration.getEventId());
        };
    }
}