package catering.persistence;

import catering.businesslogic.evaluation.Evaluation;
import catering.businesslogic.evaluation.EvaluationEventReceiver;
import catering.businesslogic.user.User;

public class EvaluationPersistence implements EvaluationEventReceiver {

    @Override
    public void updateEvaluationCreated(Evaluation evaluation) {
        Evaluation.create(evaluation);
    }

    @Override
    public void updateEvaluationUpdated(Evaluation evaluation) {
        Evaluation.update(evaluation);
    }

    @Override
    public void updateEvaluationDeleted(Evaluation evaluation) {
        Evaluation.delete(evaluation);
    }
}
