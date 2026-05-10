package model;
import com.graphhopper.util.PointList;

public class RoutePlanner {

import org.jxmapviewer.viewer.GeoPosition;

import java.beans.PropertyChangeSupport;

// CONNECT TO ROUTEPAINTER
//USES ALGORITHM
public class RoutePlanner extends AbstractModel{
    private GeoPosition myStartPoint;
    private GeoPosition myEndPoint;

    //algorithm will consider:
    //-risk factor (Environment and TurnSharpness)
    //-number of blocked roads
    //-distance
    //-time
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
}
