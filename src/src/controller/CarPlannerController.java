package controller;
import view.MapPanel;
import view.RoutePainter;
import org.jxmapviewer.viewer.GeoPosition;
import view.PlannerDashboard;
import model.RoutePlanner;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

public class CarPlannerController implements PropertyChangeListener {
   //add all classes that need listeners
    private PlannerDashboard myPlannerDashboard;
    private final RoutePlanner myRoutePlanner;

    //store reference to ALL models
    public CarPlannerController(final PlannerDashboard thePlannerDashboard, final RoutePlanner theRoutePlanner) {

        myPlannerDashboard = thePlannerDashboard;
        //do the same for all the other classes
        myRoutePlanner = theRoutePlanner;


        //controller listens to models:
        myRoutePlanner.addPropertyChangeListener(this);

        //adding listeners from view to controller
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
                    "No route to save.\n Please select a start and end point.",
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
            "3. Press 'Directions' button to calculate the fastest path\n" +
            "4. Use 'Simulate Conditions' button to apply weather and traffic\n" +
            "5. Save or load routes from the File Menu",
            "Instructions",
            JOptionPane.INFORMATION_MESSAGE);
    }


    private void simulateConditions(){
    JOptionPane.showMessageDialog(myPlannerDashboard, "Simulate Conditions for Car Route Planner",
            "Simulate Conditions",
            JOptionPane.INFORMATION_MESSAGE);

        //model.something
        //view.something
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

        myPlannerDashboard.setWaypoints(myRoutePlanner.getMyStartPoint(), myRoutePlanner.getMyEndPoint());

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
                sb.append("\nClick 'Directions' to calculate route.");
            }
        }

        myPlannerDashboard.updateSafetyLog(sb.toString());
    }


    private void planRoute() {
        if(!myRoutePlanner.routeSelected()) {
            JOptionPane.showMessageDialog(myPlannerDashboard, "Click a start and end point on the map first",
                    "No points on map selectd", JOptionPane.WARNING_MESSAGE);
            return;
        }

        myPlannerDashboard.updateSafetyLog("Calculating route...");
        myRoutePlanner.calculateRoute();
    }


    private void onRouteCalculated(final PropertyChangeEvent theEvent) {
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

        // Draw the route line on the map
        final RoutePainter painter = new RoutePainter(route, new Color(37, 99, 235));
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



