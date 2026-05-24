package model;

import java.util.*;


// NEEDS TO CONNECT TO MAPPANEL
public class MapGraph {

    private List<Intersection> myIntersections;
    private List<Road> myRoads;
    private Map<Intersection, List<Road>> myAdjacencyList;

    public MapGraph() {
        myIntersections = new ArrayList<>();
        myRoads = new ArrayList<>();
        myAdjacencyList = new HashMap<>();
    }

    public void addIntersection(Intersection theIntersection) {
        myIntersections.add(theIntersection);
        myAdjacencyList.put(theIntersection, new ArrayList<>());
    }

    public void addRoad(Road theRoad) {
        myRoads.add(theRoad);
        // add to adjacency list so we can look up neighbors
        myAdjacencyList
                .get(theRoad.getStart())
                .add(theRoad);

        myAdjacencyList
                .get(theRoad.getEnd())
                .add(theRoad);
    }

    // What RoutePlanner calls to get neighboring roads from an intersection
    public List<Road> getNeighbors(Intersection theIntersection) {
        return myAdjacencyList.getOrDefault(theIntersection, new ArrayList<>());
    }

    public List<Intersection> getIntersections() {
        return myIntersections;
    }

    public List<Road> getRoads() {
        return myRoads;
    }

    // Called by EnvironmentSimulator to apply weather to all roads
    public void updateTraffic() {
        for (Road road : myRoads) {
            // EnvironmentSimulator should handle the actual logic
            // this just triggers a refresh

        }
    }

    //for converting latitude and longitude to an intersection point
    public Intersection getNearestIntersection(final double theLat, final double theLon) {

        Intersection nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (Intersection intersection : myIntersections) {
            //difference in distance between geographic point and intersection
            double distance = Math.abs(intersection.getX() - theLat)
                    + Math.abs(intersection.getY() - theLon);
            //found valid intersection
            if (distance < minDistance) {
                minDistance = distance;
                nearest = intersection;
            }
        }
        return nearest;
    }

//    // Fallback hardcoded map if API is unavailable
//    public void loadSimulatedMap() {
//        Intersection a = new Intersection("1", 0.0, 0.0, "Main & 1st");
//        Intersection b = new Intersection("2", 0.1, 0.0, "Main & 2nd");
//        Intersection c = new Intersection("3", 0.1, 0.1, "Oak & 2nd");
//        Intersection d = new Intersection("4", 0.0, 0.1, "Oak & 1st");
//        Intersection e = new Intersection("5", 0.2, 0.0, "Main & 3rd");
//
//        addIntersection(a);
//        addIntersection(b);
//        addIntersection(c);
//        addIntersection(d);
//        addIntersection(e);
//
//        // roads go both ways
//        addRoad(new Road(a, b, 1.0, 30));
//        addRoad(new Road(b, a, 1.0, 30));
//        addRoad(new Road(b, c, 1.2, 25));
//        addRoad(new Road(c, b, 1.2, 25));
//        addRoad(new Road(c, d, 1.0, 25));
//        addRoad(new Road(d, a, 1.0, 30));
//        addRoad(new Road(b, e, 0.8, 40));
//        addRoad(new Road(e, b, 0.8, 40));
//    }
}