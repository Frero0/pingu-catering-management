package catering.businesslogic.evaluation;

import catering.businesslogic.CatERing;
import catering.businesslogic.user.User;
import catering.businesslogic.user.UserManager;
import catering.persistence.BatchUpdateHandler;
import catering.persistence.PersistenceManager;
import catering.persistence.ResultHandler;
import catering.util.DateUtils;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.sql.Date;
import java.util.Objects;

public class Evaluation {
    int id;
    String evaluation;
    Date date;
    User user;
    User manager;


    public Evaluation(){}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEvaluation() {
        return evaluation;
    }

    public void setEvaluation(String evaluation) {
        this.evaluation = evaluation;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public User getUser() { return user;}

    public void setUser(User user) {this.user = user;}

    public User getManager() {
        return manager;
    }

    public void setManager(User manager) {
        this.manager = manager;
    }

    public Evaluation( String evaluation, Date date, User user, User manager) {
        this.evaluation = evaluation;
        this.date = date;
        this.user = user;
        this.manager = manager;
    }

    public static void create(Evaluation evaluation){
        String query = "INSERT INTO Evaluations (evaluation,date,manager_id,user_id) VALUES (?,?,?,?);";
        PersistenceManager.executeUpdate(query, evaluation.evaluation, evaluation.date,
                evaluation.manager.getId(), evaluation.user.getId());
        evaluation.id = PersistenceManager.getLastId();
    }

    public static void update(Evaluation evaluation){
        String query = "UPDATE Evaluations SET evaluation = ?, date = ?, manager_id = ? WHERE id = ?";

        PersistenceManager.executeUpdate(query, evaluation.evaluation, evaluation.date, evaluation.manager.getId(), evaluation.id);

        //LOGGER.info("Updated user: " + s.username + " (ID: " + s.id + ")");
    }

    public static Evaluation load(int id) {
        Evaluation eval = new Evaluation();
        String userQuery = "SELECT * FROM Evaluations WHERE id = ?";

        PersistenceManager.executeQuery(userQuery, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                eval.id = rs.getInt("id");
                eval.evaluation = rs.getString("evaluation");
                eval.date = DateUtils.getDateFromResultSet(rs, "date");
                eval.user = CatERing.getInstance().getUserManager().getUser(rs.getInt("user_id"));
                eval.manager = CatERing.getInstance().getUserManager().getUser(rs.getInt("manager_id"));
            }
        }, id); // Pass username as parameter

        return eval;
    }

    public static ArrayList<Evaluation> loadAllEvaluation() {
        ArrayList<Evaluation> evaluations = new ArrayList<>();
        String Query = "SELECT * FROM Evaluations";

        PersistenceManager.executeQuery(Query, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                Evaluation eval = new Evaluation();
                eval.id = rs.getInt("id");
                eval.evaluation = rs.getString("evaluation");
                eval.date = DateUtils.getDateFromResultSet(rs, "date");
                eval.user = CatERing.getInstance().getUserManager().getUser(rs.getInt("user_id"));
                eval.manager = CatERing.getInstance().getUserManager().getUser(rs.getInt("manager_id"));
                evaluations.add(eval);
            }
        }); // Pass username as parameter

        return evaluations;
    }

    public static void delete(Evaluation evaluation) {
        String query = "DELETE FROM Evaluations WHERE id = ?";

        PersistenceManager.executeUpdate(query, evaluation.id);

    }

    @Override
    public String toString() {
        return "Evaluation{" +
                "id=" + id +
                ", evaluation='" + evaluation + '\'' +
                ", date=" + date +
                ", manager=" + manager.toString() +
                '}';
    }

}
