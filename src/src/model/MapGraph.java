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

    public void addIntersection(final Intersection theIntersection) {
        myIntersections.add(theIntersection);
        myAdjacencyList.put(theIntersection, new ArrayList<>());
    }

    public void addRoad(final Road theRoad) {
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
    public List<Road> getNeighbors(final Intersection theIntersection) {
        return myAdjacencyList.getOrDefault(theIntersection, new ArrayList<>());
    }

    public List<Intersection> getIntersections() {
        return myIntersections;
    }

    public List<Road> getRoads() {
        return myRoads;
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
}