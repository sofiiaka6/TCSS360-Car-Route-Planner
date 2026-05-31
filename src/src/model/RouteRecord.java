package model;

import java.util.List;

public class RouteRecord {

    //each table will have this for the schema
    private int myID;
    private String myStartLabel;
    private String myEndLabel;
    private double myDistance;
    private double myDuration;
    private List<String> myHazards;

    public RouteRecord(final int theId, final String theStartLabel, final String theEndLabel, final double theDistance,
                       final double theDuration, final List<String> theHazards) {

        this.myID = theId;
        this.myStartLabel = theStartLabel;
        this.myEndLabel = theEndLabel;
        this.myDistance = theDistance;
        this.myDuration = theDuration;
        this.myHazards = theHazards;
    }

    public int getMyID() {
        return myID;
    }

    public String getMyStartLabel() {
        return myStartLabel;
    }

    public String getMyEndLabel() {
        return myEndLabel;
    }

    public double getMyDistance() {
        return myDistance;
    }

    public double getMyDuration() {
        return myDuration;
    }

    public List<String> getMyHazards() {
        return myHazards;
    }

}
