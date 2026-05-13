package controller;

import model.MapGraph;
import view.PlannerDashboard;

public class CarPlannerApp {
    public static void main(String[] args) {
        MapGraph graph = new MapGraph();
        PlannerDashboard myDashboard = new PlannerDashboard(graph);
//
//        try {
//            MapLoader.loadFromFile(graph, "map.osm");
//        } catch (Exception e) {
//            System.out.println("Could not load map.osm, using simulated map. " + e.getMessage());
//            graph.loadSimulatedMap();
//        }

      //  CarPlannerController myCarPlannerController = new CarPlannerController(//List models and view);
        myDashboard.setVisible(true);
    }
}