package catering.businesslogic.dayOff;

import catering.businesslogic.CatERing;
import catering.businesslogic.user.User;
import catering.persistence.PersistenceManager;
import catering.persistence.ResultHandler;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class DayOff {
    private int id;
    private Date startDate;
    private Date endDate;
    private boolean acceptance;
    private User user;

    public DayOff(Date startDate, Date endDate, User user) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.acceptance = false;
        this.user = user;
    }

    public DayOff() {

    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public Date getStartDate() { return startDate; }

    public void setStartDate(Date startDate) { this.startDate = startDate; }

    public Date getEndDate() { return endDate; }

    public void setEndDate(Date endDate) { this.endDate = endDate; }

    public boolean isAcceptance() { return acceptance; }

    public void setAcceptance(boolean acceptance) { this.acceptance = acceptance; }

    public User getUser() { return user; }

    public void setUser(User user) { this.user = user; }

    @Override
    public String toString() {
        return "DayOff{" +
                "startDate=" + startDate +
                ", endDate=" + endDate +
                ", acceptance=" + acceptance +
                ", user='" + user + '\'' +
                '}';
    }

    /**
     * Inserisce una nuova riga in DayOffs e popola l’id generato in dayOff.
     */
    public static void create(User user, DayOff dayOff) {
        String query =  "INSERT INTO DayOffs (user_id, start_date, end_date, acceptance) VALUES (?, ?, ?, ?);";
        // passa direttamente i parametri al PersistenceManager
        PersistenceManager.executeUpdate(
                query,
                user.getId(),
                dayOff.startDate,
                dayOff.endDate,
                dayOff.isAcceptance()
        );
        // recupera l’id generato
        dayOff.setId(PersistenceManager.getLastId());
    }

    /**
     * Cancella la riga corrispondente a questo DayOff per quello staff.
     */
    public static void delete(User user, DayOff dayOff) {
        String query = "DELETE FROM DayOffs WHERE id = ? AND user_id = ?;";
        PersistenceManager.executeUpdate(
                query,
                dayOff.getId(),
                user.getId()
        );
    }

    /**
     * Aggiorna start_date e end_date del record esistente.
     */
    public static void update(User user, DayOff dayOff) {
        String query = "UPDATE DayOffs SET start_date = ?, end_date = ?, acceptance = ? WHERE id = ? AND user_id = ?;";
        PersistenceManager.executeUpdate(
                query,
                new java.sql.Date(dayOff.getStartDate().getTime()),
                new java.sql.Date(dayOff.getEndDate().getTime()),
                dayOff.isAcceptance(),
                dayOff.getId(),
                user.getId()
        );
    }

    public static ArrayList<DayOff> getDayOffRequestList() {
        return loadDayOffs("SELECT * FROM DayOffs WHERE acceptance = 0 ORDER BY start_date");
    }

    public static ArrayList<DayOff> loadAll() {
        return loadDayOffs("SELECT * FROM DayOffs ORDER BY start_date");
    }

    private static ArrayList<DayOff> loadDayOffs(String query) {
        ArrayList<DayOff> dayofflist = new ArrayList<>();

        PersistenceManager.executeQuery(query, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                DayOff dayOff = new DayOff();
                dayOff.setId(rs.getInt("id"));
                dayOff.setStartDate(rs.getDate("start_date"));
                dayOff.setEndDate(rs.getDate("end_date"));
                dayOff.setAcceptance(rs.getBoolean("acceptance"));
                dayOff.setUser(CatERing.getInstance().getUserManager().getUser(rs.getInt("user_id")));
                dayofflist.add(dayOff);
            }
        });

        return dayofflist;
    }


}
