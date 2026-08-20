package catering.businesslogic.user;

import java.util.ArrayList;
import java.util.Date;
import java.util.Optional;
import java.util.logging.Logger;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.career.Career;
import catering.businesslogic.shift.ShiftManager;
import catering.util.LogManager;

public class UserManager {
    private static final Logger LOGGER = LogManager.getLogger(UserManager.class);

    private User currentUser;
    private final ArrayList<UserEventReceiver> eventReceivers;

    public UserManager() {
        eventReceivers = new ArrayList<>();
    }

    public void fakeLogin(String username) throws UseCaseLogicException {
        if (username == null || username.trim().isEmpty()) {
            throw new UseCaseLogicException("Username is required");
        }
        LOGGER.info("Attempting login for user: " + username);
        this.currentUser = User.load(username);
        if (this.currentUser == null || this.currentUser.getId() <= 0) {
            LOGGER.warning("Login failed: user not found - " + username);
            throw new UseCaseLogicException("User not found");
        }
        LOGGER.info("User successfully logged in: " + username);
    }

    public User getCurrentUser() {
        return this.currentUser;
    }

    public void logout() {
        this.currentUser = null;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User createUser(String name, String surname, String username, String email, String phone, String address, String taxID, Boolean permanent, Optional<Integer> dayOff, Optional<Boolean> available) throws UseCaseLogicException {
        requireManager();
        validateUserFields(name, username, permanent, dayOff);

        User user = new User(name,surname,username,email,phone,address,taxID);

        if(permanent) {
            user.setPermanent(true);
            user.setDayOff(dayOff.orElse(0));
            user.setAvailable(null);
        }else{
            user.setPermanent(false);
            user.setDayOff(0);
            user.setAvailable(available.orElse(false));
        }

        this.notifyUserCreated(user);
        return user;
    }

    /** @deprecated use {@link #createUser(String, String, String, String, String, String, String, Boolean, Optional, Optional)} */
    @Deprecated
    public User crateUser(String name, String surname, String username, String email, String phone, String address, String taxID, Boolean permanent, Optional<Integer> dayOff, Optional<Boolean> available) throws UseCaseLogicException {
        return createUser(name, surname, username, email, phone, address, taxID, permanent, dayOff, available);
    }

    public User updateUser(User user,String name, String surname, String username, String email, String phone, String address, String taxID, Boolean permanent, Optional<Integer> dayOff, Optional<Boolean> available ) throws  UseCaseLogicException {

        requireManager();
        if (user == null) throw new IllegalArgumentException("User is required");
        validateUserFields(name, username, permanent, dayOff);

        user.setName(name);
        user.setSurname(surname);
        user.setUsername(username);
        user.setEmail(email);
        user.setPhone(phone);
        user.setAddress(address);
        user.setTaxID(taxID);

        if(permanent) {
            user.setPermanent(true);
            user.setDayOff(dayOff.orElse(0));
            user.setAvailable(null);
        }else{
            user.setPermanent(false);
            user.setDayOff(0);
            user.setAvailable(available.orElse(false));
        }

        updateUser(user);
        return user;

    }

    public User changeUserStatusToPermanent(User user, int day_off, Date date_of_hire) throws UseCaseLogicException {

        requireManager();
        if (user == null || date_of_hire == null || day_off < 0) {
            throw new IllegalArgumentException("User, hire date and a non-negative leave allowance are required");
        }

        user.setPermanent(true);
        user.setDayOff(day_off);
        user.setAvailable(null);
        updateUser(user);
        Career c = CatERing.getInstance().getCareerMgr().createCareer(date_of_hire,null,user);
        user.addCareer(c);
        return user;
    }

    public User changeUserStatusToOccasional(User user, boolean available, Date date_of_hire, Date dismissal_date) throws  UseCaseLogicException {

        requireManager();
        if (user == null || date_of_hire == null) {
            throw new IllegalArgumentException("User and hire date are required");
        }

        user.setPermanent(false);
        user.setDayOff(0);
        user.setAvailable(available);
        updateUser(user);
        Career c = CatERing.getInstance().getCareerMgr().createCareer(date_of_hire,dismissal_date,user);
        user.addCareer(c);
        return user;
    }

    public User updateUser(User user) throws UserException, UseCaseLogicException {

        requireManager();
        if (user == null) throw new IllegalArgumentException("User is required");

        this.notifyUserUpdated(user);
        return user;
    }

    public void deleteUser(User user) throws UserException, UseCaseLogicException {

        requireManager();
        if (user == null) throw new IllegalArgumentException("User is required");

        if(!currentUser.getRoles().contains(User.Role.ORGANIZZATORE) || user.getRoles().contains(User.Role.PROPRIETARIO)) {
            throw new UserException("User is not a Organizzatore or user is Proprietario");
        }

        if(CatERing.getInstance().getShiftManager().isAvailableInDateRange(user,new java.sql.Date(new java.util.Date().getTime()),new java.sql.Date(Long.MAX_VALUE))) {
            this.notifyUserDeleted(user);
        }else {
            throw new UserException("User is not available for deletion");
        }
    }

    public ArrayList<User> getUsers() {
        return User.loadAllUsers();
    }

    public ArrayList<User> getManagers() {
        ArrayList<User> managers = new ArrayList<>();
        for (User user : getUsers()) {
            if (user.isManager()) managers.add(user);
        }
        return managers;
    }

    public User getUser(int id) {
        return User.load(id);
    }

    public User getUser(String username) {
        return User.load(username);
    }

    public void addEventReceiver(UserEventReceiver rec) {
        this.eventReceivers.add(rec);
    }

    public void removeEventReceiver(UserEventReceiver rec) {
        this.eventReceivers.remove(rec);
    }

    private void notifyUserCreated(User user) {
        for(UserEventReceiver er : this.eventReceivers){
            er.updateUserCreated(user);
        }
    }

    private void notifyUserUpdated(User user) {
        for(UserEventReceiver er : this.eventReceivers){
            er.updateUserUpdated(user);
        }
    }

    private  void notifyUserDeleted(User user) {
        for(UserEventReceiver er : this.eventReceivers){
            er.updateUserDeleted(user);
        }
    }

    private void requireManager() throws UseCaseLogicException {
        if (currentUser == null || !currentUser.isManager()) {
            throw new UseCaseLogicException("Only an organizer can manage staff");
        }
    }

    private void validateUserFields(String name, String username, Boolean permanent, Optional<Integer> dayOff) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name is required");
        if (username == null || username.trim().isEmpty()) throw new IllegalArgumentException("Username is required");
        if (permanent == null) throw new IllegalArgumentException("Employment type is required");
        if (permanent && dayOff.orElse(0) < 0) throw new IllegalArgumentException("Leave days cannot be negative");
    }
}
