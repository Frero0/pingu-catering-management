package catering.businesslogic.user;

import catering.businesslogic.career.Career;
import catering.businesslogic.evaluation.Evaluation;
import catering.persistence.BatchUpdateHandler;
import catering.persistence.PersistenceManager;
import catering.persistence.ResultHandler;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class User {

    /**
     * Saves user roles to the database.
     * Usato sia da save() che da create(User).
     */
    private void saveUserRoles() {
        if (id == 0)
            return; // l’utente non è ancora stato creato

        // 3a) elimino eventuali ruoli precedenti (in genere non ce ne saranno)
        String deleteQuery = "DELETE FROM UserRoles WHERE user_id = ?";
        PersistenceManager.executeUpdate(deleteQuery, id);

        // 3b) inserisco i ruoli correnti
        for (Role role : roles) {
            int roleId = getRoleId(role);
            String insertQuery = "INSERT INTO UserRoles (user_id, role_id) VALUES(?, ?)";
            PersistenceManager.executeUpdate(insertQuery, id, roleId);
        }
    }


    public static enum Role {
        CUOCO, CHEF, ORGANIZZATORE, SERVIZIO, PROPRIETARIO
    };

    private int id;
    private String username;
    private String name;
    private String surname;
    private String email;
    private String phone;
    private String address;
    private String taxID;
    private Boolean permanent;
    private int dayOff;
    private Boolean available;
    private Set<Role> roles;

    ArrayList<Career> careers = new ArrayList<>();
    ArrayList<Evaluation> evaluations = new ArrayList<>();

    public User() {
        this(null);
    }

    public User(String username) {
        id = 0;
        this.username = username;
        this.roles = new HashSet<>();
    }

    public User(String name, String surname,String username, String email, String phone, String address, String taxID) {

        this.name = name;
        this.surname = surname;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.taxID = taxID;
        this.roles = new HashSet<>();
    }

    public boolean isCook() {
        return roles.contains(Role.CUOCO);
    }

    public boolean isChef() {
        return roles.contains(Role.CHEF);
    }

    public boolean isManager() {
        return roles.contains(Role.ORGANIZZATORE);
    }

    public boolean isOwner() {
        return roles.contains(Role.PROPRIETARIO);
    }

    public String getUserName() {
        return username;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(id).append(" ")
                .append(username).append(" ")
                .append(name).append(" ")
                .append(surname).append(" ")
                .append(email).append(" ")
                .append(phone).append(" ")
                .append(address).append(" ")
                .append(taxID);

        if (!roles.isEmpty()) {
            sb.append(" : ");
            for (User.Role r : roles) {
                sb.append(r.toString()).append(" ");
            }
        }

        return sb.toString();
    }

    /**
     * Sets the username for this user
     *
     * @param username The new username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getTaxID() {
        return taxID;
    }

    public void setTaxID(String taxID) {
        this.taxID = taxID;
    }

    public Boolean isPermanent() {
        return permanent;
    }

    public void setPermanent(Boolean permanent) {
        this.permanent = permanent;
    }

    public int getDayOff() {
        return dayOff;
    }

    public void setDayOff(int dayOff) {
        this.dayOff = dayOff;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    /**
     * Adds a role to this user
     *
     * @param role The role to add
     * @return true if the role was added, false if it was already present
     */
    public boolean addRole(Role role) {
        return this.roles.add(role);
    }

    /**
     * Removes a role from this user
     *
     * @param role The role to remove
     * @return true if the role was removed, false if it wasn't present
     */
    public boolean removeRole(Role role) {
        return this.roles.remove(role);
    }

    /**
     * Checks if the user has a specific role
     *
     * @param role The role to check
     * @return true if the user has the role, false otherwise
     */
    public boolean hasRole(Role role) {
        return this.roles.contains(role);
    }

    /**
     * Gets all roles assigned to this user
     *
     * @return A set containing all user roles
     */
    public Set<Role> getRoles() {
        return new HashSet<>(this.roles); // Return a copy to prevent external modification
    }

    public void addCareer(Career career) {
        this.careers.add(career);
    }

    public void removeCareer(Career career) {
        this.careers.remove(career);
    }

    public void addEvaluations(Evaluation evaluation) {
        this.evaluations.add(evaluation);
    }

    public void removeEvaluations(Evaluation evaluation) {
        this.evaluations.remove(evaluation);
    }

    // STATIC METHODS FOR PERSISTENCE

    public static void create(User s){

        String query = "INSERT INTO Users (name,surname,username,email,phone_number,address,taxID,permanent,available,day_off) VALUES (?,?,?,?,?,?,?,?,?,?);";

        PersistenceManager.executeUpdate(query, s.name, s.surname,s.username, s.email, s.phone, s.address, s.taxID,s.permanent, s.available, s.dayOff);
        s.setId(PersistenceManager.getLastId());
        s.saveUserRoles();
    }

    public static void update(User s){
        String query = "UPDATE Users SET name = ?, surname = ?, username = ?, phone_number = ?, address = ?,email = ?, taxID = ?, permanent= ?, available = ?, day_off = ? WHERE id = ?";

        PersistenceManager.executeUpdate(query, s.name, s.surname, s.username, s.phone, s.address,s.email, s.taxID, s.permanent , s.available, s.dayOff, s.id);
        s.saveUserRoles();
        //LOGGER.info("Updated user: " + s.username + " (ID: " + s.id + ")");\
    }

    public static User load(int uid) {
        User u = new User();
        String userQuery = "SELECT * FROM Users WHERE id = ?";

        PersistenceManager.executeQuery(userQuery, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                u.id = rs.getInt("id");
                u.name = rs.getString("name");
                u.surname = rs.getString("surname");
                u.username = rs.getString("username");
                u.phone = rs.getString("phone_number");
                u.address = rs.getString("address");
                u.email = rs.getString("email");
                u.taxID = rs.getString("taxID");
                u.permanent = rs.getBoolean("permanent");
                u.available = nullableBoolean(rs, "available");
                u.dayOff = rs.getInt("day_off");
            }
        }, uid); // Pass uid as parameter

        if (u.id > 0) {
            loadRolesForUser(u);
        }

        if(u.id <= 0){
            throw new UserException("User with id " + uid + " does not exist");
        }

        return u;
    }

    public static User load(String username) {
        User u = new User();
        String userQuery = "SELECT * FROM Users WHERE username = ?";

        PersistenceManager.executeQuery(userQuery, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                u.id = rs.getInt("id");
                u.name = rs.getString("name");
                u.surname = rs.getString("surname");
                u.username = rs.getString("username");
                u.phone = rs.getString("phone_number");
                u.address = rs.getString("address");
                u.email = rs.getString("email");
                u.taxID = rs.getString("taxID");
                u.permanent = rs.getBoolean("permanent");
                u.available = nullableBoolean(rs, "available");
                u.dayOff = rs.getInt("day_off");
            }
        }, username); // Pass username as parameter

        if (u.id > 0) {
            loadRolesForUser(u);
        }
        return u;
    }

    public static ArrayList<User> loadAllUsers() {
        String userQuery = "SELECT * FROM Users";
        ArrayList<User> users = new ArrayList<>();

        PersistenceManager.executeQuery(userQuery, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                User u = new User();
                u.id = rs.getInt("id");
                u.name = rs.getString("name");
                u.surname = rs.getString("surname");
                u.username = rs.getString("username");
                u.phone = rs.getString("phone_number");
                u.address = rs.getString("address");
                u.email = rs.getString("email");
                u.taxID = rs.getString("taxID");
                u.permanent = rs.getBoolean("permanent");
                u.available = nullableBoolean(rs, "available");
                u.dayOff = rs.getInt("day_off");


                // Load roles for this user
                loadRolesForUser(u);
                users.add(u);
            }
        });

        return users;
    }

    // Helper method to load roles for a user
    private static void loadRolesForUser(User u) {
        String roleQuery = "SELECT * FROM UserRoles WHERE user_id = ?";

        PersistenceManager.executeQuery(roleQuery, new ResultHandler() {
            @Override
            public void handle(ResultSet rs) throws SQLException {
                int role = rs.getInt("role_id");
                switch (role) {
                    case 0:
                        u.roles.add(User.Role.CUOCO);
                        break;
                    case 1:
                        u.roles.add(User.Role.CHEF);
                        break;
                    case 2:
                        u.roles.add(User.Role.ORGANIZZATORE);
                        break;
                    case 3:
                        u.roles.add(User.Role.SERVIZIO);
                        break;
                    case 4:
                        u.roles.add(User.Role.PROPRIETARIO);
                        break;
                }
            }
        }, u.id); // Pass u.id as parameter
    }

    /**
     * Saves a new user to the database
     *
     * @return true if successful, false otherwise
     * todo: delete this method
     */
    public boolean save() {
        if (id != 0)
            return false; // Already exists

        String query = "INSERT INTO Users (username) VALUES(?)";

        PersistenceManager.executeUpdate(query, username);
        id = PersistenceManager.getLastId();

        if (id > 0) {
            // Save roles
            saveUserRoles();
            return true;
        }
        return false;
    }

    /**
     * Updates an existing user in the database
     *
     * @return true if successful, false otherwise
     * todo: delete this method
     */
    public boolean update() {
        if (id == 0)
            return false; // Not in DB

        String query = "UPDATE Users SET username = ? WHERE id = ?";

        int rows = PersistenceManager.executeUpdate(query, username, id);

        // Update user roles
        saveUserRoles();

        return rows > 0;
    }

    /**
     * Deletes a user from the database
     * if the user id has a reference to other tuple in the database
     * and the option 'on delete cascade' is not set, this method
     * does not handle the operation correctly
     * @return true if successful, false otherwise
     */
    public boolean delete() {
        if (id == 0)
            return false; // Not in DB

        // First delete user roles
        String deleteRolesQuery = "DELETE FROM UserRoles WHERE user_id = ?";
        PersistenceManager.executeUpdate(deleteRolesQuery, id);

        // Then delete user
        String deleteUserQuery = "DELETE FROM Users WHERE id = ?";
        int rows = PersistenceManager.executeUpdate(deleteUserQuery, id);

        if (rows > 0) {
            id = 0;
            return true;
        }
        return false;
    }

    /**
     * Converts Role enum to string ID for database
     */
    private int getRoleId(Role role) {
        switch (role) {
            case CUOCO:
                return 0;
            case CHEF:
                return 1;
            case ORGANIZZATORE:
                return 2;
            case SERVIZIO:
                return 3;
            case PROPRIETARIO:
                return 4;
            default:
                throw new IllegalArgumentException("Unsupported role: " + role);
        }
    }

    private static Boolean nullableBoolean(ResultSet rs, String columnName) throws SQLException {
        boolean value = rs.getBoolean(columnName);
        return rs.wasNull() ? null : value;
    }

    /**
     * Determines if this user is equal to another object.
     * Two users are considered equal if they have the same ID or, if ID is 0,
     * the same username.
     *
     * @param obj The object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;

        User other = (User) obj;

        // If both users have valid IDs, compare by ID
        if (this.id > 0 && other.id > 0) {
            return this.id == other.id;
        }

        // Otherwise, if either ID is 0, compare by username
        return this.username != null && this.username.equals(other.username);
    }

    /**
     * Generates a hash code for this user.
     * The hash code is based on ID if it's valid (> 0), or username otherwise.
     *
     * @return A hash code value for this user
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;

        // Use ID if it's valid
        if (id > 0) {
            result = prime * result + id;
        } else {
            // Otherwise use username
            result = prime * result + (username != null ? username.hashCode() : 0);
        }

        return result;
    }
}
