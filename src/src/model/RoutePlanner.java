package model;

import org.jxmapviewer.viewer.GeoPosition;

import java.util.*;

import model.AbstractModel;
import org.jxmapviewer.viewer.GeoPosition;
import model.SafetyChecker;
import model.MapGraph;

import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;
import java.beans.PropertyChangeSupport;

// CONNECT TO ROUTEPAINTER
//USES ALGORITHM
public class RoutePlanner extends AbstractModel {
    private GeoPosition myStartPoint;
    private GeoPosition myEndPoint;
    private MapGraph myMapGraph;
    private SafetyChecker mySafetyChecker;
    private List<GeoPosition> myCalculatedRoute = new ArrayList<>();

    public RoutePlanner(model.MapGraph theGraph) {
        myMapGraph = theGraph;
        mySafetyChecker = new SafetyChecker(theGraph);
        mySafetyChecker.setRoutePlanner(this);
    }


    public void addPoint(final GeoPosition thePoint) {
        GeoPosition oldStartPoint = myStartPoint;
        GeoPosition oldEndPoint = myEndPoint;

        if (myStartPoint == null) {
            myStartPoint = thePoint;
        } else if (myEndPoint == null) {
            myEndPoint = thePoint;
        } else {
            myStartPoint = thePoint;
            myEndPoint = null;
        }
        myChanges.firePropertyChange("routeUpdated", false, true);
    }

    public GeoPosition getMyStartPoint() {
        return myStartPoint;
    }

    public GeoPosition getMyEndPoint() {
        return myEndPoint;
    }

    public void clearPoints() {
        myStartPoint = null;
        myEndPoint = null;
        myChanges.firePropertyChange("routeUpdated", true, false);
    }

    public boolean routeSelected() {
        return myStartPoint != null && myEndPoint != null;
    }

    public void calculateRoute() {
        if (!routeSelected()) {
            return;
        }

        System.out.println("Calculating route from " + myStartPoint + " to " + myEndPoint);


        final GeoPosition oldStartPoint = myStartPoint;
        myChanges.firePropertyChange("routeStart", oldStartPoint, myStartPoint);
        final GeoPosition oldEndPoint = myEndPoint;
        myChanges.firePropertyChange("routeEnd", oldEndPoint, myEndPoint);

        // Snap clicked GeoPositions to nearest real intersections in the graph
        final Intersection start = myMapGraph.getNearestIntersection(
                myStartPoint.getLatitude(), myStartPoint.getLongitude());
        final Intersection end = myMapGraph.getNearestIntersection(
                myEndPoint.getLatitude(), myEndPoint.getLongitude());

        if (start == null || end == null) {
            System.out.println("Could not snap points to intersections.");
            myChanges.firePropertyChange("routeCalculated", null, false);
            return;
        }

        // Run A* algorithm
        List<Road> path = findRoute(start, end);

        if (path.isEmpty()) {
            System.out.println("No route found between selected points.");
            myChanges.firePropertyChange("routeCalculated", null, false);
            return;
        }

        // Check safety and use alternative if unsafe
//        if (!mySafetyChecker.isRouteSafe()) {
//            System.out.println("Route is unsafe, looking for alternative...");
//            List<Road> alternative = mySafetyChecker.suggestAlternative();
//            if (alternative != null && !alternative.isEmpty()) {
//                path = alternative;
//            }
//        }
        // If route is unsafe, try to find a safer alternative
        if (!mySafetyChecker.isRouteSafe()) {
            System.out.println("Route is unsafe, looking for alternative...");
            List<Road> alternative = mySafetyChecker.suggestAlternative();
            if (alternative != null && !alternative.isEmpty()) {
                System.out.println("Alternative route found.");
                path = alternative;
                // Re-analyze the alternative so hazards list is up to date
                List<Intersection> altIntersections = new ArrayList<>();
                for (Road road : path) {
                    altIntersections.add(road.getStart());
                    altIntersections.add(road.getEnd());
                }
                mySafetyChecker.analyzeRoute(path, altIntersections);
            } else {
                System.out.println("No safe alternative found, using original route.");
            }
        }

        // Convert road list to GeoPositions for RoutePainter
        myCalculatedRoute = convertPathToGeoPositions(path);
        myChanges.firePropertyChange("routeCalculated", null, true);
    }

    //algorithm will consider:
    //-risk factor (Environment and TurnSharpness)
    //-number of blocked roads
    //-distance
    //-time

    //algorithm A*
    //f = g + h
    //g = travel time from start
    //h = estimated time to end (straight line estimation)


