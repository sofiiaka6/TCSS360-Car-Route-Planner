package model;

public enum TurnSharpness {

    STRAIGHT(0.0),
    GENTLE(1.0),
    SHARP(1.5),
    HAIRPIN(2.0);

    private final double myRiskFactor;

    TurnSharpness(double myRiskFactor) {
        this.myRiskFactor = myRiskFactor;
    }

    public double getRiskFactor() {
        return myRiskFactor;
    }

}
