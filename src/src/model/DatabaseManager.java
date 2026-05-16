package model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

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
            //exception if driver is not installed
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    //getter for running queries
    public Connection getConnection() {
        return myConnection;
    }

    //saveRoute(record: RouteRecord): void
    public void saveRoute() {
        //update routes table by adding new data
        //INSERT INTO routes VALUES (RouteRecord);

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