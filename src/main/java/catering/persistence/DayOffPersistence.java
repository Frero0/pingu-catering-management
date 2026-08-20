package catering.persistence;

import catering.businesslogic.dayOff.DayOff;
import catering.businesslogic.dayOff.DayOffEventReceiver;
import catering.businesslogic.dayOff.DayOffTableManager;
import catering.businesslogic.user.User;

public class DayOffPersistence implements DayOffEventReceiver {
    @Override
    public void updateDayOffCreated(User user, DayOff dayOff) {
        DayOff.create(user, dayOff);
    }
    @Override
    public void updateDayOffDeleted(User user, DayOff dayOff) {
        DayOff.delete(user, dayOff);
    }
    @Override
    public void updateDayOffChanged(User user, DayOff dayOff) {
        DayOff.update(user, dayOff);
    }
}