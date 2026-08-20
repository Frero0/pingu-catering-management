package catering.businesslogic.career;

import catering.businesslogic.evaluation.Evaluation;
import catering.businesslogic.user.User;

public interface CareerEventReceiver {
    public void updateCareerCreated(Career c, User user);
    public void updateCareerDeleted(Career c);
    public void updateCareerUpdated(Career c);

}
