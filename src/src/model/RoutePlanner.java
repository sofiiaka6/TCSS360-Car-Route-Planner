package model;

import model.model.AbstractModel;
import org.jxmapviewer.viewer.GeoPosition;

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

    public RoutePlanner(MapGraph myMapGraph) {
        this.myMapGraph = myMapGraph;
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
        myChanges.firePropertyChange("routeUpdated", null, null);
    }

    public GeoPosition getMyStartPoint() {
        return myStartPoint;
    }

    public GeoPosition getMyEndPoint() {
        return myEndPoint;
    }

    public boolean routeSelected() {
        return myStartPoint != null && myEndPoint != null;
    }

    public void calculateRoute() {
        if (routeSelected()) {
            System.out.println("Calculating route...");
            final GeoPosition oldStartPoint = myStartPoint;
            myChanges.firePropertyChange("routeStart", oldStartPoint, myStartPoint);
            final GeoPosition oldEndPoint = myEndPoint;
            myChanges.firePropertyChange("routeEnd", oldEndPoint, myEndPoint);

            //algorithm
        }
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

        //set start g to 0.0
        gScore.put(theStart, 0.0);
        //add start to PQ - algorithm starts at the beginning and looks at adjacent nodes to see what has the best score
        toExplore.add(new Node((theStart), estimatedTime(theStart, theEnd)));


        /* algorithm */
        while (!toExplore.isEmpty()) {
            //pop the fastest node off (first case would be start)
            Node current = toExplore.poll();

            if (current.intersection.equals(theEnd)) {
                //return path
                return null;
            }

            //looks at neighbors and gets f scores
            for (Road road : myMapGraph.getNeighbors(current.intersection)) {

                //skip, can't go this way
                if (road.isBlocked()) {
                    continue;
                }

                //setup for next loop
                Intersection next = road.getOtherEnd(current.intersection);
                double tentGScore = gScore.getOrDefault(current.intersection, Double.MAX_VALUE)
                        + road.getTravelTimeHours();

                //todo compare current gscore to other paths to see if we need to change
            }
        }

        return null;
    }

    //todo
    //this will calculate from start to end the linear distance
    public double estimatedTime(final Intersection theStart, final Intersection theEnd) {
        return 0.0;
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
}
