package controller;
import view.RoutePainter;
import view.RoutePlanner;
import org.jxmapviewer.viewer.GeoPosition;
import view.PlannerDashboard;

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

        //controller listents to models:
        myRoutePlanner.addPropertyChangeListener(this);

        //adding listeners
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
                myPlannerDashboard.enabledGetDirections(routeReady);
                break;


            case "routeCalculated":
                List<GeoPosition> route = myRoutePlanner.getCalculatedRoute();

                //need to pick a color to paint the road based on SafetyChecker
                //Testing colors

                Color routeColor = Color.BLUE;
                RoutePainter painter = new RoutePainter(route, routeColor);

                myPlannerDashboard.getMapPanel().getMapViewer().setOverlayPainter(painter);
                myPlannerDashboard.getMapPanel().getMapViewer().repaint();

                break;

            default:
                break;

        }
    }
    }



