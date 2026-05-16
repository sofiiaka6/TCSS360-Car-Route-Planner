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
    private String myTimeStamp;

    public RouteRecord(int theId, String theStartLabel, String theEndLabel, double theDistance, double theDuration,
                       List<String> theHazards, String theTimeStamp ) {
        this.myID = theId;
        this.myStartLabel = theStartLabel;
        this.myEndLabel = theEndLabel;
        this.myDistance = theDistance;
        this.myDuration = theDuration;
        this.myHazards = theHazards;
        this.myTimeStamp = theTimeStamp;
    }

    public int getMyID() {
        return myID;
    }

    public void setMyID(int theID) {
        this.myID = theID;
    }

    public String getMyStartLabel() {
        return myStartLabel;
    }

    public void setMyStartLabel(String theStartLabel) {
        this.myStartLabel = theStartLabel;
    }

    public String getMyEndLabel() {
        return myEndLabel;
    }

    public void setMyEndLabel(String theEndLabel) {
        this.myEndLabel = theEndLabel;
    }

    public double getMyDistance() {
        return myDistance;
    }

    public void setMyDistance(double theDistance) {
        this.myDistance = theDistance;
    }

    public double getMyDuration() {
        return myDuration;
    }

    public void setMyDuration(double theDuration) {
        this.myDuration = theDuration;
    }

    public List<String> getMyHazards() {
        return myHazards;
    }

    public void setMyHazards(List<String> theHazards) {
        this.myHazards = theHazards;
    }

    public String getMyTimeStamp() {
        return myTimeStamp;
    }

    public void setMyTimeStamp(String theTimeStamp) {
        this.myTimeStamp = theTimeStamp;
    }
}
