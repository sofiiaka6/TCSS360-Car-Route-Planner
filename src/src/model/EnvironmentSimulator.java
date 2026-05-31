package model;

import model.Environment;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class EnvironmentSimulator {

    private List<Environment> myActiveConditions;

    //+ EnvironmentSimulator(graph: MapGraph): void
    public EnvironmentSimulator(final MapGraph theGraph) {

        myActiveConditions = new ArrayList<Environment>();

    }

    public void applyWeatherRoad(final Environment theCondition, final Road theRoad) {

        Objects.requireNonNull(theCondition, "Environment condition cannot be null");
        Objects.requireNonNull(theRoad, "Road cannot be null");

        theRoad.setCondition(theCondition);
    }

    public void applyTrafficRoad(final Road theRoad, final double theDensity) {

        Objects.requireNonNull(theRoad, "Road cannot be null");

        //check for valid input
        if (theDensity <= 0 || theDensity > 1) {
            return;
        }
        theRoad.setTrafficDensity(theDensity);
    }


    public void blockRoad(final Road theRoad) {

        Objects.requireNonNull(theRoad, "Road cannot be null");
        theRoad.setBlocked(true);
    }

    public void blockIntersection(final Intersection theIntersection) {

        Objects.requireNonNull(theIntersection, "Intersection cannot be null");
        theIntersection.setBlocked(true);
    }

    public void resetConditions(final MapGraph theGraph) {
        for (Road road : theGraph.getRoads()) {
            road.setCondition(Environment.CLEAR);
            road.setTrafficDensity(0.0);
            road.setBlocked(false);
        }
        for (Intersection intersection : theGraph.getIntersections()) {
            intersection.setBlocked(false);
        }
        myActiveConditions.clear();
    }

    public Environment getRoadCondition(final Road theRoad) {

        Objects.requireNonNull(theRoad, "Road cannot be null");
        return theRoad.getCondition();
    }

    public double getRiskFactorRoad(final Road theRoad) {

        Objects.requireNonNull(theRoad, "Road cannot be null");
        return theRoad.getCombinedRiskFactor();
    }

}
