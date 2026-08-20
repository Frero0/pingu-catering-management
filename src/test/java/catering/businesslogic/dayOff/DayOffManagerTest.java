package catering.businesslogic.dayOff;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.shift.Shift;
import catering.businesslogic.shift.ShiftManager;
import catering.businesslogic.user.User;
import catering.businesslogic.user.UserManager;
import catering.persistence.PersistenceManager;
import org.junit.jupiter.api.*;

import java.sql.Time;
import java.sql.Date;
import java.time.LocalDate;

import java.text.ParseException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DayOffManagerTest {

    private static CatERing app;
    private static DayOffManager dayOffMgr;
    private static ShiftManager shiftMgr;
    private static UserManager userMgr;

    //private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private User testUser;
    private User testUser2;

    /** Ricrea il database, inizializza i manager e fa login del manager di sistema */
    @BeforeAll
    static void init() throws UseCaseLogicException {
        PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql");
        app        = CatERing.getInstance();
        dayOffMgr  = app.getDayOffManager();
        shiftMgr   = app.getShiftManager();
        userMgr    = app.getUserManager();

        // Carica e fai login di un utente con ruolo ORGANIZZATORE
        User sysManager = User.load("giovanni_ferrari");
        assertNotNull(sysManager, "Il manager di sistema deve esistere nel DB");
        assertTrue(sysManager.isManager(), "Il manager di sistema deve avere il ruolo ORGANIZZATORE");
        userMgr.fakeLogin(sysManager.getUserName());
        assertEquals(sysManager, userMgr.getCurrentUser(), "Current user deve essere il manager");
    }

    /** Prepara un utente permanente di prova (crea se non esiste) */
    @BeforeEach
    void setup() throws UseCaseLogicException {
        testUser = User.load("giovanni_ferrari");

//        if (testUser.getId() == 0) {
//            testUser = userMgr.crateUser(
//                    "Giorgio", "Rossi",
//                    "giorgio_rossi",
//                    "giorgio.rossi@demo.it",
//                    "3451234567",
//                    "Via Demo 1",
//                    "RSSGGR80A01H501U",
//                    true,                       // permanente
//                    java.util.Optional.of(20), // giorni ferie
//                    java.util.Optional.empty() // available non usato per permanenti
//            );
//        }
        assertNotNull(testUser, "testUser deve essere creato o caricato");
        assertTrue(testUser.isPermanent(), "testUser deve essere permanente");
    }

//    /** Utility per parse Date da stringa YYYY-MM-DD */
//    private Date date(String iso) {
//        return Date.valueOf(LocalDate.parse(iso, ISO));
//    }

    @Test
    void createDayOff() {
        try{
            dayOffMgr.createDayOff(testUser,
                    datePlusDays(10),
                    datePlusDays(15));
        } catch (DayOffException e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
//        assertTrue(d.getId() > 0, "L'id del DayOff deve essere > 0");
//        assertEquals(start, d.getStartDate());
//        assertEquals(end,   d.getEndDate());
    }

    @Test
    void deleteDayOff() throws ParseException {
        //todo: sostituire la creazione con una query presente nel database e
        Date start = datePlusDays(10);
        Date end   = datePlusDays(12);

        DayOff d = assertDoesNotThrow(() ->
                dayOffMgr.createDayOff(testUser, start, end)
        );

        //todo: delete dovrebbe usare solo id del day off
        assertDoesNotThrow(() -> dayOffMgr.deleteDayOff(testUser, d),
                "deleteDayOff prima dell'inizio non dovrebbe fallire"
        );
    }

    @Test
    void checkCorrectDatesOrder() {
        Date start = datePlusDays(10);
        Date end   = datePlusDays(5);

        DayOffException ex = assertThrows(DayOffException.class, () ->
                dayOffMgr.createDayOff(testUser, start, end)
        );
        assertTrue(ex.getMessage().contains("Invalid date range"));
    }

    @Test
    void DeleteAfterDayOffStarted() {
        Date today     = new Date(System.currentTimeMillis());
        Date yesterday = new Date(today.getTime() - 86_400_000L);
        Date tomorrow  = new Date(today.getTime() + 86_400_000L);

        DayOff d = assertDoesNotThrow(() ->
                dayOffMgr.createDayOff(testUser, yesterday, tomorrow)
        );

        DayOffException ex = assertThrows(DayOffException.class, () ->
                        dayOffMgr.deleteDayOff(testUser, d),
                "deleteDayOff su periodo già iniziato deve fallire"
        );
        assertTrue(ex.getMessage().contains("already started"));
    }

    @Test
    void ChangeDayOffValid() throws DayOffException, ParseException {
        Date start = datePlusDays(10);
        Date end   = datePlusDays(12);

        DayOff d = dayOffMgr.createDayOff(testUser, start, end);

        Date newStart = datePlusDays(20);
        Date newEnd   = datePlusDays(24);
        assertDoesNotThrow(() ->
                        dayOffMgr.changeDayOff(testUser, d, newStart, newEnd, true),
                "changeDayOff in periodo futuro non dovrebbe fallire"
        );

        assertEquals(newStart, d.getStartDate());
        assertEquals(newEnd,   d.getEndDate());
    }

    @Test
    void ChangeDayOffConflictWithShift()  {

        try{
            Date start = datePlusDays(10);
            Date end   = datePlusDays(12);
            DayOff d = dayOffMgr.createDayOff(testUser, start, end);

            Date shiftDate = datePlusDays(20);
            Time t1 = Time.valueOf("09:00:00");
            Time t2 = Time.valueOf("12:00:00");
            Shift sh = shiftMgr.createShift(shiftDate, t1, t2, "Sala Eventi", false);
            shiftMgr.bookUserForShift(sh, testUser);

           assertThrows(DayOffException.class, () -> dayOffMgr.changeDayOff(testUser, d, datePlusDays(20), datePlusDays(24), true));

        }catch (DayOffException e){
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @Test
    void testGetDayOffRequestListEmptyOrPopulated() {
        List<DayOff> list = dayOffMgr.getDayOffRequestList();
        assertNotNull(list);
    }

    @Test
    void ChangeDayOffFailsIfAlreadyStarted() {
        Date today     = new Date(System.currentTimeMillis());
        Date tomorrow  = new Date(today.getTime() + 86400000L); // +1 giorno

        DayOff d = assertDoesNotThrow(() ->
                dayOffMgr.createDayOff(testUser, today, tomorrow)
        );

        Date newStart = new Date(today.getTime() + 86400000L * 2); // +2 giorni

        DayOffException ex = assertThrows(DayOffException.class, () ->
                dayOffMgr.changeDayOff(testUser, d, newStart, null, true)
        );

        assertTrue(ex.getMessage().contains("already started"));
    }

    private static Date datePlusDays(long days) {
        return Date.valueOf(LocalDate.now().plusDays(days));
    }
}
