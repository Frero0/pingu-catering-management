package catering.businesslogic.user;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.shift.ShiftManager;
import catering.persistence.PersistenceManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserManagerTest {

    private static CatERing app;
    static UserManager userManager;

    static User user_to_update;
    static User user_to_delete;
    static User occasional_user;
    static User permanent_user;

    private static User manager;
    @BeforeAll
    static void init() {
        PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql");
        app = CatERing.getInstance();

        userManager = app.getUserManager();

        try{
            user_to_update = userManager.getUser("utente_da_modificare");
            user_to_delete = userManager.getUser("utente_da_eliminare");
            occasional_user = userManager.getUser("diventa_permanente");
            permanent_user = userManager.getUser("diventa_occasionale");
        } catch (Exception e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @BeforeEach
    void setup() {
        try {
            manager = User.load("giovanni_ferrari");
            assertNotNull(manager, "Manager user should be loaded");
            assertTrue(manager.isManager(), "User should have manager role");

            // Login as manager
            app.getUserManager().fakeLogin(manager.getUserName());

            assertEquals(manager, app.getUserManager().getCurrentUser(), "Current user should be the manager");
        } catch (UseCaseLogicException e) {
            throw new RuntimeException(e);
        }


    }



    @Test
    void createOccasionalUser() {
        try {
            userManager.createUser("Elena", "Sala", "elena_sala", "elena@example.test",
                    "0000000001", "Demo address 1", "TESTUSER00000001", false,
                    Optional.empty(), Optional.of(true));
        }catch (Exception e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @Test
    void createPermanentUser() {
        try {
            userManager.createUser("Matteo", "Testa", "matteo_testa", "matteo@example.test",
                    "0000000002", "Demo address 2", "TESTUSER00000002", true,
                    Optional.of(15), Optional.empty());
        }catch (Exception e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @Test
    void changeUserToPermanent() {
        try {
            userManager.changeUserStatusToPermanent(occasional_user,10,  Date.valueOf("2025-08-10"));
        } catch (Exception e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @Test
    void changeUserToOccasional() {
        try{
            userManager.changeUserStatusToOccasional(permanent_user,true, Date.valueOf("2025-08-10"), Date.valueOf("2025-09-10"));
        }catch (Exception e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @Test
    void updateUser() {
        try {
            user_to_update.setEmail("emailCambiata@change.com");
            userManager.updateUser(user_to_update);
        }catch (Exception e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @Test
    void deleteUser() {
        //todo: user should not be deleted if it is related with some shift
        try{
            userManager.deleteUser(user_to_delete);
        } catch (Exception e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @AfterAll
    static void getUsers() {
        ArrayList<User> users = null;
        try {
            users = userManager.getUsers();
        }catch (Exception e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }

        assertNotNull(users);
        assertFalse(users.isEmpty());

        users.forEach(user -> System.out.println(user.toString()));
    }
}
