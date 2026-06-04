package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestTemplate;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SafetyCheckerTest {

    private Road r1;
    private Road r2;
    private Road r3;

    private Intersection int1;
    private Intersection int2;
    private Intersection int3;

    private List<Road> roads;
    private List<Intersection> intersections;
    private List<Road> plannedRoads;

    private SafetyChecker sc;
    private MapGraph graph;


    @BeforeEach
    void setUp() {

        sc = new SafetyChecker(graph = new MapGraph());
        plannedRoads = new ArrayList<>();
        roads = new ArrayList<>();
        intersections = new ArrayList<>();

        int1 = new Intersection("1", 2, 2, "1");
        int2 = new Intersection("2", 2, 3, "2");
        int3 = new Intersection("3", 3, 4, "3");

        r1 = new Road(int1, int2, 1, 30);
        r2 = new Road(int2, int3, 1, 30);
        r3 = new Road(int3, null, 1, 30);

        roads.add(r1);
        roads.add(r2);
        roads.add(r3);

        intersections.add(int1);
        intersections.add(int2);
        intersections.add(int3);

        plannedRoads.addAll(roads);

    }

    @Test
    void checkNoHazards() {

        sc.analyzeRoute(roads, intersections);

        List<String> hazards = sc.getHazards();

        assertEquals(0, hazards.size());

    }

    //(final List<Road> theRoads, final List<Intersection> theIntersections
    @Test
    void checkBlockedRoad() {

        r1.setBlocked(true);

        sc.analyzeRoute(roads, intersections);

        List<String> hazards = sc.getHazards();

        assertEquals("Route has blocked roads.", hazards.get(0));

    }

    @Test
    void checkBlockedIntersection() {

        int1.setBlocked(true);

        sc.analyzeRoute(roads, intersections);
        List<String> hazards = sc.getHazards();

        assertEquals("Route has blocked intersections.", hazards.get(0));

    }

    @Test
    void checkSharpHairpinTurns() {

        Intersection intersection1 = new Intersection("1", 0, 0, "1");
        Intersection intersection2 = new Intersection("2", 1, 0, "2");
        Intersection intersection3 = new Intersection("3", 0, 0, "3");

        Road road1 = new Road(intersection1, intersection2, 1, 30);
        Road road2 = new Road(intersection2, intersection3, 1, 30);

        List<Road> roads = new ArrayList<>();
        roads.add(road1);
        roads.add(road2);

        List<Intersection> ints = new ArrayList<>();
        ints.add(intersection1);
        ints.add(intersection2);
        ints.add(intersection3);

        sc.analyzeRoute(roads, ints);
        List<String> hazards = sc.getHazards();

        assertEquals("Route contains sharp or hairpin turns.", hazards.get(0));

    }

    @Test
    void checkHighOverallRisk() {

        r1.setCondition(Environment.ICY);
        r2.setCondition(Environment.ICY);
        r3.setCondition(Environment.ICY);

        sc.analyzeRoute(roads, intersections);
        List<String> hazards = sc.getHazards();

        assertEquals("Route has high overall risk.", hazards.get(0));

    }

    @Test
    void getTotalRiskFactor() {

        r1.setCondition(Environment.ICY);
        r2.setCondition(Environment.ICY);
        r3.setCondition(Environment.ICY);

        sc.analyzeRoute(roads, intersections);

        //int2 to int3 has a gentle turn
        assertEquals(3.1, sc.getTotalRiskFactor());

    }

    @Test
    void getAverageRiskFactor() {

        r1.setCondition(Environment.ICY);
        r2.setCondition(Environment.ICY);
        r3.setCondition(Environment.HEAVY_SNOW);
        r1.setTrafficDensity(0.1);

        sc.analyzeRoute(roads, intersections);

        assertEquals(1, sc.getAverageRiskFactor());

    }

    @Test
    void routeIsSafe() {

        sc.analyzeRoute(roads, intersections);

        assertEquals(true, sc.isRouteSafe());

    }

    @Test
    void routeIsNotSafe() {

        r1.setCondition(Environment.HEAVY_SNOW);
        r2.setCondition(Environment.HEAVY_SNOW);
        r3.setCondition(Environment.HEAVY_SNOW);

        sc.analyzeRoute(roads, intersections);

        assertEquals(false, sc.isRouteSafe());

    }

    @Test
    void suggestAlternativeNoRoutePlanner() {

        sc.analyzeRoute(roads, intersections);
        List<Road> alt = sc.suggestAlternative();

        assertTrue(alt.isEmpty());

    }

    @Test
    void suggestAlternativeEmptyRoads() {

        sc.setRoutePlanner(new RoutePlanner(graph));
        List<Road> alt = sc.suggestAlternative();

        assertTrue(alt.isEmpty());

    }

    @Test
    void suggestAlternativeNoHighRiskRoads() {

        sc.setRoutePlanner(new RoutePlanner(graph));
        sc.analyzeRoute(roads, intersections);

        List<Road> alt = sc.suggestAlternative();

        assertTrue(alt.isEmpty());

    }

    @Test
    void getPlannedRoads() {

        sc.analyzeRoute(roads, intersections);
        assertEquals(roads, sc.getPlannedRoads());

    }

    @Test
    void suggestAlternative() {

        //int2 to int3 will be blocked

        Intersection int4 = new Intersection("4", 3, 3, "4");

        Road road12 = new Road(int1, int2, 1, 30);
        Road road23 = new Road(int2, int3, 1, 30);
        Road road14 = new Road(int1, int4, 1, 30);
        Road road43 = new Road(int4, int3, 1, 30);

        MapGraph testGraph = new MapGraph();

        testGraph.addIntersection(int1);
        testGraph.addIntersection(int2);
        testGraph.addIntersection(int3);
        testGraph.addIntersection(int4);

        testGraph.addRoad(road12);
        testGraph.addRoad(road23);
        testGraph.addRoad(road14);
        testGraph.addRoad(road43);

        SafetyChecker altSc = new SafetyChecker(testGraph);
        altSc.setRoutePlanner(new RoutePlanner(testGraph));

        road23.setBlocked(true);
        altSc.analyzeRoute(List.of(road12, road23), List.of(int1, int2, int3));
        List<Road> alt = altSc.suggestAlternative();

        assertFalse(alt.isEmpty());
        assertFalse(alt.contains(road23));

    }

    @Test
    void classifyTurnStraight() {

        Intersection intersection1 = new Intersection("1", 0, 0, "1");
        Intersection intersection2 = new Intersection("2", 1, 0, "2");
        Intersection intersection3 = new Intersection("3", 3, 0, "3");

        assertEquals(TurnSharpness.STRAIGHT, sc.classifyTurn(intersection1, intersection2, intersection3));

    }

    @Test
    void classifyTurnGentle() {

        Intersection intersection1 = new  Intersection("1", 0, 0, "1");
        Intersection intersection2 = new Intersection("2", 1, 1, "2");
        Intersection intersection3 = new Intersection("3", 2, 0, "3");

        assertEquals(TurnSharpness.GENTLE, sc.classifyTurn(intersection1, intersection2, intersection3));

    }

    @Test
    void classifyTurnSharp() {

        Intersection intersection1 = new  Intersection("1", 0, 0, "1");
        Intersection intersection2 = new Intersection("2", 2, 1, "2");
        Intersection intersection3 = new Intersection("3", 1, 0, "3");

        assertEquals(TurnSharpness.SHARP, sc.classifyTurn(intersection1, intersection2, intersection3));

    }

    @Test
    void classifyTurnHairpin() {

        Intersection intersection1 = new  Intersection("1", 0, 0, "1");
        Intersection intersection2 = new Intersection("2", 3, 1, "2");
        Intersection intersection3 = new Intersection("3", 1, 0, "3");

        assertEquals(TurnSharpness.HAIRPIN, sc.classifyTurn(intersection1, intersection2, intersection3));

    }

    @Test
    void highRiskCombinationTrue() {

        r1.setCondition(Environment.HEAVY_SNOW);
        r1.setTrafficDensity(0.7);

        sc.analyzeRoute(roads, intersections);
        assertTrue(sc.hasHighRiskCombination());

    }

    @Test
    void highRiskCombinationFalse() {

        sc.analyzeRoute(roads, intersections);
        assertFalse(sc.hasHighRiskCombination());

    }
}