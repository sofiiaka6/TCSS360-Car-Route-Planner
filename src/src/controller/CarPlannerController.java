package controller;
import model.*;
import view.*;
import org.jxmapviewer.viewer.GeoPosition;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

public class CarPlannerController implements PropertyChangeListener {
    //add all classes that need listeners
    private PlannerDashboard myPlannerDashboard;
    private final RoutePlanner myRoutePlanner;
    private final MapGraph myGraph;
    private final EnvironmentSimulator myEnvironmentSimulator;

    //store reference to ALL models
    public CarPlannerController(final PlannerDashboard thePlannerDashboard, final RoutePlanner theRoutePlanner, final MapGraph theGraph) {

        myPlannerDashboard = thePlannerDashboard;
        //do the same for all the other classes
        myRoutePlanner = theRoutePlanner;
        myGraph = theGraph;
        myEnvironmentSimulator = new EnvironmentSimulator(theGraph);

        myPlannerDashboard.getMapPanel().setMyMapClickListener(position -> {
            myPlannerDashboard.mapClicked(position);
            myPlannerDashboard.enabledGetDirections(myRoutePlanner.routeSelected());
        });
        SimulationPanel simPanel = myPlannerDashboard.getSimulationPanel();
        simPanel.addApplyListener(e -> applyConditions());
        simPanel.addResetListener(e -> resetConditions());
        //controller listents to models:
        myRoutePlanner.addPropertyChangeListener(this);

        //adding listeners
        addListeners();

    }

    private void addListeners() {
        addMenuBarListeners();
        addControlPanelListeners();
        addMapListener();
        myPlannerDashboard.updateSafetyLog("Click on the map to set your starting point.");
    }

