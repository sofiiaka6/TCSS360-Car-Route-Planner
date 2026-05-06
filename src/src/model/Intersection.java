package model;

public class Intersection {

    private String myId;
    private double myLatitude;
    private double myLongitude;
    private String myLabel;
    private boolean myIsBlocked;

    public Intersection(String theId, double theLatitude,
                        double theLongitude, String theLabel) {
        myId = theId;
        myLatitude = theLatitude;
        myLongitude = theLongitude;
        myLabel = theLabel;
        myIsBlocked = false; // not blocked by default
    }

    public double getX() {
        return myLatitude;
    }
    public double getY() {
        return myLongitude;
    }

    public String getId()    {
        return myId;
    }
    public String getLabel() {
        return myLabel;
    }

    public boolean isBlocked() {
        return myIsBlocked;
    }

    public void setBlocked(boolean theBlocked) {
        myIsBlocked = theBlocked;
    }

    public double[] getPosition() {
        return new double[] {myLatitude, myLongitude};
    }

    @Override
    public String toString() {
        return myLabel + " (" + myId + ")";
    }

    // Needed this because MapGraph uses Intersection as a HashMap key
    @Override
    public boolean equals(Object theOther) {
        if (this == theOther) {
            return true;
        }
        if (!(theOther instanceof Intersection)) {
            return false;
        }
        Intersection other = (Intersection) theOther;
        return myId.equals(other.myId);
    }

    @Override
    public int hashCode() {
        return myId.hashCode();
    }
}