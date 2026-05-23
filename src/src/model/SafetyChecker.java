package model;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SafetyChecker {

    // Risk threshold — if average risk per road exceeds this, route is unsafe
    private static final double UNSAFE_RISK_THRESHOLD = 0.6;

    //    private List<Road> myPlannedRoute;
    private List<Road> myPlannedRoads;
    private List<Intersection> myPlannedIntersections;
    private MapGraph myGraph;
    private List<String> myHazards;
    private RoutePlanner myRoutePlanner;

    public SafetyChecker(MapGraph theGraph, RoutePlanner theRoutePlanner) {
        myGraph = theGraph;
        myRoutePlanner = theRoutePlanner;
        myPlannedRoads = new ArrayList<>();
        myPlannedIntersections = new ArrayList<>();
        myHazards = new ArrayList<>();
        // myPlannedRoute = new ArrayList<Road>();
    }

    // Call this every time a new route is calculated
    public void analyzeRoute(final List<Road> theRoads, final List<Intersection> theIntersections) {

        myPlannedRoads = theRoads;
        myPlannedIntersections = theIntersections;

        //clear previous hazards from a different route
        myHazards.clear();

        if (hasBlockedRoads()) {
            myHazards.add("Route has blocked roads.");
        }

        if (hasBlockedIntersections()) {
            myHazards.add("Route has blocked intersections.");
        }

        if (hasHighRisk()) {
            myHazards.add("Route has high risk. Alternate route will be suggested.");
        }
    }

    // Adds up the combined risk factor across all roads in the route
    public double getTotalRiskFactor() {
        double totalRiskFactor = 0.0;
        for (Road road : myPlannedRoads) {
            totalRiskFactor += road.getCombinedRiskFactor();
        }
        return totalRiskFactor;
    }

    // Average risk per road — used to decide if route is unsafe overall
    public double getAverageRiskFactor() {
        if (myPlannedRoads.isEmpty()) {
            return 0.0;
        }
        return getTotalRiskFactor() / myPlannedRoads.size();
    }

    public boolean isRouteSafe() {
        return myHazards.isEmpty();
    }

    public boolean hasBlockedRoads() {

        for (Road road : myPlannedRoads) {
            if (road.isBlocked()) {
                return true;
            }
        }
        return false;
    }

    public boolean hasBlockedIntersections() {
        for (Intersection intersection : myPlannedIntersections) {
            if (intersection.isBlocked()) {
                return true;
            }
        }
        return false;
    }


    private boolean hasHighRisk() {
        return getAverageRiskFactor() > UNSAFE_RISK_THRESHOLD;
    }

    // Returns all hazards found during the last analyzeRoute() call.
    // The GUI safety log panel should display these.
    public List<String> getHazards() {
        return new ArrayList<>(myHazards);
    }

    public List<Road> getPlannedRoads() {
        return Collections.unmodifiableList(myPlannedRoads);
    }

    // Called by RoutePlanner when the primary route is unsafe
    public List<Road> suggestAlternative() {

        double riskFactor = 0.0;
        //copy of original to plug back in
        ArrayList<Road> originalPlannedRoads = new ArrayList<>(myPlannedRoads);


        ArrayList<Road> hazardousRoads = new ArrayList<>();

        //list of hazardous roads
        for (Road road : myPlannedRoads) {
            if (road.getCombinedRiskFactor() > UNSAFE_RISK_THRESHOLD) {
                hazardousRoads.add(road);
            }
        }

        //sets all hazardous roads to blocked so the next findRoute will ignore them
        for (Road road : hazardousRoads) {
            //block hazardous roads and find new path, unblock them after
            road.setBlocked(true);
        }

        //todo might break
        List<Road> newPath = myRoutePlanner.findRoute(myPlannedIntersections.get(0),
                myPlannedIntersections.get(myPlannedIntersections.size() - 1));
        //unblock the roads that were temporarily blocked
        for (Road road : hazardousRoads) {
            road.setBlocked(false);
        }

        myPlannedRoads.clear();

        //put back in the original map
        myPlannedRoads.addAll(originalPlannedRoads);

        return newPath;
    }
}