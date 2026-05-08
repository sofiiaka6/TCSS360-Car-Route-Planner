package model;

import org.jxmapviewer.viewer.GeoPosition;

// CONNECT TO ROUTEPAINTER
//USES ALGORITHM
public class RoutePlanner {
    private GeoPosition myStartPoint;
    private GeoPosition myEndPoint;


    public void addPoint(GeoPosition thePoint) {

        if (myStartPoint == null) {
            myStartPoint = thePoint;
        } else if (myEndPoint == null) {
            myEndPoint = thePoint;
        } else {
            myStartPoint = thePoint;
            myEndPoint = null;

        }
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
        System.out.println("Calculating route...");

        //algorithm
    }

}