    private void exit() {
        int result = JOptionPane.showConfirmDialog(myPlannerDashboard,
                "Are you sure you want to exit?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private void saveRoute() {
        if (!myRoutePlanner.routeSelected()) {
            JOptionPane.showMessageDialog(myPlannerDashboard,
                    "No route to save. Please select a start and end point.",
                    "Save Route", JOptionPane.WARNING_MESSAGE);
            return;
        } else {
            JOptionPane.showMessageDialog(myPlannerDashboard,
                    "Saving Route...", "Save Route",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void loadRoute() {

        JOptionPane.showMessageDialog(myPlannerDashboard,
                "Loading Route...", "Load Route",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void about()  {
        String about = "Route-planning and safety-checking application for autonomous cars. \n" +
                "The system will generate routes between user-specified points and simulate environmental conditions that may aﬀect route safety.";
        JOptionPane.showMessageDialog(myPlannerDashboard,
                about,
                "About Self-Driving Car Route Planner and Safety Checker",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void instructions(){
        JOptionPane.showMessageDialog(myPlannerDashboard, "How to use Self-Driving Car Route Planner and Safety Checker:\n\n"+
                        "1. Click on the map to select a starting point.\n" +
                        "2. Click a second location to set the destination\n" +
                        "3. Press 'Plan Route' button to calculate the fastest path\n" +
                        "4. Use 'Simulate Conditions' button to apply weather and traffic\n" +
                        "5. Save or load routes from the File Menu",
                "Instructions",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void simulateConditions(){
        myPlannerDashboard.showSimulationPanel();
//        JOptionPane.showMessageDialog(myPlannerDashboard, "Simulate Conditions for Car Route Planner",
//                "Simulate Conditions",
//                JOptionPane.INFORMATION_MESSAGE);
        //model.something
        //view.something
    }

    // called when user hits Apply in the simulation panel
    private void applyConditions() {
        SimulationPanel simPanel = myPlannerDashboard.getSimulationPanel();
        Environment selectedWeather = simPanel.getSelectedWeather();
        double trafficDensity       = simPanel.getTrafficDensity();

        // apply weather and traffic to every road in the graph
        for (Road road : myGraph.getRoads()) {
            myEnvironmentSimulator.applyWeatherRoad(selectedWeather, road);
            myEnvironmentSimulator.applyTrafficRoad(road, trafficDensity);
        }

        // update the safety log so the user sees what was applied
        myPlannerDashboard.updateSafetyLog(
                "Conditions applied:\n" +
                        "  Weather: " + selectedWeather.name() +
                        "  (risk: " + selectedWeather.getRiskFactor() + ")\n" +
                        "  Traffic density: " + (int)(trafficDensity * 100) + "%\n\n" +
                        "Recalculate your route to see updated safety results."
        );
    }

    // called when user hits Reset in the simulation panel
    private void resetConditions() {
        myEnvironmentSimulator.resetConditions(myGraph);
        myPlannerDashboard.getSimulationPanel().resetControls();
        myPlannerDashboard.updateSafetyLog(
                "All conditions reset to default.\n" +
                        "Roads are clear with no traffic."
        );
    }

    //controller listens to view
    private void addMenuBarListeners(){
        myPlannerDashboard.addAboutListener(theEvent -> about());
        myPlannerDashboard.addExitListener(theEvent -> exit());

        myPlannerDashboard.addInstructionsListener(theEvent -> instructions());
        myPlannerDashboard.addLoadRouteListener(theEvent -> loadRoute());
        myPlannerDashboard.addSaveRouteListener(theEvent -> saveRoute());
    }

    //controller listens to view
    private void addControlPanelListeners(){
        myPlannerDashboard.addPlanRouteListener(theEvent -> planRoute());
        myPlannerDashboard.addSimulateConditionsListener(theEvent -> simulateConditions());
        myPlannerDashboard.addClearListener(theEvent -> clearMap());
    }

    public void addMapListener() {
        myPlannerDashboard.setMapClickedListener(this::onMapClicked);
    }


        public void onMapClicked(final GeoPosition thePosition) {


        if (myRoutePlanner.getMyStartPoint() != null && myRoutePlanner.getMyEndPoint() != null) {
            myPlannerDashboard.clearMap();
        }
            // snap clicked point to nearest road intersection
            Intersection nearest =
                    myGraph.getNearestIntersection(
                            thePosition.getLatitude(),
                            thePosition.getLongitude());

            if (nearest == null) {
                return;
            }


            myRoutePlanner.addPoint(thePosition);

            myPlannerDashboard.setWaypoints(
                    myRoutePlanner.getMyStartPoint(),
                    myRoutePlanner.getMyEndPoint());

            updateStatusLog();
        }


    public void updateStatusLog() {
        final StringBuilder sb = new StringBuilder();

        final GeoPosition start = myRoutePlanner.getMyStartPoint();
        final GeoPosition end = myRoutePlanner.getMyEndPoint();

        if (start == null) {
            sb.append("Click a point on the map to set the start.");
        } else {
            sb.append("Start:\n");
            sb.append(String.format("  Lat: %.5f  Lon: %.5f%n",
                    start.getLatitude(), start.getLongitude()));

            if (end == null) {
                sb.append("\nClick a second point to set the destination.");
            } else {
                sb.append("\nEnd:\n");
                sb.append(String.format("  Lat: %.5f  Lon: %.5f%n",
                        end.getLatitude(), end.getLongitude()));
                sb.append("\nRoute ready — click 'Directions' to calculate.");
            }
        }

        myPlannerDashboard.updateSafetyLog(sb.toString());
    }

    public void planRoute() {
        if(!myRoutePlanner.routeSelected()) {
            JOptionPane.showMessageDialog(myPlannerDashboard, "Click a start and end point on the map first",
                    "No points on map selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        myPlannerDashboard.updateSafetyLog("Calculating route...");
        myRoutePlanner.calculateRoute();
    }

    public void clearMap() {
        myPlannerDashboard.clearMap();
    }

    public void onRouteCalculated(final PropertyChangeEvent theEvent) {
        final List<GeoPosition> route = myRoutePlanner.getCalculatedRoute();

        if (route == null || route.isEmpty()) {
            JOptionPane.showMessageDialog(myPlannerDashboard,
                    "No route could be found between those two points.\n"
                            + "Try clicking locations that are on or near roads.",
                    "Route Not Found", JOptionPane.WARNING_MESSAGE);
            myPlannerDashboard.updateSafetyLog(
                    "No route found. Try different start/end points.");
            return;
        }

        final RoutePainter painter =
                new RoutePainter(route, new Color(37, 99, 235));

        myPlannerDashboard.setRoutePainter(painter);

        // Re-draw pins on top of the route line
        myPlannerDashboard.setWaypoints(
                myRoutePlanner.getMyStartPoint(),
                myRoutePlanner.getMyEndPoint());
    }

    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        switch (theEvent.getPropertyName()) {

            case "routeUpdated":
                final boolean routeReady = (Boolean) theEvent.getNewValue();
                myPlannerDashboard.enabledGetDirections(routeReady);
                break;

            case "routeCalculated":
                onRouteCalculated(theEvent);
                break;

            default:
                break;

        }
    }
}


