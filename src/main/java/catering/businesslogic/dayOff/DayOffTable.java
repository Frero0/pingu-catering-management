package catering.businesslogic.dayOff;

import catering.businesslogic.CatERing;
import catering.persistence.PersistenceManager;
import catering.persistence.ResultHandler;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class DayOffTable {
    private static DayOffTable instance;
    private static ArrayList<DayOff> dayOffs;

    private DayOffTable() {
        dayOffs = new ArrayList<>();
    }

    public static DayOffTable getInstance() {
        if (instance == null) {
            instance = new DayOffTable();
        }
        return instance;
    }



    public static void loadAllDayOffs() {
        String query = "SELECT id, staff_id, start_date, end_date, acceptance FROM DayOffs WHERE acceptance = 1;";

        if (dayOffs == null) {
            dayOffs = new ArrayList<>();
        } else {
            dayOffs.clear();
        }

        PersistenceManager.executeQuery(query, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                DayOff dayOff = new DayOff();
                dayOff.setId(rs.getInt("id"));
                dayOff.setStartDate(rs.getDate("start_date"));
                dayOff.setEndDate(rs.getDate("end_date"));
                dayOff.setAcceptance(rs.getBoolean("acceptance"));
                dayOff.setUser(CatERing.getInstance().getUserManager().getUser(rs.getInt("user_id")));

                dayOffs.add(dayOff);
            }
        });
    }

    public ArrayList<DayOff> getDayOffs() {
        return dayOffs;
    }
}