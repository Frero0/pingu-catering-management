package catering.businesslogic.dayOff;
import catering.businesslogic.user.User;

public interface DayOffEventReceiver {
    void updateDayOffCreated(User user, DayOff dayOff);
    void updateDayOffDeleted(User user, DayOff dayOff);
    void updateDayOffChanged(User user, DayOff dayOff);
}