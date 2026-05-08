package model;

public enum Environment {

    CLEAR(0), //RF 0
    RAIN(3), //RF 3
    FOG(4), //RF 4
    SNOW(6), //RF 6
    ICY(10); //RF 10

    private final double myRiskFactor;

    Environment(double myRiskFactor) {
        this.myRiskFactor = myRiskFactor;
    }

    public double getRiskFactor() {
        return myRiskFactor;
    }
}
