package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EnvironmentTest {

    @Test
    void riskFactor() {

        assertEquals(0.0, Environment.CLEAR.getRiskFactor());
        assertEquals(0.2, Environment.LIGHT_RAIN.getRiskFactor());
        assertEquals(0.3, Environment.LIGHT_FOG.getRiskFactor());
        assertEquals(0.3, Environment.LIGHT_SNOW.getRiskFactor());
        assertEquals(0.6, Environment.HEAVY_RAIN.getRiskFactor());
        assertEquals(0.7, Environment.DENSE_FOG.getRiskFactor());
        assertEquals(0.8, Environment.HEAVY_SNOW.getRiskFactor());
        assertEquals(1.0, Environment.ICY.getRiskFactor());

    }

}