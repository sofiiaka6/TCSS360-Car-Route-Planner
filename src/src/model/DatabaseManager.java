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
        String sql = "INSERT INTO routes (ID, Start, End, Distance, Duration, Hazards) "
                + "VALUES (?, ?, ?, ?, ?, ?)";


        try {
            //sends statement to database
            var statement = myConnection.prepareStatement(sql);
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

        //myChanges.firePropertyChange("loadRoute", , );
    }

    //+ getHazardsByRouteId(id: int): List
    public void getHazardsByRouteId(final int theID) {
        //SELECT myHazards FROM routes
        //WHERE myID = theID;

    }

    //+ compareRouteTimes(id1: int, id2: int): double
    public void compareRouteTimes(final int theID1, final int theID2) {
        //self join?
    }

    //+ closeConnection(): void
    public void closeConnection() throws SQLException {
        myConnection.close();
    }


    public static interface PropertyChangeEnabled {
    void addPropertyChangeListener(PropertyChangeListener listener);

    void removePropertyChangeListener(PropertyChangeListener listener);
    }
}