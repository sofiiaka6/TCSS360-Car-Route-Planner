package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SafetyChecker {

    // Risk threshold — if average risk per road exceeds this, route is unsafe
    private static final double UNSAFE_RISK_THRESHOLD = 0.6;

    // Add these constants at the top with UNSAFE_RISK_THRESHOLD
    private static final double GENTLE_TURN  = 30.0;
    private static final double SHARP_TURN   = 135.0;
    private static final double HAIRPIN_TURN = 170.0;

    //    private List<Road> myPlannedRoute;
    private List<Road> myPlannedRoads;
    private List<Intersection> myPlannedIntersections;
    private MapGraph myGraph;
    private List<String> myHazards;
    private RoutePlanner myRoutePlanner;

    public SafetyChecker(MapGraph theGraph) {
        myGraph = theGraph;
        myPlannedRoads = new ArrayList<>();
        myPlannedIntersections = new ArrayList<>();
        myHazards = new ArrayList<>();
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

        if (hasSharpTurns()) {
            myHazards.add("Route contains sharp or hairpin turns.");
        }

        if (hasHighRiskCombination()) {
            myHazards.add("Route has a dangerous weather and traffic combination.");
        } else if (hasHighRisk()) {
            myHazards.add("Route has high overall risk.");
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

    public void setRoutePlanner(RoutePlanner theRoutePlanner) {
        myRoutePlanner = theRoutePlanner;
    }

    // Called by RoutePlanner when the primary route is unsafe
    public List<Road> suggestAlternative() {

        if (myPlannedRoads.isEmpty() || myRoutePlanner == null) {
            return Collections.emptyList();
        }

        // Get true start and end from the road list directly
        Intersection routeStart = myPlannedRoads.get(0).getStart();
        Intersection routeEnd   = myPlannedRoads.get(myPlannedRoads.size() - 1).getEnd();

        // Temporarily block all high-risk roads
        List<Road> blockedRoads = new ArrayList<>();

        for (Road road : myPlannedRoads) {
            if (road.getCombinedRiskFactor() > UNSAFE_RISK_THRESHOLD || road.isBlocked()) {
                road.setBlocked(true);
                blockedRoads.add(road);
            }
        }

        // Also block roads involved in sharp/hairpin turns
        if (myPlannedIntersections.size() >= 3) {
            for (int i = 0; i < myPlannedIntersections.size() - 2; i++) {
                Intersection a = myPlannedIntersections.get(i);
                Intersection b = myPlannedIntersections.get(i + 1);
                Intersection c = myPlannedIntersections.get(i + 2);

                TurnSharpness turn = classifyTurn(a, b, c);
                if (turn == TurnSharpness.SHARP || turn == TurnSharpness.HAIRPIN) {
                    // Block the road going INTO the sharp turn
                    int roadIndex = i / 2;
                    if (roadIndex < myPlannedRoads.size()) {
                        Road sharpRoad = myPlannedRoads.get(roadIndex);
                        if (!sharpRoad.isBlocked()) {
                            sharpRoad.setBlocked(true);
                            blockedRoads.add(sharpRoad);
                        }
                    }
                }
            }
        }

        System.out.println("Blocked for alt: risk roads=" +
                myPlannedRoads.stream().filter(r -> r.getCombinedRiskFactor() > UNSAFE_RISK_THRESHOLD).count() +
                ", sharp turn roads blocked=" + blockedRoads.size() +
                ", intersections=" + myPlannedIntersections.size());

        // If nothing was blocked, there's nothing we can do differently
        if (blockedRoads.isEmpty()) {
            return Collections.emptyList();
        }

        // Find alternative route avoiding those roads
        List<Road> newPath = myRoutePlanner.findRoute(routeStart, routeEnd);

        // Always unblock them after, no matter what
        for (Road road : blockedRoads) {
            road.setBlocked(false);
        }

        return newPath;
    }

    // Returns true if the route contains any sharp or hairpin turns.
    // Looks at every three consecutive intersections A → B → C
    // and calculates how much the direction changes at B.
    public boolean hasSharpTurns() {
        if (myPlannedIntersections.size() < 3) return false;

        boolean foundSharp = false;

        for (int i = 0; i < myPlannedIntersections.size() - 2; i++) {
            Intersection pointA = myPlannedIntersections.get(i);
            Intersection pointB = myPlannedIntersections.get(i + 1);
            Intersection pointC = myPlannedIntersections.get(i + 2);

            TurnSharpness turn = classifyTurn(pointA, pointB, pointC);

            //set turn sharpness
            if (i < myPlannedRoads.size()) {
                myPlannedRoads.get(i).setTurnSharpness(turn);
            }

            if (turn == TurnSharpness.SHARP || turn == TurnSharpness.HAIRPIN) {
                foundSharp = true;
            }
        }
        return foundSharp;
    }

    // Returns a list of all turns classified — useful for the GUI
    // to highlight specific dangerous intersections
    public List<TurnSharpness> getAllTurns() {
        List<TurnSharpness> turns = new ArrayList<>();
        if (myPlannedIntersections.size() < 3) return turns;

        for (int i = 0; i < myPlannedIntersections.size() - 2; i++) {
            turns.add(classifyTurn(
                    myPlannedIntersections.get(i),
                    myPlannedIntersections.get(i + 1),
                    myPlannedIntersections.get(i + 2)
            ));
        }
        return turns;
    }

    // Classifies the turn at pointB coming from pointA heading to pointC
    public TurnSharpness classifyTurn(final Intersection thePointA,
                                       final Intersection thePointB,
                                       final Intersection thePointC) {
        double angleAB = calculateAngle(
                thePointA.getX(), thePointA.getY(),
                thePointB.getX(), thePointB.getY()
        );
        double angleBC = calculateAngle(
                thePointB.getX(), thePointB.getY(),
                thePointC.getX(), thePointC.getY()
        );

        double change = Math.abs(angleBC - angleAB);

        // Adjust to 0-180 range since a 270° change and a 90° change
        // are the same turn, just measured from opposite sides
        if (change > 180) {
            change = 360 - change;
        }

        if (change < GENTLE_TURN)  return TurnSharpness.STRAIGHT;
        if (change < SHARP_TURN)   return TurnSharpness.GENTLE;
        if (change < HAIRPIN_TURN) return TurnSharpness.SHARP;
        return TurnSharpness.HAIRPIN;
    }

    /**
     * Calculates the travel angle (0-360°) from one lat/lon point to another.
     * 0° = north, 90° = east, 180° = south, 270° = west.
     * This tells us which direction we are travelling on that road segment.
     *
     * @param theStartLat - Start Y point
     * @param theStartLon - Start X point
     * @param theEndLat - End Y point
     * @param theEndLon - End X point
     * @return angle in degrees, adjusted to stay within 0-360
     */
    private double calculateAngle(final double theStartLat, final double theStartLon,
                                  final double theEndLat,   final double theEndLon) {
        double startLatRad = Math.toRadians(theStartLat);
        double endLatRad   = Math.toRadians(theEndLat);
        double lonDiffRad  = Math.toRadians(theEndLon - theStartLon);

        double x = Math.sin(lonDiffRad) * Math.cos(endLatRad);
        double y = Math.cos(startLatRad) * Math.sin(endLatRad)
                - Math.sin(startLatRad) * Math.cos(endLatRad) * Math.cos(lonDiffRad);

        // Convert from radians to degrees and adjust to stay within 0-360
        double angle = Math.toDegrees(Math.atan2(x, y));
        return (angle + 360) % 360;
    }

    // Specifically flags dangerous weather + traffic combination
    // not just high risk in general
    private boolean hasHighRiskCombination() {
        for (Road road : myPlannedRoads) {
            boolean badWeather = road.getCondition().getRiskFactor() >= 0.5;
            boolean heavyTraffic = road.getTrafficDensity() >= 0.5;
            if (badWeather && heavyTraffic) {
                return true;
            }
        }
        return false;
    }
}