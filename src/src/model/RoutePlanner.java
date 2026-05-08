package model;
import com.graphhopper.util.PointList;

public class RoutePlanner {


    private double myDistance;
    private String myTurnDescription;
    private PointList myPoint;


    //algorithm will consider:
    //-risk factor (Environment and TurnSharpness)
    //-number of blocked roads
    //-distance
    //-time


    public RoutePlanner(double myDistance, String myTurnDescription, PointList myPoint) {
        this.myDistance = myDistance;
        this.myTurnDescription = myTurnDescription;
        this.myPoint = myPoint;
    }

    public PointList getMyPoint() {
        return myPoint;
    }


    public void setMyPoint(PointList myPoint) {
        this.myPoint = myPoint;
    }

    public String getMyTurnDescription() {
        return myTurnDescription;
    }

    public void setMyTurnDescription(String myTurnDescription) {
        this.myTurnDescription = myTurnDescription;
    }

    public double getMyDistance() {
        return myDistance;
    }

    public void setMyDistance(double myDistance) {
        this.myDistance = myDistance;
    }
}
