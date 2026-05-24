package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoadTest {

    private Intersection int1;
    private Intersection int2;

    private Road r1;
    private Road r2;

    @BeforeEach
    void setUp() {

        int1 = new Intersection("1", 1.0, 1.0, "1");
        int2 = new Intersection("2", 2.0, 1.0, "2");

        //int1 -r1- int2

        r1 = new Road(int1, int2, 60, 60);
        r2 = new Road(int2, null, 2, 30);

    }

    @Test
    void getStart() {

        assertEquals(int1, r1.getStart());
        assertEquals(int2, r2.getStart());

    }

    @Test
    void getEnd() {

        assertEquals(int2, r1.getEnd());
        assertNull(r2.getEnd());

    }

    @Test
    void getOtherEnd() {
    }

    @Test
    void getDistanceInMiles() {

        assertEquals(60.0, r1.getDistanceInMiles());
        assertEquals(2.0, r2.getDistanceInMiles());

    }

    @Test
    void getSpeedLimit() {

        assertEquals(60, r1.getSpeedLimit());
        assertEquals(30, r2.getSpeedLimit());

    }

    @Test
    void getCondition() {

        //default should be clear
        assertEquals(Environment.CLEAR, r1.getCondition());

        r1.setCondition(Environment.DENSE_FOG);
        assertEquals(Environment.DENSE_FOG, r1.getCondition());
    }


    @Test
    void isBlocked() {

        assertFalse(r1.isBlocked());

        r1.setBlocked(true);
        assertTrue(r1.isBlocked());
    }

    @Test
    void getTrafficDensity() {

        //default is 0.0
        assertEquals(0.0, r1.getTrafficDensity());

        r1.setTrafficDensity(1.0);
        assertEquals(1.0, r1.getTrafficDensity());
    }

    @Test
    void getEffectiveSpeed() {

        assertEquals(60, r1.getEffectiveSpeed());

    }

    @Test
    void getTravelTimeHours() {

        assertEquals(1, r1.getTravelTimeHours());
    }

    @Test
    void getCombinedRiskFactor() {

        r1.setCondition(Environment.DENSE_FOG);
        r1.setTrafficDensity(1.0);

        assertEquals(1.7, r1.getCombinedRiskFactor());
    }

    @Test
    void testToString() {

        assertEquals("1 → 2 (60.00 mi, 60 mph, CLEAR)", r1.toString());

    }
}