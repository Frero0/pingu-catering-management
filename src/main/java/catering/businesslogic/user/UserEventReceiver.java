package catering.businesslogic.user;


public interface UserEventReceiver {
    public void updateUserCreated(User user);
    public void updateUserUpdated(User user);
    public void updateUserDeleted(User user);
}
