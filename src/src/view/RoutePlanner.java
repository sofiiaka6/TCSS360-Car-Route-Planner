package view;
import model.AbstractModel;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.GeoPosition;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// CONNECT TO ROUTEPAINTER
//USES ALGORITHM
public class RoutePlanner extends AbstractModel {


    private GeoPosition myStartPoint;
    private GeoPosition myEndPoint;
    private final view.MapGraph myGraph;
    private List<GeoPosition> myCalculatedRoute = new ArrayList<>();


    public RoutePlanner(final view.MapGraph theGraph) {
       myGraph = theGraph;
    }

    public void addPoint(final GeoPosition thePoint) {

        if (myStartPoint == null) {
            myStartPoint = thePoint;
        } else if (myEndPoint == null) {
            myEndPoint = thePoint;
        } else {
            myStartPoint = thePoint;
            myEndPoint = null;
        }
        myChanges.firePropertyChange("routeUpdated", !routeSelected(), routeSelected());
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
            System.out.println("Calculating route from " + myStartPoint + " to "
                    + myEndPoint + " across " + myGraph.getIntersections().size() + " intersections");
        //algorithm

            // just testing the road painting
            myCalculatedRoute = new ArrayList<>();
            myCalculatedRoute.add(myStartPoint);
            myCalculatedRoute.add(myEndPoint);
            //

            myChanges.firePropertyChange("routeCalculated", null, null);
        }

    public List<GeoPosition> getCalculatedRoute() {
        return myCalculatedRoute;
    }

    public GeoPosition getMyStartPoint() {
        return myStartPoint;
    }

    public GeoPosition getMyEndPoint() {
        return myEndPoint;
    }
}



