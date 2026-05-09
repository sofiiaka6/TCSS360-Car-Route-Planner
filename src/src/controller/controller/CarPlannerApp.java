package controller;

import model.*;
import view.PlannerDashboard;

public class CarPlannerApp {
    public static void main(String[] args) {
//        MapGraph graph = new MapGraph();
//
//        try {
//            MapLoader.loadFromFile(graph, "map.osm");
//        } catch (Exception e) {
//            System.out.println("Could not load map.osm, using simulated map. " + e.getMessage());
//            graph.loadSimulatedMap();
//        }


        PlannerDashboard myDashboard = new PlannerDashboard();
      //  CarPlannerController myCarPlannerController = new CarPlannerController(//List models and view);
        myDashboard.setVisible(true);
    }
}