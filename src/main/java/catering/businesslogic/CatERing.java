package catering.businesslogic;

import catering.businesslogic.career.CareerManager;
import catering.businesslogic.evaluation.EvaluationManager;
import catering.businesslogic.event.EventManager;
import catering.businesslogic.kitchen.KitchenTaskManager;
import catering.businesslogic.menu.MenuManager;
import catering.businesslogic.recipe.RecipeManager;
import catering.businesslogic.shift.ShiftManager;
import catering.businesslogic.dayOff.DayOffManager;
import catering.persistence.DayOffPersistence;

import catering.businesslogic.user.UserManager;
import catering.persistence.*;

public class CatERing {
    private static CatERing singleInstance;

    public static CatERing getInstance() {
        if (singleInstance == null) {
            singleInstance = new CatERing();
        }
        return singleInstance;
    }

    private MenuManager menuMgr;
    private RecipeManager recipeMgr;
    private UserManager userMgr;
    private EventManager eventMgr;
    private KitchenTaskManager kitchenTaskMgr;
    private ShiftManager shiftMgr;

    private CareerManager careerMgr;
    private EvaluationManager evaluationMgr;

    private DayOffManager dayOffMgr;

    private MenuPersistence menuPersistence;
    private KitchenTaskPersistence kitchenTaskPersistence;
    private UserPersistence userPercistence;
    private CareerPersistence careerPersistence;
    private EvaluationPersistence evaluationPersistence;
    private DayOffPersistence dayOffPersistence;
    private EventPersistence eventPersistence;

    private CatERing() {
        menuMgr = new MenuManager();
        recipeMgr = new RecipeManager();
        userMgr = new UserManager();
        eventMgr = new EventManager();
        kitchenTaskMgr = new KitchenTaskManager();
        shiftMgr = new ShiftManager();
        careerMgr = new CareerManager();
        evaluationMgr = new EvaluationManager();
        dayOffMgr = new DayOffManager();

        dayOffPersistence = new DayOffPersistence();
        menuPersistence = new MenuPersistence();
        kitchenTaskPersistence = new KitchenTaskPersistence();
        userPercistence = new UserPersistence();
        careerPersistence = new CareerPersistence();
        evaluationPersistence = new EvaluationPersistence();
        eventPersistence = new EventPersistence();

        menuMgr.addEventReceiver(menuPersistence);
        kitchenTaskMgr.addEventReceiver(kitchenTaskPersistence);
        userMgr.addEventReceiver(userPercistence);
        careerMgr.addEventReceiver(careerPersistence);
        evaluationMgr.addEventReceiver(evaluationPersistence);
        dayOffMgr.addEventReceiver(dayOffPersistence);
        eventMgr.addEventReceiver(eventPersistence);
    }

    public static void main(String[] args) {
        // Get the singleton instance which initializes all managers
        CatERing app = CatERing.getInstance();

        System.out.println("CatERing application initialized successfully.");

        // Log which managers are available
        System.out.println("Available managers:");
        System.out.println("- Menu Manager: " + (app.getMenuManager() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Recipe Manager: " + (app.getRecipeManager() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- User Manager: " + (app.getUserManager() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Event Manager: " + (app.getEventManager() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Kitchen Task Manager: " + (app.getKitchenTaskManager() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Shift Manager: " + (app.getShiftManager() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- DayOff Manager: " + (app.getDayOffManager() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Career Manager: " + (app.getCareerMgr() != null ? "OK" : "NOT AVAILABLE"));
        System.out.println("- Evaluation Manager " + (app.getEvaluationMgr() != null ? "OK" : "NOT AVAILABLE"));
    }

    public KitchenTaskManager getKitchenTaskManager() {
        return kitchenTaskMgr; // Return the field that was properly initialized
    }

    public ShiftManager getShiftManager() {
        return shiftMgr;
    }

    public void setShiftManager(ShiftManager shiftMgr) {
        this.shiftMgr = shiftMgr;
    }

    public MenuManager getMenuManager() {
        return menuMgr;
    }

    public void setMenuManager(MenuManager menuMgr) {
        this.menuMgr = menuMgr;
    }

    public RecipeManager getRecipeManager() {
        return recipeMgr;
    }

    public void setRecipeManager(RecipeManager recipeMgr) {
        this.recipeMgr = recipeMgr;
    }

    public UserManager getUserManager() {
        return userMgr;
    }

    public void setUserManager(UserManager userMgr) {
        this.userMgr = userMgr;
    }

    public EventManager getEventManager() {
        return eventMgr;
    }

    public void setEventManager(EventManager eventMgr) {
        this.eventMgr = eventMgr;
    }

    public void setKitchenTaskManager(KitchenTaskManager kitchenTaskMgr) {
        this.kitchenTaskMgr = kitchenTaskMgr;
    }

    public CareerManager getCareerMgr() {
        return careerMgr;
    }

    public void setCareerMgr(CareerManager careerMgr) {
        this.careerMgr = careerMgr;
    }

    public EvaluationManager getEvaluationMgr() {
        return evaluationMgr;
    }

    public void setEvaluationMgr(EvaluationManager evaluationMgr) {
        this.evaluationMgr = evaluationMgr;
    }

    public DayOffManager getDayOffManager() { return dayOffMgr; }

    public void setDayOffManager(DayOffManager m) { this.dayOffMgr = m; }
}
