package model;

import model.Environment;
import model.Intersection;

public class Road {

    private Intersection myStart;
    private Intersection myEnd;
    private double myDistanceInMiles;
    private int mySpeedLimit;
    private Environment myCondition;
    private boolean myIsBlocked;
    private double myTrafficDensity;
    private TurnSharpness myTurnSharpness;

    public Road(Intersection theStart, Intersection theEnd,
                double theDistanceInMiles, int theSpeedLimit) {
        myStart = theStart;
        myEnd = theEnd;
        myDistanceInMiles = theDistanceInMiles;
        mySpeedLimit = theSpeedLimit;
        myCondition = Environment.CLEAR; // no/clear weather by default
        myIsBlocked = false;
        myTrafficDensity  = 0.0;
        myTurnSharpness = TurnSharpness.STRAIGHT;
    }

    public Intersection getStart() {
        return myStart;
    }
    public Intersection getEnd() {
        return myEnd;
    }

    //backtracking for A* algorithm
    public Intersection getOtherEnd(Intersection thePrevIntersection) {
        if (thePrevIntersection.equals(myStart)) {
            return myEnd;
        } else if (thePrevIntersection.equals(myEnd)) {
            return myStart;
        }
        return null;
    }

    public double getDistanceInMiles() {
        return myDistanceInMiles;
    }
    public int getSpeedLimit() {
        return mySpeedLimit;
    }

    public Environment getCondition() {
        return myCondition;
    }

    // Should be called EnvironmentSimulator to apply weather
    public void setCondition(Environment theCondition) {
        myCondition = theCondition;
    }

    public boolean isBlocked() {
        return myIsBlocked;
    }

    // Called by EnvironmentSimulator when user blocks a road
    public void setBlocked(boolean theBlocked) {
        myIsBlocked = theBlocked;
    }

    public double getTrafficDensity() {
        return myTrafficDensity;
    }

    // EnvironmentSimulator should call it when user applies traffic
    // density is 0.0 (no traffic) to 1.0 (huge traffic)
    public void setTrafficDensity(double theDensity) {
        myTrafficDensity = Math.max(0.0, Math.min(1.0, theDensity));
    }

    /**
     * Calculates how fast you can actually travel on this road right now,
     * accounting for weather conditions and traffic density.
     *
     * weatherReduction: 1.0 means no weather impact, 0.0 means road is undriveable
     * trafficReduction: 1.0 means no traffic, 0.0 means gridlock
     *
     * Example — HEAVY_SNOW (risk 0.6) + heavy traffic (density 0.7) on 35mph road:
     *   effectiveSpeed = 35 * (1 - 0.6) * (1 - 0.7)
     *                  = 35 * 0.4 * 0.3
     *                  = 4.2 mph
     *
     * Example — CLEAR (risk 0.0) + no traffic (density 0.0) on 35mph road:
     *   effectiveSpeed = 35 * (1 - 0.0) * (1 - 0.0)
     *                  = 35 * 1.0 * 1.0
     *                  = 35 mph  (full speed, no reduction)
     */
    public double getEffectiveSpeed() {
        double weatherReduction = 1.0 - myCondition.getRiskFactor();
        double trafficReduction = 1.0 - myTrafficDensity;
        return (int) mySpeedLimit * weatherReduction * trafficReduction;
    }

    // Calculates how long it takes to drive this road segment in hours.
    // Returns Double.MAX_VALUE (essentially infinity) if the road is blocked
    // or if effective speed drops to zero, so A* never selects it.
    //
    // Example — 2 mile road, HEAVY_SNOW (risk 0.6), heavy traffic (density 0.7):
    //   effectiveSpeed = 35 * (1 - 0.6) * (1 - 0.7) = 4.2 mph
    //   travelTime     = 2.0 / 4.2 = 0.476 hours (~28 minutes)
    //
    // Example — 2 mile road, CLEAR (risk 0.0), no traffic (density 0.0):
    //   effectiveSpeed = 35 * 1.0 * 1.0 = 35 mph
    //   travelTime     = 2.0 / 35 = 0.057 hours (~3.4 minutes)
    public double getTravelTimeHours() {
        if (myIsBlocked) {
            return Double.MAX_VALUE;
        }
        double effectiveSpeed = getEffectiveSpeed();
        if (effectiveSpeed <= 0){
            return Double.MAX_VALUE;
        }
        return myDistanceInMiles / effectiveSpeed;
    }

    public TurnSharpness getTurnSharpness() {
        return myTurnSharpness;
    }

    public void setTurnSharpness(TurnSharpness theTurnSharpness) {
        myTurnSharpness = theTurnSharpness;
    }

    // Returns the total risk for this specific road segment,
    // combining weather risk and traffic density.
    public double getCombinedRiskFactor() {
        return myCondition.getRiskFactor() + myTrafficDensity + myTurnSharpness.getRiskFactor();
    }

    // Returns true if conditions make this road effectively undriveable
    // Used to warn user before showing broken time calculations
    public boolean isEffectivelyUndriveable() {
        return getEffectiveSpeed() < 2.0; // under 2mph is not realistic
    }

    @Override
    public String toString() {
        return myStart.getLabel() + " → " + myEnd.getLabel() +
                " (" + String.format("%.2f", myDistanceInMiles) + " mi, " +
                mySpeedLimit + " mph, " + myCondition + ")";
    }
}