package catering.businesslogic.event;

import catering.businesslogic.CatERing;
import catering.businesslogic.user.User;
import catering.persistence.PersistenceManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.sql.Time;

import static org.junit.jupiter.api.Assertions.*;

class EventManagerTest {
    private CatERing app;
    private EventManager manager;

    @BeforeEach
    void setUp() throws Exception {
        assertTrue(PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql"));
        app = CatERing.getInstance();
        manager = app.getEventManager();
        app.getUserManager().fakeLogin("francesca_conti");
    }

    @Test
    void organizerCreatesExactlyOneEvent() {
        int before = manager.getEvents().size();
        Event created = manager.createEvent("Wedding reception", Date.valueOf("2026-10-10"),
                Date.valueOf("2026-10-10"), User.load("antonio_esposito"));

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("francesca_conti", created.getOrganizer().getUserName());
        assertEquals(before + 1, manager.getEvents().size());
    }

    @Test
    void assignedStaffPersistsAndCanBeRemoved() throws Exception {
        Event event = manager.getEvents().get(0);
        User person = User.load("francesca_conti");

        manager.assignStaff(event, person);
        assertTrue(Event.loadById(event.getId()).getStaff().contains(person));

        manager.removeStaff(event, person);
        assertFalse(Event.loadById(event.getId()).getStaff().contains(person));
    }

    @Test
    void organizerCreatesExactlyOneService() throws Exception {
        Event event = manager.getEvents().get(0);
        manager.selectEvent(event);
        int before = event.getServices().size();

        Service created = manager.createService("Welcome aperitif", Date.valueOf("2026-09-15"),
                Time.valueOf("18:00:00"), Time.valueOf("19:30:00"), "Garden");

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals(before + 1, Event.loadById(event.getId()).getServices().size());
    }

    @Test
    void nonOrganizerCannotCreateEvent() throws Exception {
        app.getUserManager().fakeLogin("luca_bianchi");
        assertThrows(IllegalStateException.class, () -> manager.createEvent("Unauthorized",
                Date.valueOf("2026-10-10"), Date.valueOf("2026-10-10"), User.load("antonio_esposito")));
    }
}
