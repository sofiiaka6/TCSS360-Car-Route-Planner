package model;

public enum TurnSharpness {

    STRAIGHT(0.0),
    GENTLE(0.1),
    SHARP(0.15),
    HAIRPIN(0.2);

    private final double myRiskFactor;

    TurnSharpness(final double myRiskFactor) {
        this.myRiskFactor = myRiskFactor;
    }

    public double getRiskFactor() {
        return myRiskFactor;
    }

}
