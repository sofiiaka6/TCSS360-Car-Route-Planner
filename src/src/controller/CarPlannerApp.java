package controller;

import model.MapLoader;
import model.RoutePlanner;
import model.SafetyChecker;
import view.PlannerDashboard;
import model.MapGraph;

import javax.swing.*;

public class CarPlannerApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MapGraph graph = new MapGraph();

            try {
                MapLoader.loadFromFile(graph, "map.osm");
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }

            RoutePlanner routePlanner = new RoutePlanner(graph);
            PlannerDashboard myDashboard = new PlannerDashboard();
            SafetyChecker mySafetyChecker = routePlanner.getSafetyChecker();
            new CarPlannerController(myDashboard, routePlanner, graph, mySafetyChecker);
            myDashboard.setVisible(true);
        });
    }
}