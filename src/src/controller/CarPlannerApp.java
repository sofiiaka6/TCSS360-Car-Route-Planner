package controller;

import model.*;
import view.MapLoader;
import view.PlannerDashboard;
import view.MapGraph;
import view.RoutePlanner;

import javax.swing.*;

public class CarPlannerApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
        MapGraph graph = new MapGraph();

        try {
            MapLoader.loadFromFile(graph, "map.osm");
        } catch (Exception e) {
            System.out.println("Could not load map.osm, using simulated map. " + e.getMessage());
            graph.loadSimulatedMap();
        }

        RoutePlanner routePlanner = new model.RoutePlanner();
        PlannerDashboard myDashboard = new PlannerDashboard();
        CarPlannerController myCarPlannerController = new CarPlannerController(myDashboard, routePlanner);
        myDashboard.setVisible(true);
    });
    }
}