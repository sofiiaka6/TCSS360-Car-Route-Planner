package model;

public class RouteRecord {

    //each table will have this for the schema
    private int myID;
    private String myStartLabel;
    private String myEndLabel;
    private String myDistance;
    private double myDuration;
    private double myHazards;
    private String myTimeStamp;

    public RouteRecord(int theId, String theStartLabel, String theEndLabel, String theDistance, double theDuration,
                       double theHazards, String theTimeStamp ) {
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

    public String getMyDistance() {
        return myDistance;
    }

    public void setMyDistance(String theDistance) {
        this.myDistance = theDistance;
    }

    public double getMyDuration() {
        return myDuration;
    }

    public void setMyDuration(double theDuration) {
        this.myDuration = theDuration;
    }

    public double getMyHazards() {
        return myHazards;
    }

    public void setMyHazards(double theHazards) {
        this.myHazards = theHazards;
    }

    public String getMyTimeStamp() {
        return myTimeStamp;
    }

    public void setMyTimeStamp(String theTimeStamp) {
        this.myTimeStamp = theTimeStamp;
    }
}
