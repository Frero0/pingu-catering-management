package catering.businesslogic.evaluation;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.user.User;

import java.sql.Date;
import java.util.ArrayList;

public class EvaluationManager {
    private final ArrayList<EvaluationEventReceiver> eventReceivers;

    public EvaluationManager() {
        eventReceivers = new ArrayList<>();
    }

    public Evaluation createEvaluation(String evaluation, Date date, User user, User manager) throws EvaluationException {
        User currentUser = CatERing.getInstance().getUserManager().getCurrentUser();

        if (evaluation == null || evaluation.trim().isEmpty() || date == null || user == null || manager == null) {
            throw new IllegalArgumentException("Valori nulli non ammessi per creare una valutazione.");
        }

        if (currentUser == null || !manager.isManager() || !currentUser.isManager()) {
            throw new EvaluationException("Questo utente non è un manager.");
        }
        if (!currentUser.equals(manager)) {
            throw new EvaluationException("The evaluation author must be the logged-in organizer");
        }

        Evaluation eval = new Evaluation(evaluation, date, user, manager);
        user.addEvaluations(eval);
        this.notifyEvaluationCreated(eval);
        return eval;
    }

    public Evaluation updateEvaluation(Evaluation eval, String evaluation, Date date) throws EvaluationException, UseCaseLogicException {
        User currentUser = CatERing.getInstance().getUserManager().getCurrentUser();

        if (eval == null || evaluation == null || evaluation.trim().isEmpty() || date == null) {
            throw new IllegalArgumentException("Valori nulli non ammessi per aggiornare una valutazione.");
        }

        if (currentUser == null || !currentUser.isManager()) {
            throw new UseCaseLogicException("Solo un manager può modificare una valutazione.");
        }

        if (!currentUser.equals(eval.getManager())) {
            throw new EvaluationException("Solo il manager autore della valutazione può modificarla.");
        }

        eval.setEvaluation(evaluation);
        eval.setDate(date);
        this.notifyEvaluationUpdated(eval);
        return eval;
    }

    public void deleteEvaluation(Evaluation eval) throws EvaluationException, UseCaseLogicException {
        User currentUser = CatERing.getInstance().getUserManager().getCurrentUser();

        if (eval == null) {
            throw new IllegalArgumentException("Valutazione nulla non può essere eliminata.");
        }

        if (currentUser == null || !currentUser.isManager()) {
            throw new UseCaseLogicException("Solo un manager può eliminare una valutazione.");
        }

        if (eval.getManager() != null && !currentUser.equals(eval.getManager())) {
            throw new EvaluationException("Solo il manager autore della valutazione può eliminarla.");
        }

        eval.user.removeEvaluations(eval);
        this.notifyEvaluationDeleted(eval);
    }

    public ArrayList<Evaluation> getEvaluations() {
        return Evaluation.loadAllEvaluation();
    }

    public Evaluation getEvaluation(int evaluation_id) throws EvaluationException {
        return Evaluation.load(evaluation_id);
    }

    public void addEventReceiver(EvaluationEventReceiver rec) {
        this.eventReceivers.add(rec);
    }

    public void removeEventReceiver(EvaluationEventReceiver rec) {
        this.eventReceivers.remove(rec);
    }

    private void notifyEvaluationCreated(Evaluation evaluation) {
        for (EvaluationEventReceiver er : this.eventReceivers) {
            er.updateEvaluationCreated(evaluation);
        }
    }

    private void notifyEvaluationUpdated(Evaluation evaluation) {
        for (EvaluationEventReceiver er : this.eventReceivers) {
            er.updateEvaluationUpdated(evaluation);
        }
    }

    private void notifyEvaluationDeleted(Evaluation evaluation) {
        for (EvaluationEventReceiver er : this.eventReceivers) {
            er.updateEvaluationDeleted(evaluation);
        }
    }
}
