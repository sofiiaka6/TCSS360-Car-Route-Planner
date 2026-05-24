package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RouteRecordTest {

    RouteRecord routeRecord;
    List<String> hazards;

    @BeforeEach
    void setUp() {
        hazards = List.of("Route has blocked roads.", "Route has blocked intersections.");
        routeRecord = new RouteRecord(1, "1", "2", 2.5, 1.0, hazards);
    }

    @Test
    void getMyID() {
        assertEquals(1, routeRecord.getMyID());
    }

    @Test
    void getMyStartLabel() {
        assertEquals("1", routeRecord.getMyStartLabel());
    }

    @Test
    void getMyEndLabel() {
        assertEquals("2", routeRecord.getMyEndLabel());
    }

    @Test
    void getMyDistance() {
        assertEquals(2.5, routeRecord.getMyDistance());
    }

    @Test
    void getMyDuration() {
        assertEquals(1.0, routeRecord.getMyDuration());
    }

    @Test
    void getMyHazards() {
        assertEquals(hazards, routeRecord.getMyHazards());
    }

}