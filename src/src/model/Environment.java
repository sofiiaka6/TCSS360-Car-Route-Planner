package model;

public enum Environment {

    CLEAR(0.0),       //RF 0
    LIGHT_RAIN(0.2),  //RF 0.2
    LIGHT_FOG(0.3),   //RF 0.3
    LIGHT_SNOW(0.3),  //RF 0.3
    HEAVY_RAIN(0.6),  //RF 0.6
    DENSE_FOG(0.7),   //RF 0.7
    HEAVY_SNOW(0.8),  //RF 0.8
    ICY(1);           //RF 1

    private final double myRiskFactor;

    Environment(final double theRiskFactor) {
        this.myRiskFactor = theRiskFactor;
    }

    public double getRiskFactor() {
        return myRiskFactor;
    }
}
