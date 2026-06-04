package model;

import controller.CarPlannerController;

import java.beans.PropertyChangeListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager extends AbstractModel {

    //Connection is a JDBC object that keeps the connection to SQLite
    private Connection myConnection;

    private String myDatabaseURL;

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

    //for testing, can't add records to app database
    public DatabaseManager(final String theURL) throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found", e);
        }
        myDatabaseURL = theURL;
        myConnection = DriverManager.getConnection(myDatabaseURL);
        try (var stmt = myConnection.createStatement()) {
            stmt.execute(createTable());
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
        try (var statement = myConnection.prepareStatement(sql);) {

            //fills in the placeholders
            statement.setInt(1, theRoute.getMyID());
            statement.setString(2, theRoute.getMyStartLabel());
            statement.setString(3, theRoute.getMyEndLabel());
            statement.setDouble(4, theRoute.getMyDistance());
            statement.setDouble(5, theRoute.getMyDuration());
            statement.setString(6, theRoute.getMyHazards().toString());
            //executes statement
            statement.executeUpdate();

            myChanges.firePropertyChange("saveRoute", null, theRoute);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    //+ loadAllRoutes(): List
//    public void loadAllRoutes() {
//        //SELECT * FROM routes;
//        var sql = "SELECT * FROM routes;";
//
//        try (var statement = myConnection.createStatement();
//             //result set
//             var rs = statement.executeQuery(sql)) {
//
//            //goes through each line in the table
//            while (rs.next()) {
//                //formatting
//                System.out.printf("%-5s%-20s%-20s%-12s%-12s%-30s%n",
//                        //get value from ID column, etc.
//                        rs.getInt("ID"),
//                        rs.getString("Start"),
//                        rs.getString("End"),
//                        rs.getDouble("Distance"),
//                        rs.getString("Duration"),
//                        rs.getString("Hazards")
//                );
//            }
//
//        } catch (SQLException e) {
//            System.out.println(e.getMessage());
//        }
//
//        //myChanges.firePropertyChange("loadRoute", , );
//    }

    public List<RouteRecord> loadAllRoutes() {
        //SELECT * FROM routes;
        var sql = "SELECT * FROM routes;";
        List<RouteRecord> routes = new ArrayList<>();

        try (var statement = myConnection.createStatement();
             //result set
             var rs = statement.executeQuery(sql)) {

            //goes through each line in the table
            while (rs.next()) {

                String unformatted = rs.getString("Hazards");
                List<String> hazards = new ArrayList<>();

                if (unformatted != null && !unformatted.isEmpty()) {
                    String formatted = unformatted.replace("[", "").replace("]", "").trim();
                    if (!formatted.isEmpty()) {
                        for (String h : formatted.split(",")) {
                            hazards.add(h.trim());
                        }
                    }
                }

                routes.add(new RouteRecord(
                        rs.getInt("ID"),
                        rs.getString("Start"),
                        rs.getString("End"),
                        rs.getDouble("Distance"),
                        rs.getDouble("Duration"),
                        hazards
                ));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return routes;
    }

    //sets correct ID to route
    //starts at one and increments

    public int getNextId() {

        //selects max id from database and sets the next route to id + 1
        var sql = "SELECT MAX(ID) FROM routes;";

        try (var statement = myConnection.createStatement();

             var rs = statement.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1) + 1;
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return 1;
    }
}