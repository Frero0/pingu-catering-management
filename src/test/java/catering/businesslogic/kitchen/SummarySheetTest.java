package catering.businesslogic.kitchen;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;

import java.sql.Date;
import java.sql.Time;
import java.util.logging.Logger;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.event.Event;
import catering.businesslogic.event.Service;
import catering.businesslogic.shift.Shift;
import catering.businesslogic.user.User;
import catering.persistence.PersistenceManager;
import catering.util.LogManager;

@TestMethodOrder(OrderAnnotation.class)
public class SummarySheetTest {

    private static final Logger LOGGER = LogManager.getLogger(SummarySheetTest.class);

    private static CatERing app;
    private static User chef;
    private static User cook;
    private static Event testEvent;
    private static Service testService;

    @BeforeAll
    static void init() {
        PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql");
        app = CatERing.getInstance();
    }

    @BeforeEach
    void setup() {

        try {
            // Set up the chef user
            chef = User.load("antonio_esposito");
            assertNotNull(chef, "Chef user should be loaded");
            assertTrue(chef.isChef(), "User should have chef role");

            // Set up the cook user
            cook = User.load("luca_bianchi");
            assertNotNull(cook, "Cook user should be loaded");

            // Set up event and service
            testEvent = Event.loadByName("Gala Aziendale Annuale");
            assertNotNull(testEvent, "Test event should be loaded");

            testService = Service.loadByName("Pranzo Buffet Aziendale");
            assertNotNull(testService, "Test service should be loaded");

            // Login as chef
            app.getUserManager().fakeLogin(chef.getUserName());

            assertEquals(chef, app.getUserManager().getCurrentUser(), "Current user should be the chef");

        } catch (UseCaseLogicException e) {
            LOGGER.severe(e.getMessage());
        }

    }

    @Test
    @Order(1)
    void testSummarySheetCreation() {
        LOGGER.info("Testing summary sheet creation");

        try {
            // Create summary sheet
            SummarySheet sheet = app.getKitchenTaskManager().generateSummarySheet(testEvent, testService);

            // Verify summary sheet was created properly
            assertNotNull(sheet, "Summary sheet should not be null");
            assertEquals(chef, sheet.getOwner(), "Sheet owner should be the chef who created it");
            assertNotNull(sheet.getTaskList(), "Task list should not be null");
            assertTrue(sheet.getTaskList().size() > 0, "Task list should contain tasks");

            LOGGER.info("Created summary sheet: " + sheet.toString());
        } catch (UseCaseLogicException e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @Test
    @Order(2)
    void testTaskAssignment() {
        LOGGER.info("Testing task assignment to cook");

        try {
            // Create summary sheet
            SummarySheet sheet = app.getKitchenTaskManager().generateSummarySheet(testEvent, testService);
            assertNotNull(sheet, "Summary sheet should not be null");
            assertTrue(sheet.getTaskList().size() > 0, "Task list should contain tasks");

            // Get the first task
            KitchenTask taskToAssign = sheet.getTaskList().get(0);
            assertNotNull(taskToAssign, "Task to assign should not be null");

            // Create a shift
            Date shiftDate = Date.valueOf("2025-04-07");
            Time startTime = Time.valueOf("09:00:00");
            Time endTime = Time.valueOf("14:00:00");
            Shift shift = new Shift(shiftDate, startTime, endTime);
            shift.saveShift();
            shift.addBooking(cook);

            // Assign the task
            Assignment assignment = app.getKitchenTaskManager().assignTask(taskToAssign, shift, cook);

            // Verify assignment
            assertNotNull(assignment, "Assignment should not be null");
            assertEquals(taskToAssign, assignment.getTask(), "Assignment should reference the correct task");
            assertEquals(cook, assignment.getCook(), "Assignment should reference the correct cook");
            assertEquals(shift, assignment.getShift(), "Assignment should reference the correct shift");

            // Verify assignment is in sheet's assignment list
            assertTrue(sheet.getAssignments().contains(assignment),
                    "Sheet's assignment list should contain the new assignment");

            LOGGER.info("Successfully assigned task. Assignment details: " +
                    "Task: " + assignment.getTask().getDescription() +
                    ", Cook: " + assignment.getCook().getUserName() +
                    ", Shift: " + assignment.getShift().getDate() + " " +
                    assignment.getShift().getStartTime() + "-" +
                    assignment.getShift().getEndTime());

            LOGGER.info(sheet.toString());
        } catch (UseCaseLogicException e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @Test
    @Order(3)
    void assignTaskFailsIfCookNotInShift() {
        LOGGER.info("Testing failure on assigning task to unbooked cook");

        try {
            SummarySheet sheet = app.getKitchenTaskManager().generateSummarySheet(testEvent, testService);
            assertNotNull(sheet);
            assertTrue(sheet.getTaskList().size() > 0);

            KitchenTask task = sheet.getTaskList().get(0);
            assertNotNull(task);

            // Shift creato ma cook NON aggiunto
            Date shiftDate = Date.valueOf("2025-04-08");
            Time startTime = Time.valueOf("10:00:00");
            Time endTime = Time.valueOf("15:00:00");
            Shift shift = new Shift(shiftDate, startTime, endTime);

            // Tentativo di assegnare task
            assertThrows(UseCaseLogicException.class, () -> {
                app.getKitchenTaskManager().assignTask(task, shift, cook);
            });

        } catch (Exception e) {
            fail("Unexpected exception during setup: " + e.getMessage());
        }
    }

    @Test
    @Order(3)
    void assignTaskFailsIfNotChef() {
        LOGGER.info("Testing failure when assigning task as non-chef");

        try {
            SummarySheet sheet = app.getKitchenTaskManager().generateSummarySheet(testEvent, testService);
            KitchenTask task = sheet.getTaskList().get(0);

            Date shiftDate = Date.valueOf("2025-04-07");
            Time startTime = Time.valueOf("09:00:00");
            Time endTime = Time.valueOf("14:00:00");
            Shift shift = new Shift(shiftDate, startTime, endTime);
            shift.saveShift(); // Assicura ID valido

            // 💡 Se cook è già prenotato per questo shift, rimuovilo
            if (shift.isBooked(cook)) {
                shift.removeBookedUser(cook);
            }
            shift.addBooking(cook);

            // Login come cook (NON chef)
            app.getUserManager().fakeLogin(cook.getUserName());

            // Questo dovrebbe fallire perché cook non è chef
            assertThrows(UseCaseLogicException.class, () -> {
                app.getKitchenTaskManager().assignTask(task, shift, cook);
            });

        } catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    @Order(5)
    void summarySheetCreationFailsIfNotChef() {
        LOGGER.info("Testing failure of summary sheet creation by non-chef");

        try {
            // Login come cook (non chef)
            app.getUserManager().fakeLogin(cook.getUserName());

            assertThrows(UseCaseLogicException.class, () -> {
                app.getKitchenTaskManager().generateSummarySheet(testEvent, testService);
            });

            // Ritorniamo login come chef
            app.getUserManager().fakeLogin(chef.getUserName());

        } catch (Exception e) {
            fail("Unexpected exception during test setup: " + e.getMessage());
        }
    }
}
