package catering.businesslogic;

import catering.businesslogic.dayOff.DayOff;
import catering.businesslogic.dayOff.DayOffException;
import catering.businesslogic.dayOff.DayOffManager;
import catering.businesslogic.shift.ShiftManager;
import catering.businesslogic.user.User;
import catering.businesslogic.user.UserException;
import catering.businesslogic.user.UserManager;
import catering.persistence.PersistenceManager;
import org.junit.jupiter.api.*;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CatERingTest {

    private static CatERing app;
    private static DayOffManager dayOffMgr;
    private static ShiftManager shiftMgr;
    private static UserManager userMgr;

    @BeforeAll
    static void init() throws UseCaseLogicException {
        assertTrue(PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql"));
        app        = CatERing.getInstance();
        dayOffMgr  = app.getDayOffManager();
        shiftMgr   = app.getShiftManager();
        userMgr    = app.getUserManager();
    }

    @Test
    @Order(1)
    void dayOffUseCase() {
        System.out.println("\n START: DayOff use case test");

        try {
            // STEP 1: Manager login
            User sysManager = User.load("giovanni_ferrari");
            assertAll("System Manager",
                    () -> assertNotNull(sysManager, "Il manager di sistema deve esistere nel DB"),
                    () -> assertTrue(sysManager.isManager(), "Il manager deve avere il ruolo ORGANIZZATORE")
            );
            userMgr.fakeLogin(sysManager.getUserName());
            assertEquals(sysManager, userMgr.getCurrentUser(), "L'utente loggato deve essere il manager");

            // STEP 2: Carica utente permanente
            User testUser = User.load("giulia_rossi");
            assertAll("Utente di test",
                    () -> assertNotNull(testUser, "testUser deve essere caricato"),
                    () -> assertTrue(testUser.isPermanent(), "testUser deve essere permanente")
            );

            // STEP 3: DayOff su periodo già passato → deve fallire in delete
            DayOff invalidDayOff = dayOffMgr.createDayOff(
                    testUser,
                    datePlusDays(-1),
                    datePlusDays(1)
            );
            assertNotNull(invalidDayOff, "DayOff iniziale creato (anche se il periodo è in corso)");

            assertThrows(DayOffException.class, () -> {
                dayOffMgr.deleteDayOff(testUser, invalidDayOff);
            }, "Non si può cancellare un DayOff già iniziato");

            // STEP 4: DayOff valido
            DayOff futureDayOff = assertDoesNotThrow(() ->
                            dayOffMgr.createDayOff(testUser, datePlusDays(10), datePlusDays(12)),
                    "Creazione di DayOff valido non deve fallire"
            );

            // STEP 5: Date invertite → deve fallire
            assertThrows(DayOffException.class, () ->
                            dayOffMgr.createDayOff(testUser, datePlusDays(12), datePlusDays(10)),
                    "Creazione DayOff con date invertite deve fallire"
            );

            // STEP 6: Cancellazione DayOff valido
            dayOffMgr.deleteDayOff(testUser, futureDayOff);

            // STEP 7: Modifica futura su DayOff ancora valido
            DayOff toEdit = dayOffMgr.createDayOff(testUser,
                    datePlusDays(20),
                    datePlusDays(22)
            );

            assertDoesNotThrow(() -> {
                dayOffMgr.changeDayOff(testUser, toEdit, datePlusDays(30), datePlusDays(34), true);
            }, "Modifica DayOff nel futuro non deve fallire");

            System.out.println(" DayOff use case completato con successo.");

        } catch (Exception e) {
            fail(" Errore inatteso nel DayOff use case: " + e.getMessage());
        }
    }

    @Test
    @Order(2)
    void userManagementUseCase() {
        System.out.println("\n START: User management use case test");

        try {
            // STEP 1: Login come manager
            User sysManager = User.load("giovanni_ferrari");
            assertAll("System Manager",
                    () -> assertNotNull(sysManager),
                    () -> assertTrue(sysManager.isManager())
            );
            userMgr.fakeLogin(sysManager.getUserName());
            assertEquals(sysManager, userMgr.getCurrentUser());

            // STEP 2: Crea utente occasionale
            User newUser = userMgr.createUser(
                    "Alice", "Demo", "alice_demo",
                    "alice@example.test", "0000000003", "Demo address 3",
                    "TESTUSER00000003", false, Optional.empty(), Optional.of(true)
            );
            assertNotNull(newUser, "L'utente occasionale è stato creato correttamente");

            // STEP 3: Cambio stato in permanente
            userMgr.changeUserStatusToPermanent(newUser, 10, Date.valueOf(LocalDate.now().minusYears(1)));
            assertTrue(User.load(newUser.getId()).isPermanent(), "L'utente è ora permanente");

            // STEP 4: Modifica email
            newUser.setEmail("emailCambiata@change.com");
            userMgr.updateUser(newUser);
            assertEquals("emailCambiata@change.com", User.load(newUser.getId()).getEmail());

            // STEP 5: Eliminazione e verifica
            userMgr.deleteUser(newUser);
            assertThrows(UserException.class, () -> User.load(newUser.getId()), "L'utente dovrebbe essere stato eliminato");

            System.out.println("User management use case completato con successo.");

        } catch (Exception e) {
            fail("Errore inatteso nel user management use case: " + e.getMessage());
        }
    }

    private static Date datePlusDays(long days) {
        return Date.valueOf(LocalDate.now().plusDays(days));
    }
}
