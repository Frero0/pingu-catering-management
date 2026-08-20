package catering.businesslogic.dayOff;
import catering.businesslogic.user.User;
import catering.persistence.PersistenceManager;

public class DayOffTableManager implements DayOffEventReceiver {
    @Override
    public void updateDayOffCreated(User user, DayOff dayOff) {


    }

    @Override
    public void updateDayOffDeleted(User user, DayOff dayOff) {
        DayOffTable.getInstance().getDayOffs().remove(dayOff);
    }

    @Override
    public void updateDayOffChanged(User user, DayOff dayOff) {
        if(dayOff.isAcceptance())
            DayOffTable.getInstance().getDayOffs().add(dayOff);

        if(!dayOff.isAcceptance())
            DayOffTable.getInstance().getDayOffs().remove(dayOff);
    }



}