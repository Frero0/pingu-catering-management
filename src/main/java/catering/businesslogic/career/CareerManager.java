package catering.businesslogic.career;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.dayOff.DayOffException;
import catering.businesslogic.evaluation.EvaluationException;
import catering.businesslogic.shift.ShiftManager;
import catering.businesslogic.user.User;
import catering.businesslogic.user.UserException;

import java.util.ArrayList;
import java.util.Date;

public class CareerManager {
    private ArrayList<CareerEventReceiver> eventReceivers;


    public CareerManager() {
        eventReceivers = new ArrayList<>();
    }

    public Career createCareer(Date dateOfHire, Date dismissalDate, User staff) throws UseCaseLogicException {
        User currentUser = CatERing.getInstance().getUserManager().getCurrentUser();
        if (currentUser == null || !currentUser.isManager()) {
            throw new UseCaseLogicException("Solo i manager possono creare carriere.");
        }

        if (dateOfHire == null || staff == null) {
            throw new IllegalArgumentException("La data di assunzione non può essere null.");
        }

        if (dismissalDate != null && dismissalDate.before(dateOfHire)) {
            throw new IllegalArgumentException("La data di fine contratto non può precedere quella di assunzione.");
        }

        Career c = new Career(dateOfHire, dismissalDate, staff);
        this.notifyCareerCreated(c,staff);
        return c;
    }

    public Career updateCareer(Career career, Date hire, Date dismissal) throws CareerException, UseCaseLogicException {
        User currentUser = CatERing.getInstance().getUserManager().getCurrentUser();

        if(currentUser == null || !currentUser.isManager()){
            throw new UseCaseLogicException("This user is not a manager");
        }
        if (career == null || hire == null || (dismissal != null && dismissal.before(hire))) {
            throw new IllegalArgumentException("Career and a valid date range are required");
        }
        career.setDateOfHire(hire);
        career.setDismissalDate(dismissal);
        this.notifyCareerUpdated(career);
        return career;
    }

    public void deleteCareer(Career career) throws UseCaseLogicException {
        User currentUser = CatERing.getInstance().getUserManager().getCurrentUser();
        if(currentUser == null || !currentUser.isManager()){
            throw new UseCaseLogicException("This user is not a manager");
        }

        if (career == null) throw new IllegalArgumentException("Career is required");
        this.notifyCareerDeleted(career);
    }

    public void addEventReceiver(CareerEventReceiver rec) {
        this.eventReceivers.add(rec);
    }

    public void removeEventReceiver(CareerEventReceiver rec) {
        this.eventReceivers.remove(rec);
    }

    private void notifyCareerCreated(Career c, User s) {
        for(CareerEventReceiver er : this.eventReceivers){
            er.updateCareerCreated(c,s);
        }
    }

    private void notifyCareerUpdated(Career c) {
        for(CareerEventReceiver er : this.eventReceivers){
            er.updateCareerUpdated(c);
        }
    }

    private void notifyCareerDeleted(Career c) {
        for(CareerEventReceiver er : this.eventReceivers){
            er.updateCareerDeleted(c);
        }
    }



}
