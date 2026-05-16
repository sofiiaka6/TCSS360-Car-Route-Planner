package view;
import model.AbstractModel;
import model.MapGraph;
import org.jxmapviewer.viewer.GeoPosition;


// CONNECT TO ROUTEPAINTER
//USES ALGORITHM
public class RoutePlanner extends AbstractModel {

    private GeoPosition myStartPoint;
    private GeoPosition myEndPoint;
    private final MapGraph myGraph;

    public RoutePlanner(final MapGraph theGraph) {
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
            System.out.println("Calculating route from " + myStartPoint + " to " + myEndPoint + " across " + myGraph.getIntersections().size() + " intersections");
        //algorithm


            myChanges.firePropertyChange("routeCalculated", null, null);
        }



    public GeoPosition getMyStartPoint() {
        return myStartPoint;
    }

    public GeoPosition getMyEndPoint() {
        return myEndPoint;
    }
}



