package catering.businesslogic.evaluation;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.user.User;
import catering.persistence.PersistenceManager;
import catering.util.DateUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class EvaluationManagerTest {

    private static CatERing app;
    static EvaluationManager evaluationManager;

    static Evaluation to_update;
    static Evaluation to_delete;

    static User to_evaluate;

    private static User manager;
    @BeforeAll
    static void init() {
        PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql");
        app = CatERing.getInstance();
        evaluationManager = app.getEvaluationMgr();
        try{
            to_update = evaluationManager.getEvaluation(1);
            to_delete = evaluationManager.getEvaluation(2);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @BeforeEach
    void setUp() {

        try {
            manager = User.load("giovanni_ferrari");
            assertNotNull(manager, "Manager user should be loaded");
            assertTrue(manager.isManager(), "User should have manager role");
            to_evaluate = User.load(1);

            // Login as manager
            app.getUserManager().fakeLogin(manager.getUserName());

            assertEquals(manager, app.getUserManager().getCurrentUser(), "Current user should be the manager");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void createEvaluation() {
        try{

            evaluationManager.createEvaluation("valutazione nuova",  Date.valueOf("2025-11-18"), to_evaluate,manager);
        }catch (Exception  e){
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @Test
    void updateEvaluation() {
        try{
            to_update.setEvaluation("valutazione cambiata");
            evaluationManager.updateEvaluation(to_update,"valutazione cambiata",to_update.date);
        } catch (Exception e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }

    }

    @Test
    void deleteEvaluation() {

        try{
            evaluationManager.deleteEvaluation(to_delete);
        } catch (Exception e) {
            fail("Exception should not be thrown: " + e.getMessage());
        }
    }

    @Test
    void createEvaluationWithNullDateShouldFail() {
        assertThrows(IllegalArgumentException.class, () -> {
            evaluationManager.createEvaluation("valutazione con data nulla", null, to_evaluate, manager);
        });
    }

    @Test
    void createEvaluationWithNullUserShouldFail() {
        assertThrows(IllegalArgumentException.class, () -> {
            evaluationManager.createEvaluation("valutazione con utente nullo", Date.valueOf("2025-10-10"), null, manager);
        });
    }

    @Test
    void updateEvaluationWithInvalidTextShouldFail() {
        assertThrows(IllegalArgumentException.class, () -> {
            evaluationManager.updateEvaluation(to_update, null, to_update.date);
        });
    }
}