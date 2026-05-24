package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;


class DatabaseManagerTest {

    private DatabaseManager dbm;
    private Connection conn;

    @BeforeEach
    void setUp() throws SQLException {

        //database info doesn't need to persist so just putting it in memory
        dbm = new DatabaseManager("jdbc:sqlite::memory:");
        conn = dbm.getConnection();

    }

    //also tests loadAllRoutes
    @Test
    void saveRoute() throws SQLException {

        dbm.saveRoute(new RouteRecord(1, "1", "2", 1.0, 1.0, List.of()));
        dbm.saveRoute(new RouteRecord(2, "2", "3", 1.0, 1.0, List.of()));

        List<RouteRecord> routes = dbm.loadAllRoutes();

        assertEquals(2, routes.size());
        assertEquals("1", routes.get(0).getMyStartLabel());
        assertEquals("2", routes.get(1).getMyStartLabel());

    }


    @Test
    void getHazardsByRouteId() {
    }

    @Test
    void compareRouteTimes() {
    }
}