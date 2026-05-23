package controller;

import model.*;
import view.*;
import org.jxmapviewer.viewer.GeoPosition;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

public class CarPlannerController implements PropertyChangeListener {

    private final PlannerDashboard    myPlannerDashboard;
    private final RoutePlanner        myRoutePlanner;
    private final MapGraph            myGraph;
    private final EnvironmentSimulator myEnvironmentSimulator;
    private final SafetyChecker       mySafetyChecker;

    public CarPlannerController(final PlannerDashboard thePlannerDashboard,
                                final RoutePlanner theRoutePlanner,
                                final MapGraph theGraph,
                                final SafetyChecker theSafetyChecker) {

        myPlannerDashboard    = thePlannerDashboard;
        myRoutePlanner        = theRoutePlanner;
        myGraph               = theGraph;
        myEnvironmentSimulator = new EnvironmentSimulator(theGraph);
        mySafetyChecker       = theSafetyChecker;

        // Wire simulation panel buttons
        SimulationPanel simPanel = myPlannerDashboard.getSimulationPanel();
        simPanel.addApplyListener(e -> applyConditions());
        simPanel.addResetListener(e -> resetConditions());

        // Listen to model property changes
        myRoutePlanner.addPropertyChangeListener(this);

        addListeners();
        myPlannerDashboard.updateSafetyLog("Click on the map to set your starting point.");
        myPlannerDashboard.resetConditionsDisplay();
    }

    // ── Listener wiring ───────────────────────────────────────────────────────

    private void addListeners() {
        addMenuBarListeners();
        addControlPanelListeners();
        addMapListener();
    }

    private void addMenuBarListeners() {
        myPlannerDashboard.addAboutListener(e -> about());
        myPlannerDashboard.addExitListener(e -> exit());
        myPlannerDashboard.addInstructionsListener(e -> instructions());
        myPlannerDashboard.addLoadRouteListener(e -> loadRoute());
        myPlannerDashboard.addSaveRouteListener(e -> saveRoute());
    }

    private void addControlPanelListeners() {
        myPlannerDashboard.addPlanRouteListener(e -> planRoute());
        myPlannerDashboard.addSimulateConditionsListener(e -> simulateConditions());
        myPlannerDashboard.addClearListener(e -> clearMap());
    }

    private void addMapListener() {
        // Single listener registered once — no double-registration
        myPlannerDashboard.setMapClickedListener(this::onMapClicked);
    }

    // ── Map click ─────────────────────────────────────────────────────────────

    public void onMapClicked(final GeoPosition thePosition) {
        // If both points are already set, clicking starts a fresh route
        if (myRoutePlanner.getMyStartPoint() != null
                && myRoutePlanner.getMyEndPoint() != null) {
            myPlannerDashboard.clearMap();
        }

        Intersection nearest = myGraph.getNearestIntersection(
                thePosition.getLatitude(), thePosition.getLongitude());

        if (nearest == null) {
            return;
        }

        myRoutePlanner.addPoint(thePosition);

        myPlannerDashboard.setWaypoints(
                myRoutePlanner.getMyStartPoint(),
                myRoutePlanner.getMyEndPoint());

        updateStatusLog();
    }

    // ── Route planning ────────────────────────────────────────────────────────

