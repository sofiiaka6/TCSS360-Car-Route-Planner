package controller;

import model.*;
import view.PlannerDashboard;

import javax.swing.*;
import java.sql.SQLException;

public class CarPlannerApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MapGraph graph = new MapGraph();

            try {
                MapLoader.loadFromFile(graph, "map1.osm");
            } catch (Exception e) {
                System.out.println("Could not load map.osm, using simulated map. " + e.getMessage());
                // graph.loadSimulatedMap();
            }

            RoutePlanner routePlanner = new RoutePlanner(graph);
            PlannerDashboard myDashboard = new PlannerDashboard();
            DatabaseManager databaseManager = null;
            try {
                databaseManager = new DatabaseManager();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            CarPlannerController carPlannerController = new CarPlannerController(myDashboard, routePlanner, graph, databaseManager);
            myDashboard.setVisible(true);
        });
    }
}