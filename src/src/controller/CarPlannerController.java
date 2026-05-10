package controller;

import view.PlannerDashboard;
import model.RoutePlanner;

import javax.swing.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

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
        addListeners();
    }

    private void exit() {
        int result = JOptionPane.showConfirmDialog(myPlannerDashboard, "Are you sure you want to Exit?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private void saveRoute() {

    }

    private void loadRoute() {

    }


    private void about()  {
       String about = "Route-planning and safety-checking application for autonomous cars. " +
               "The system will generate routes between user-specified points and simulate environmental conditions that may aﬀect route safety.";
        JOptionPane.showMessageDialog(myPlannerDashboard, about, "About Self-Driving Car Route Planner and Safety Checker", JOptionPane.INFORMATION_MESSAGE);
    }

    private void instructions(){

    }

    private void planRoute(){
        //model. something
        //view. something
    }

    private void simulateConditions(){
    //model.something
        //view.something
    }


    private void addListeners() {
        addMenuBarListeners();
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


    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
//        switch (theEvent.getPropertyName()) {
//
//            case: "routeUpdated"
//
//                    boolean enabled =
//        }
    }
    }



