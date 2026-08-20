package catering.persistence;

import catering.businesslogic.career.Career;
import catering.businesslogic.career.CareerEventReceiver;
import catering.businesslogic.user.User;


public class CareerPersistence implements CareerEventReceiver {
    @Override
    public void updateCareerCreated(Career c, User user) {
        Career.create(c,user);
    }

    @Override
    public void updateCareerDeleted(Career c) {
        Career.delete(c);
    }

    @Override
    public void updateCareerUpdated(Career c) {
        Career.update(c);
    }


}
