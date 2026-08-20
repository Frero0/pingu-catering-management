package catering.businesslogic.evaluation;

import catering.businesslogic.user.User;

public interface EvaluationEventReceiver {
    public void updateEvaluationCreated(Evaluation evaluation);
    public void updateEvaluationUpdated(Evaluation evaluation);
    public void updateEvaluationDeleted(Evaluation evaluation);
}
