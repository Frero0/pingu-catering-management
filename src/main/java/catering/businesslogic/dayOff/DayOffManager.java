package catering.businesslogic.dayOff;

import catering.businesslogic.CatERing;
import catering.businesslogic.shift.Shift;
import catering.businesslogic.shift.ShiftManager;
import catering.businesslogic.user.User;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.time.temporal.ChronoUnit;

public class DayOffManager {

    private final List<DayOffEventReceiver> eventReceivers = new ArrayList<>();

    /** Registra un listener */
    public  void addEventReceiver(DayOffEventReceiver er) {
        eventReceivers.add(er);
    }

    /** Rimuove un listener */
    public void removeEventReceiver(DayOffEventReceiver er) {
        eventReceivers.remove(er);
    }

    /**
     * Inserisce un nuovo periodo di ferie per un user,
     * verificando che non ci siano turni già prenotati in quell’intervallo.
     */
    public DayOff createDayOff(User user, Date start, Date end) throws DayOffException {
        requireManager();
        if (user == null || start == null || end == null) {
            throw new IllegalArgumentException("User, start date and end date are required");
        }
        if (!Boolean.TRUE.equals(user.isPermanent())) {
            throw new DayOffException("Only permanent staff can request time off");
        }
        if (start.after(end)) {
            throw new DayOffException("Invalid date range: the start date is after the end date");
        }

        if(!CatERing.getInstance().getShiftManager().isAvailableInDateRange(user, start, end)) {
            throw new DayOffException(
                    "The employee is already booked for a shift in this date range");
        }
        if (requestedDays(start, end) > user.getDayOff()) {
            throw new DayOffException("The employee does not have enough leave days");
        }

        // 3) creo l’oggetto DayOff
        DayOff dayOff = new DayOff(start, end, user);

        // 4) persisto su DB
        //DayOff.addDayOff(user, dayOff);

        // 5) notifico gli event receiver
        notifyDayOffCreated(user, dayOff);

        return dayOff;
    }

    /**
     * Elimina un periodo di ferie purché la data odierna
     * sia anteriore all’inizio delle ferie stesse.
     */
    public void deleteDayOff(User user, DayOff dayOff) throws DayOffException {
        requireManager();
        if (user == null || dayOff == null) {
            throw new IllegalArgumentException("User and time-off request are required");
        }
        Date today = new Date(System.currentTimeMillis());

        if (!today.before(dayOff.getStartDate())) {
            throw new DayOffException("A time-off period that has already started cannot be deleted");
        }

        //DayOff.removeDayOff(user, dayOff);

        notifyDayOffDeleted(user, dayOff);
    }

    /**
     * Modifica inizio/fine ferie purché:
     *  - il periodo non sia già iniziato
     *  - non si creino conflitti con turni esistenti
     */
    public void changeDayOff(
            User user,
            DayOff dayOff,
            Date newStart,
            Date newEnd,
            boolean acceptance
    ) throws DayOffException {
        requireManager();
        if (user == null || dayOff == null) {
            throw new IllegalArgumentException("User and time-off request are required");
        }
        Date today = new Date(System.currentTimeMillis());

        // non si può modificare se il periodo è già iniziato
        if ((newStart != null && !today.before(dayOff.getStartDate())) ||
                (newEnd   != null && !today.before(dayOff.getEndDate()))) {
            throw new DayOffException("A time-off period that has already started cannot be changed");
        }
        Date startToCheck = (newStart != null ? newStart :  dayOff.getStartDate());
        Date endToCheck   = (newEnd   != null ? newEnd   :  dayOff.getEndDate());
        if (startToCheck.after(endToCheck)) {
            throw new DayOffException("Invalid date range: the start date is after the end date");
        }
        if (requestedDays(startToCheck, endToCheck) > user.getDayOff()) {
            throw new DayOffException("The employee does not have enough leave days");
        }

        if(!CatERing.getInstance().getShiftManager().isAvailableInDateRange(user, startToCheck, endToCheck)) {
            throw new DayOffException(
                    "The employee is already booked for a shift in this date range");
        }

        // applico le modifiche all’istanza
        if (newStart != null) dayOff.setStartDate(newStart);
        if (newEnd   != null) dayOff.setEndDate(newEnd);

        dayOff.setAcceptance(acceptance);

        // persisto la modifica
       // DayOff.changeDayOff(user, dayOff);

        notifyDayOffChanged(user, dayOff);
    }

    /**
     * (Opzionale) Restituisce tutte le ferie registrate o quelle pendenti.
     */
    public List<DayOff> getDayOffRequestList() {
        return DayOff.getDayOffRequestList();
    }

    public List<DayOff> getAllDayOffs() {
        return DayOff.loadAll();
    }



    private void notifyDayOffCreated(User user, DayOff dayOff) {
        for (DayOffEventReceiver er : eventReceivers) {
            er.updateDayOffCreated(user, dayOff);
        }
    }

    private void notifyDayOffDeleted(User user, DayOff dayOff) {
        for (DayOffEventReceiver er : eventReceivers) {
            er.updateDayOffDeleted(user, dayOff);
        }
    }

    private void notifyDayOffChanged(User user, DayOff dayOff) {
        for (DayOffEventReceiver er : eventReceivers) {
            er.updateDayOffChanged(user, dayOff);
        }
    }

    private long requestedDays(Date start, Date end) {
        return ChronoUnit.DAYS.between(start.toLocalDate(), end.toLocalDate()) + 1;
    }

    private void requireManager() throws DayOffException {
        User currentUser = CatERing.getInstance().getUserManager().getCurrentUser();
        if (currentUser == null || !currentUser.isManager()) {
            throw new DayOffException("Only an organizer can manage time off");
        }
    }
}
