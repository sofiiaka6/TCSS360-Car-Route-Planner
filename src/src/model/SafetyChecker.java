package model;

import java.util.ArrayList;
import java.util.List;

public class SafetyChecker {

    // TODO: average RF of above 6 for the route >> recalculate?
    // Risk threshold — if average risk per road exceeds this, route is unsafe
    private static final double UNSAFE_RISK_THRESHOLD = 0.6;
    // TODO: different kinds of turns, different risk factors? (might need to make another enum class)
    // How sharp a turn has to be (in degrees of direction change)
    // to count as each type
    private static final double GENTLE_TURN = 45.0; // slight curve, barely noticeable
    private static final double SHARP_TURN = 100.0; // normal 90° city turn
    private static final double HAIRPIN_TURN = 150.0; // very aggressive turn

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
//        myPlannedRoute = new ArrayList<Road>();
    }

    //algorithm?
    // Call this every time a new route is calculated
    // Roads and intersections must be in the same order as the route
    public void analyzeRoute(final List<Road> theRoads, final List<Intersection> theIntersections) {

        //average risk factor across the whole route >> above 6, suggestAlternative?
        myPlannedRoads = new ArrayList<>(theRoads);
        myPlannedIntersections = new ArrayList<>(theIntersections);
        myHazards.clear(); // reset hazards from previous analysis

        // Run all checks and collect hazards
        if (hasBlockedRoads()) {
            myHazards.add("Route contains one or more blocked roads.");
        }
        if (hasBlockedIntersections()) {
            myHazards.add("Route passes through one or more blocked intersections.");
        }
        if (hasSharpTurns()) {
            myHazards.add("Route contains sharp or hairpin turns.");
        }
        if (hasHighRisk()) {
            myHazards.add("Route has a high overall risk factor due to weather or traffic.");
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

    /**
     * Returns true if the route contains any sharp or hairpin turns.
     * Works by looking at every three consecutive intersections A -> B -> C
     * and calculating how many degrees the direction changes at B.
     * Example — going straight north then turning hard right:
     * A -> B = 0°  (north)
     * B -> C = 90° (east)
     * direction change = 90° -> classified as SHARP turn
     *
     * @return true if the route contains any sharp or hairpin turns, false otherwise.
     */
    public boolean hasSharpTurns() {
        // Need at least 3 intersections to have a turn
        // meaning I need at least 3 points (A, B, C) on the intersection to
        // identify the type of turn
        if (myPlannedIntersections.size() < 3) {
            return false;
        }

        for (int i = 0; i < myPlannedIntersections.size() - 2; i++) {
            Intersection pointA = myPlannedIntersections.get(i);
            Intersection pointB = myPlannedIntersections.get(i + 1);
            Intersection pointC = myPlannedIntersections.get(i + 2);

            TurnSharpness turn = classifyTurn(pointA, pointB, pointC);

            if (turn == TurnSharpness.SHARP || turn == TurnSharpness.HAIRPIN) {
                return true;
            }
        }
        return false;
    }

    /**
     * Classifies every turn in the route and returns the full list.
     * For GUI to highlight specific dangerous turns on the map.
     *
     * @return The full list of the turn's sharpness.
     */
    public List<TurnSharpness> getAllTurns() {
        List<TurnSharpness> turns = new ArrayList<>();
        if (myPlannedIntersections.size() < 3) {
            return turns;
        }

        for (int i = 0; i < myPlannedIntersections.size() - 2; i++) {
            Intersection pointA = myPlannedIntersections.get(i);
            Intersection pointB = myPlannedIntersections.get(i + 1);
            Intersection pointC = myPlannedIntersections.get(i + 2);
            turns.add(classifyTurn(pointA, pointB, pointC));
        }
        return turns;
    }

    /**
     * Figures out what kind of turn happens at pointB when coming from
     * pointA and continuing to pointC.
     * Steps:
     * 1. Calculate the compass angle from A to B (direction you're travelling)
     * 2. Calculate the compass angle from B to C (direction after the turn)
     * 3. Find the difference between those two angle
     * 4. Classify based on how big the change is
     *
     * @param thePointA - the intersection you came from
     * @param thePointB - the intersection where the turn happens
     * @param thePointC - the next intersection you are heading to
     * @return the sharpness classification of the turn at pointB
     */
    private TurnSharpness classifyTurn(Intersection thePointA, Intersection thePointB, Intersection thePointC) {
        double angleAB = calculateAngle(
                thePointA.getX(), thePointA.getY(),
                thePointB.getX(), thePointB.getY()
        );
        double angleBC = calculateAngle(
                thePointB.getX(), thePointB.getY(),
                thePointC.getX(), thePointC.getY()
        );

        // Difference between the two bearings = how much direction changed
        double change = Math.abs(angleBC - angleAB);

        // Adjust to 0-180 range since for example a 270° change and a 90° change
        // are the same turn, just measured from opposite sides
        if (change > 180) {
            change = 360 - change;
        }

        if (change < GENTLE_TURN) {
            return TurnSharpness.STRAIGHT;
        }
        if (change < SHARP_TURN) {
            return TurnSharpness.GENTLE;
        }
        if (change < HAIRPIN_TURN) {
            return TurnSharpness.SHARP;
        }
        return TurnSharpness.HAIRPIN;
    }

    /**
     * Calculates the travel angle (0-360°) from one lat/lon point to another.
     * 0° = north, 90° = east, 180° = south, 270° = west.
     * This tells us which direction we are travelling on that road segment.
     *
     * @param theStartLat - Start Y point.
     * @param theStartLon - Start X point.
     * @param theEndLat - End Y point.
     * @param theEndLon - End X point.
     * @return angle in radians (converted to a 0-360 degree scale)
     */
    private double calculateAngle(double theStartLat, double theStartLon,
                                  double theEndLat, double theEndLon) {
        double startLatRad = Math.toRadians(theStartLat);
        double endLatRad = Math.toRadians(theEndLat);
        double lonDiffRad = Math.toRadians(theEndLon - theStartLon);

        double x = Math.sin(lonDiffRad) * Math.cos(endLatRad);
        double y = Math.cos(startLatRad) * Math.sin(endLatRad)
                - Math.sin(startLatRad) * Math.cos(endLatRad) * Math.cos(lonDiffRad);

        // atan2 gives angle in radians
        // convert from radians to degrees and adjusted to stay within 0-360
        double angle = Math.toDegrees(Math.atan2(x, y));
        return (angle + 360) % 360;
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
