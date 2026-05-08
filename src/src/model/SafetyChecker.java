package model;

import java.util.ArrayList;
import java.util.List;

public class SafetyChecker {

    //todo average RF of above 6 for the route >> recalculate?
    //todo different kinds of turns, different risk factors? (might need to make another enum class)

    private List<Road> myPlannedRoute;
    private MapGraph myGraph;

    public SafetyChecker() {
        myPlannedRoute = new ArrayList<Road>();
        myGraph = new MapGraph();
    }

    //algorithm?
    public void analyzeRoute(final List<Road> theRoute) {

        //average risk factor across the whole route >> above 6, suggestAlternative?

    }

    public double getTotalRiskFactor() {

        double totalRiskFactor = 0.0;

        for (int i = 0; i < myPlannedRoute.size(); i++) {
            double currRiskFactor = myPlannedRoute.get(i).getCombinedRiskFactor();
            totalRiskFactor += currRiskFactor;
        }
        return totalRiskFactor;
    }

    public boolean hasBlockedRoads() {

        for (int i = 0; i < myPlannedRoute.size(); i++) {
            if (myPlannedRoute.get(i).isBlocked()) {
                return true;
            }
        }
        return false;
    }

    //will come from route planner i think
    public boolean hasSharpTurns() {

        //return risk factor score for turns
        return false;
    }

    public List<Intersection> suggestAlternative() {
        //algorithm will be called here?
        return null;
    }


}
