package catering.businesslogic.career;

import catering.businesslogic.user.User;
import catering.persistence.BatchUpdateHandler;
import catering.persistence.PersistenceManager;
import catering.util.DateUtils;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;

public class Career {

    private int id;
    private Date dateOfHire;
    private Date dismissalDate;
    private User staff;

    public Career() {}

    public Career(Date dateOfHire, Date dismissalDate, User staff) {
        this.dateOfHire = dateOfHire;
        this.dismissalDate = dismissalDate;
        this.staff = staff;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getDateOfHire() {
        return dateOfHire;
    }

    public void setDateOfHire(Date dateOfHire) {
        this.dateOfHire = dateOfHire;
    }

    public Date getDismissalDate() {
        return dismissalDate;
    }

    public void setDismissalDate(Date dismissalDate) {
        this.dismissalDate = dismissalDate;
    }

    public User getStaff() {
        return staff;
    }

    public void setStaff(User staff) {
        this.staff = staff;
    }

    @Override
    public String toString() {
        return "Career{" +
                "id=" + id +
                ", dateOfHire=" + dateOfHire +
                ", dismissalDate=" + dismissalDate +
                ", staff=" + staff +
                '}';
    }

    public static void create(Career c, User user){
        String query = "INSERT INTO Career (hire,dismissal,user_id) VALUES (?,?,?);";
        PersistenceManager.executeUpdate(query, c.dateOfHire, c.dismissalDate, user.getId());
        c.id = PersistenceManager.getLastId();
    }

    public static void update(Career c){
        String query = "UPDATE Career SET hire = ?, dismissal = ?, user_id = ? WHERE id = ?";
        PersistenceManager.executeUpdate(query, c.dateOfHire, c.dismissalDate, c.staff.getId(), c.id);
    }

    public static void delete(Career c){
        String query = "DELETE FROM career WHERE id = ?;";
        PersistenceManager.executeUpdate(query, c.id);
    }
}