    public void planRoute() {
        if (!myRoutePlanner.routeSelected()) {
            JOptionPane.showMessageDialog(myPlannerDashboard,
                    "Click a start and end point on the map first.",
                    "No points selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        myPlannerDashboard.updateSafetyLog("Calculating route…");
        myRoutePlanner.calculateRoute();
    }

    public void clearMap() {
        myRoutePlanner.clearPoints();
        myPlannerDashboard.clearMap();
        myPlannerDashboard.updateSafetyLog("Map cleared. Click to set a new start point.");
    }

    // ── Simulation ────────────────────────────────────────────────────────────

    private void simulateConditions() {
        myPlannerDashboard.showSimulationPanel();
    }

    private void applyConditions() {
        SimulationPanel simPanel       = myPlannerDashboard.getSimulationPanel();
        Environment     selectedWeather = simPanel.getSelectedWeather();
        double          trafficDensity  = simPanel.getTrafficDensity();
        int             trafficPercent  = (int) Math.round(trafficDensity * 100);

        for (Road road : myGraph.getRoads()) {
            myEnvironmentSimulator.applyWeatherRoad(selectedWeather, road);
            myEnvironmentSimulator.applyTrafficRoad(road, trafficDensity);
        }

        // Update the Conditions section in the safety panel
        myPlannerDashboard.updateConditions(selectedWeather, trafficPercent);
        myPlannerDashboard.updateSafetyLog(
                "Conditions applied — recalculate your route to see updated safety results.");
    }

    private void resetConditions() {
        myEnvironmentSimulator.resetConditions(myGraph);
        myPlannerDashboard.getSimulationPanel().resetControls();
        myPlannerDashboard.resetConditionsDisplay();
        myPlannerDashboard.updateSafetyLog("Conditions reset — roads are clear with no traffic.");
    }

    // ── Property change handler ───────────────────────────────────────────────

    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        switch (theEvent.getPropertyName()) {

            case "routeUpdated":
                myPlannerDashboard.enabledGetDirections(
                        (Boolean) theEvent.getNewValue());
                break;

            case "routeCalculated":
                onRouteCalculated(theEvent);
                break;

            default:
                break;
        }
    }

    private void onRouteCalculated(final PropertyChangeEvent theEvent) {
        final List<GeoPosition> route = myRoutePlanner.getCalculatedRoute();

        if (route == null || route.isEmpty()) {
            JOptionPane.showMessageDialog(myPlannerDashboard,
                    "No route could be found between those two points.\n"
                            + "Try clicking locations that are on or near roads.",
                    "Route Not Found", JOptionPane.WARNING_MESSAGE);
            myPlannerDashboard.updateSafetyLog("No route found. Try different start/end points.");
            return;
        }

        // Draw the route
        myPlannerDashboard.setRoutePainter(
                new RoutePainter(route, new Color(37, 99, 235)));
        myPlannerDashboard.setWaypoints(
                myRoutePlanner.getMyStartPoint(),
                myRoutePlanner.getMyEndPoint());

        // Compute route stats from the planned roads in SafetyChecker
        List<Road> roads = mySafetyChecker.getPlannedRoads();

        double totalDistanceMiles = 0;
        double totalTimeHours     = 0;
        for (Road road : roads) {
            totalDistanceMiles += road.getDistanceInMiles();
            totalTimeHours     += road.getTravelTimeHours();
        }

        myPlannerDashboard.updateRouteInfo(
                totalDistanceMiles,
                totalTimeHours,
                roads.size(),
                mySafetyChecker.getAverageRiskFactor());

        // Update safety report
        myPlannerDashboard.updateSafetyReport(mySafetyChecker.getHazards());
    }



    public void updateStatusLog() {
        final GeoPosition start = myRoutePlanner.getMyStartPoint();
        final GeoPosition end   = myRoutePlanner.getMyEndPoint();
        final StringBuilder sb  = new StringBuilder();

        if (start == null) {
            sb.append("Click a point on the map to set the start.");
        } else {
            sb.append(String.format("Start:  Lat %.5f  Lon %.5f",
                    start.getLatitude(), start.getLongitude()));

            if (end == null) {
                sb.append("\n\nClick a second point to set the destination.");
            } else {
                sb.append(String.format("End:    Lat %.5f  Lon %.5f",
                        end.getLatitude(), end.getLongitude()));
                sb.append("\n\nRoute ready — click 'Directions' to calculate.");
            }
        }
        myPlannerDashboard.updateSafetyLog(sb.toString());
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
        }
        JOptionPane.showMessageDialog(myPlannerDashboard,
                "Saving Route…", "Save Route", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadRoute() {
        JOptionPane.showMessageDialog(myPlannerDashboard,
                "Loading Route…", "Load Route", JOptionPane.INFORMATION_MESSAGE);
    }

    private void about() {
        JOptionPane.showMessageDialog(myPlannerDashboard,
                "Route-planning and safety-checking application for autonomous cars.\n"
                        + "The system generates routes between user-specified points and simulates\n"
                        + "environmental conditions that may affect route safety.",
                "About Self-Driving Car Route Planner and Safety Checker",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void instructions() {
        JOptionPane.showMessageDialog(myPlannerDashboard,
                "How to use Self-Driving Car Route Planner and Safety Checker:\n\n"
                        + "1. Click on the map to select a starting point.\n"
                        + "2. Click a second location to set the destination.\n"
                        + "3. Press 'Directions' to calculate the fastest path.\n"
                        + "4. Use 'Simulate Conditions' to apply weather and traffic.\n"
                        + "5. Save or load routes from the File menu.",
                "Instructions",
                JOptionPane.INFORMATION_MESSAGE);
    }
}