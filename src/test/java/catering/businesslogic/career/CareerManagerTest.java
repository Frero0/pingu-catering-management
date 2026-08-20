package catering.businesslogic.career;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.user.User;
import catering.persistence.PersistenceManager;
import catering.util.DateUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class CareerManagerTest {
    private static CatERing app;
    private CareerManager careerManager;

    private User user;
    private static User manager;

    @BeforeAll
    static void init() {
        PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql");
        app = CatERing.getInstance();
    }

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1); // Simuliamo un utente staff generico con ID 1
        careerManager = app.getCareerMgr();

        try {
            manager = User.load("giovanni_ferrari");
            assertNotNull(manager, "Manager user should be loaded");
            assertTrue(manager.isManager(), "User should have manager role");

            // Login come manager
            app.getUserManager().fakeLogin(manager.getUserName());
            assertEquals(manager, app.getUserManager().getCurrentUser(), "Current user should be the manager");
        } catch (UseCaseLogicException e) {
            fail("Manager login/setup failed: " + e.getMessage());
        }
    }

    @Test
    void createCareer() {
        try {
            Date hire = DateUtils.safeValueOf("2020-05-17");
            Date dismissal = DateUtils.safeValueOf("2024-05-17");

            Career career = careerManager.createCareer(hire, dismissal, user);
            assertNotNull(career, "Career object should not be null");
            assertEquals(user, career.getStaff(), "Career should be assigned to the correct user");
            assertEquals(hire, career.getDateOfHire(), "Hire date should match");
            assertEquals(dismissal, career.getDismissalDate(), "Dismissal date should match");
        } catch (Exception e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @Test
    void createCareerFailsIfNotManager() {
        try {
            User notManager = User.load("marco_laguardia");
            assertNotNull(notManager, "Not-manager user should be loaded");
            assertFalse(notManager.isManager(), "This user should NOT be a manager");

            app.getUserManager().fakeLogin(notManager.getUserName());

            Date hire = DateUtils.safeValueOf("2020-01-01");
            Date dismissal = DateUtils.safeValueOf("2022-01-01");

            assertThrows(UseCaseLogicException.class, () -> {
                careerManager.createCareer(hire, dismissal, user);
            }, "Should throw UseCaseLogicException if user is not manager");

        } catch (Exception e) {
            fail("Setup failed: " + e.getMessage());
        }
    }

    @Test
    void createCareerWithNullHireDateShouldFail() {
        Date dismissal = DateUtils.safeValueOf("2024-05-17");
        assertThrows(IllegalArgumentException.class, () -> {
            careerManager.createCareer(null, dismissal, user);
        });
    }

    @Test
    void createCareerWithDismissalBeforeHireShouldFail() {
        Date hire = DateUtils.safeValueOf("2024-05-17");
        Date dismissal = DateUtils.safeValueOf("2020-05-17"); // Invertito
        assertThrows(IllegalArgumentException.class, () -> {
            careerManager.createCareer(hire, dismissal, user);
        });
    }
}
