package controller;
import model.Environment;
import model.EnvironmentSimulator;
import model.MapGraph;
import model.Road;
import view.RoutePlanner;
import org.jxmapviewer.viewer.GeoPosition;
import view.PlannerDashboard;
import view.SimulationPanel;

import javax.swing.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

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
            myPlannerDashboard.enabledPlanRoute(myRoutePlanner.routeSelected());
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
    }

    private void exit() {
        int result = JOptionPane.showConfirmDialog(myPlannerDashboard,
                "Are you sure you want to Exit?",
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
    }

    private void addMapListener() {
        myPlannerDashboard.setMapClickedListener(this::onMapClicked);
    }

    private void onMapClicked(final GeoPosition thePosition) {
        myRoutePlanner.addPoint(thePosition);
        updateStatusLog();
    }

    private void updateStatusLog() {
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
                sb.append("\nRoute ready — click 'Plan Route' to calculate.");
            }
        }

        myPlannerDashboard.updateSafetyLog(sb.toString());
    }

    private void planRoute() {
        myRoutePlanner.calculateRoute();
        myPlannerDashboard.updateSafetyLog("Route calculated. \n Start: "
                + myRoutePlanner.getMyStartPoint()
                + "/n End: " + myRoutePlanner.getMyEndPoint()
                + "\n");
    }

    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        switch (theEvent.getPropertyName()) {

            case "routeUpdated":
                final boolean routeReady = (Boolean) theEvent.getNewValue();
                myPlannerDashboard.enabledPlanRoute(routeReady);
                break;

            case "routeCalculated":
                // routepainter to draw the route on the map
                break;

            default:
                break;

        }
    }
}