    public List<Road> findRoute(final Intersection theStart, final Intersection theEnd) {

        /* setup */
        //nodes that need to be explored, sorted by lowest f score
        PriorityQueue<Node> toExplore = new PriorityQueue<>(
                //sorts the PQ by best f score
                (nodeA, nodeB) -> Double.compare(nodeA.f, nodeB.f));

        //tracks best travel time from start at each intersection
        //intersection, g
        HashMap<Intersection, Double> gScore = new HashMap<>();

        //tracks previous intersections
        HashMap<Intersection, Intersection> cameFrom = new HashMap<>();

        //for walkBack, tracks the road taken at a certain intersection
        HashMap<Intersection, Road> roadTaken = new HashMap<>();

        //set start g to 0.0
        gScore.put(theStart, 0.0);
        //add start to PQ - algorithm starts at the beginning and looks at adjacent nodes to see what has the best score
        toExplore.add(new Node((theStart), estimatedTime(theStart, theEnd)));


        /* algorithm */
        while (!toExplore.isEmpty()) {

            //pop the fastest node off (first case would be start)
            Node current = toExplore.poll();

            if (current.intersection.equals(theEnd)) {

                List<Road> path = walkBack(cameFrom, roadTaken, theEnd);

                List<Intersection> intersections = new ArrayList<>();
                for (Road road : path) {
                    intersections.add(road.getStart());
                    intersections.add(road.getEnd());
                }

                mySafetyChecker.analyzeRoute(path, intersections);
                return path;
            }

            //looks at neighbors and gets f scores
            for (Road road : myMapGraph.getNeighbors(current.intersection)) {

                //skip, can't go this way
                if (road.isBlocked()) {
                    continue;
                }

                //setup for next loop
                Intersection next = road.getOtherEnd(current.intersection);
                //tentative g score
                double tentGScore = gScore.getOrDefault(current.intersection, Double.MAX_VALUE)
                        + road.getTravelTimeHours();

                //if the next intersection has a higher g score
                if (tentGScore < gScore.getOrDefault(next, Double.MAX_VALUE)) {
                    //update cameFrom HashMap for tracking path
                    //next came from current.intersection
                    cameFrom.put(next, current.intersection);
                    //put new higher gScore into HashMap for next intersection
                    gScore.put(next, tentGScore);
                    //add next as a new Node to be explored
                    toExplore.add(new Node((next), tentGScore + estimatedTime(next, theEnd)));
                    //this is for walkBack, makes it easier to track what Road was taken at an Intersection
                    roadTaken.put(next, road);
                }
            }
        }
        //returns empty list in case there is no path
        return Collections.emptyList();
    }

    //this will calculate from start to end the linear distance
    private double estimatedTime(final Intersection theStart, final Intersection theEnd) {

        //looked up haversine formula for calculating this
        final double R = 3958.8;
        double lat1 = Math.toRadians(theStart.getX());
        double lat2 = Math.toRadians(theEnd.getX());
        double dLat = Math.toRadians(theStart.getX() - theEnd.getX());
        double dLon = Math.toRadians(theStart.getY() - theEnd.getY());

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2)
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double miles = R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return miles / 60.0;
    }

    //method for walking back and making the path
//    private List<Road> walkBack(final HashMap<Intersection, Intersection> cameFrom,
//                                final HashMap<Intersection, Road> roadTaken, final Intersection theEnd) {
//
//        //pointer
//        Intersection current = theEnd;
//        //stores the path
//        LinkedList<Road> path = new LinkedList<>();
//
//        //while roadTaken has the current Intersection in it
//        while (roadTaken.containsKey(current)) {
//            //add intersection to front of list
//            path.addFirst(roadTaken.get(current));
//            //walk backwards to next intersection
//            current = cameFrom.get(current);
//        }
//
//        // DEBUG CHECK
//        for (int i = 0; i < path.size() - 1; i++) {
//
//            Road r1 = path.get(i);
//            Road r2 = path.get(i + 1);
//
//            if (!r1.getEnd().equals(r2.getStart())) {
//
//                System.out.println("BROKEN PATH!");
//                System.out.println(r1);
//                System.out.println(r2);
//            }
//        }
//        return path;
//    }
    private List<Road> walkBack(
            final HashMap<Intersection, Intersection> cameFrom,
            final HashMap<Intersection, Road> roadTaken,
            final Intersection theEnd) {

        Intersection current = theEnd;

        LinkedList<Road> path = new LinkedList<>();

        while (roadTaken.containsKey(current)) {

            Road road = roadTaken.get(current);

            // Make sure road direction matches traversal direction
            if (!road.getEnd().equals(current)) {

                road = new Road(
                        road.getEnd(),
                        road.getStart(),
                        road.getDistanceInMiles(),
                        road.getSpeedLimit()
                );
            }

            path.addFirst(road);

            current = cameFrom.get(current);
        }

        return path;
    }

    //for algorithm
    //intersection and f score for each
    private static class Node {
        Intersection intersection;
        //total
        double f;

        Node(Intersection theIntersection, double theF) {
            intersection = theIntersection;
            f = theF;
        }
    }

    private List<GeoPosition> convertPathToGeoPositions(final List<Road> thePath) {
        List<GeoPosition> positions = new ArrayList<>();

//        positions.add(myStartPoint);

        if (thePath.isEmpty()) {
            return positions;
        }

        positions.add(myStartPoint);

        Intersection current = myMapGraph.getNearestIntersection(myStartPoint.getLatitude(), myStartPoint.getLongitude());

        for (Road road : thePath) {
            Intersection next = road.getOtherEnd(current);
            positions.add(new GeoPosition(
                    next.getX(),
                    next.getY()
            ));
            current = next;
        }

//        // Add the final endpoint
//        if (!thePath.isEmpty()) {
//            Road last = thePath.get(thePath.size() - 1);
//            positions.add(new GeoPosition(
//                    last.getEnd().getX(),
//                    last.getEnd().getY()
//            ));
//        }

        positions.add(myEndPoint);

        return positions;
    }

    public List<GeoPosition> getCalculatedRoute() {
        return myCalculatedRoute;
    }

    public SafetyChecker getSafetyChecker() {
        return mySafetyChecker;
    }
}