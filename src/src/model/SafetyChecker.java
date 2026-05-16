package model;

import model.MapGraph;

import java.util.ArrayList;
import java.util.List;

public class SafetyChecker {

    // Risk threshold — if average risk per road exceeds this, route is unsafe
    private static final double UNSAFE_RISK_THRESHOLD = 0.6;

//    private List<Road> myPlannedRoute;
    private List<Road> myPlannedRoads;
    private List<Intersection> myPlannedIntersections;
    private MapGraph myGraph;
    private List<String> myHazards;

    public SafetyChecker(MapGraph theGraph) {
        myGraph = theGraph;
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
            myHazards.add("Route has high risk.");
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

    // Called by RoutePlanner when the primary route is unsafe
    public List<Intersection> suggestAlternative() {
        // algorithm will be called here?
        // RoutePlanner will handle the actual pathfinding for alternatives
        // SafetyChecker just signals that one is needed
        return null; // TODO — wire up to RoutePlanner
    }
}
