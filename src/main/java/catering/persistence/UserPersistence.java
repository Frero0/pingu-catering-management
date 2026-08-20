package catering.persistence;

import catering.businesslogic.user.User;
import catering.businesslogic.user.UserEventReceiver;

public class UserPersistence implements UserEventReceiver {
    @Override
    public void updateUserCreated(User user) {
        User.create(user);
    }

    @Override
    public void updateUserUpdated(User user) {
        User.update(user);
    }

    @Override
    public void updateUserDeleted(User user) {
        user.delete();
    }


}
