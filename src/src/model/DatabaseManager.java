package model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    //Connection is a JDBC object that keeps the connection to SQLite
    private Connection myConnection;

    private String myDatabaseURL;

    private PropertyChangeSupport myChanges = new PropertyChangeSupport(this);

    //constructor
    public DatabaseManager() throws SQLException {
        try {
            //loads JDBC driver into memory
            Class.forName("org.sqlite.JDBC");
            myDatabaseURL = "jdbc:sqlite:myRoutes.db";
            //opens database if it exists or makes a new one named myRoutes
            myConnection = DriverManager.getConnection(myDatabaseURL);

            //create table if it doesn't exist
            try (var stmt = myConnection.createStatement()) {
                stmt.execute(createTable());
            }
        } catch (ClassNotFoundException e) {
            //exception if driver is not installed
            e.printStackTrace();
        }
    }

    //getter for running queries
    public Connection getConnection() {
        return myConnection;
    }

    private static String createTable() {
        //SQL statement for creating a new table
        var sql = "CREATE TABLE IF NOT EXISTS routes ("
                + "	ID INTEGER PRIMARY KEY,"
                + "	Start VARCHAR(20),"
                + "	End VARCHAR(20), "
                + " Distance DECIMAL, "
                + " Duration TIME, "
                + " Hazards TEXT "
                + ");";
        return sql;
    }

    //saveRoute(record: RouteRecord): void
    public void saveRoute(final RouteRecord theRoute) {

        //? are placeholders
        //SQL statement
        var sql = "INSERT INTO routes (ID, Start, End, Distance, Duration, Hazards) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        //sends statement to database
        try (var statement = myConnection.prepareStatement(sql);){

            //fills in the placeholders
            statement.setInt(1, theRoute.getMyID());
            statement.setString(2, theRoute.getMyStartLabel());
            statement.setString(3, theRoute.getMyEndLabel());
            statement.setDouble(4, theRoute.getMyDistance());
            statement.setDouble(5, theRoute.getMyDuration());
            statement.setString(6, theRoute.getMyHazards().toString());
            //executes statement
            statement.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        //myChanges.firePropertyChange("saveRoute", , );

    }

    //+ loadAllRoutes(): List
    public void loadAllRoutes() {
        //SELECT * FROM routes;
        var sql = "SELECT * FROM routes;";

        try (var statement = myConnection.createStatement();
             //result set
             var rs = statement.executeQuery(sql)) {

            //goes through each line in the table
            while (rs.next()) {
                //formatting
                System.out.printf("%-5s%-20s%-20s%-12s%-12s%-30s%n",
                        //get value from ID column, etc.
                        rs.getInt("ID"),
                        rs.getString("Start"),
                        rs.getString("End"),
                        rs.getDouble("Distance"),
                        rs.getString("Duration"),
                        rs.getString("Hazards")
                );
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        //myChanges.firePropertyChange("loadRoute", , );
    }

    //+ getHazardsByRouteId(id: int): List
    public void getHazardsByRouteId(final int theID) {
        //SELECT myHazards FROM routes
        //WHERE myID = theID;

        var sql = "SELECT Hazards FROM routes WHERE ID = ?;";

        try (var pstmt = myConnection.prepareStatement(sql)) {

            pstmt.setInt(1, theID);

            //return set >> output from query
            var rs = pstmt.executeQuery();

            //goes through each line in output
            while (rs.next()) {
                //format [hazard, hazard, hazard]
                var output = rs.getString("Hazards");
                //replace brackets with empty
                var formatted = output.replace("[", "").replace("]", "");
                //split on commas
                var hazards = formatted.split(",");
                for (var hazard : hazards) {
                    //trim and print hazards
                    System.out.println(hazard.trim());
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    //+ compareRouteTimes(id1: int, id2: int): double
    public void compareRouteTimes(final int theID1, final int theID2) {

        var sql = "SELECT ID, Duration FROM routes WHERE ID = ? OR ID = ?;";

        try (var pstmt = myConnection.prepareStatement(sql)) {

            pstmt.setInt(1, theID1);
            pstmt.setInt(2, theID2);

            var rs = pstmt.executeQuery();

            int id1 = 0;
            int id2 = 0;
            double time1 = 0;
            double time2 = 0;

            if (rs.next()) {
                id1 = rs.getInt("ID");
                time1 = rs.getDouble("Duration");
            }

            if (rs.next()) {
                id2 = rs.getInt("ID");
                time2 = rs.getDouble("Duration");
            }

            //print times
            System.out.println("ID "+ id1 + " time: " + time1);
            System.out.println("ID "+ id2 + " time: " + time2);

            //compare
            if (time1 > time2) {
                System.out.println("ID " + id1 + " is faster.");
            } else if (time2 > time1) {
                System.out.println("ID " + id2 + " is faster.");
            } else {
                System.out.println("Both routes have the same duration.");
            }


        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static interface PropertyChangeEnabled {

    void addPropertyChangeListener(PropertyChangeListener listener);

    void removePropertyChangeListener(PropertyChangeListener listener);
    }
}