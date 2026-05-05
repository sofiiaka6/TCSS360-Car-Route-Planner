package model;

import java.util.ArrayList;
import java.util.List;

public class EnvironmentSimulator {

    private MapGraph myGraph;
    private List<Environment> myActiveConditions;
    private Road myRoad;
    private Intersection myIntersection;

    //+ EnvironmentSimulator(graph: MapGraph): void
    public EnvironmentSimulator(MapGraph theGraph) {

        myActiveConditions = new ArrayList<Environment>();

    }

    //todo tie in risk factor
    public void applyWeatherRoad(Environment theCondition, Road theRoad) {
        //theRoad.theCondition = theCondition;
    }

    public void applyWeatherIntersection(Environment theCondition, Intersection theIntersection) {
        //theIntersection.theCondition = theCondition;
    }

    public void applyTrafficRoad(Road theRoad, double theDensity) {
        //theRoad.theTraffic = theDensity;
    }

    public void applyTrafficIntersection(Intersection theIntersection, double theDensity) {
        //theRoad.theTraffic = theDensity;
    }

    //might not need these
//    public void applyObstacleRoad(Road theRoad) {
//
//    }
//
//    public void applyObstacleIntersection(Intersection theIntersection) {
//
//    }

    public void blockRoad(Road theRoad) {
        //theRoad.isBlocked(true);
    }

    public void blockIntersection(Intersection theIntersection) {
        //theIntersection.isBlocked(true);
    }

    public void resetConditions(List<Environment> theConditions) {

    }


    public void simulateScenario(List<Environment> theConditions) {

    }

    public String getCondition(Road theRoad) {
        return "";//theRoad.getCondition();
    }

    public String getCondition(Intersection theIntersection) {
        return "";//theIntersection.getCondition();
    }

    public double getRiskFactorRoad(Road theRoad) {
        return 0;//theRoad.getRiskFactor();
    }

    public double getRiskFactorIntersection(Intersection theIntersection) {
        return 0;//theIntersection.getRiskFactor();
    }
}
