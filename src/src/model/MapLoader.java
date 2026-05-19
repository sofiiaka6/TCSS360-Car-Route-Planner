package model;

import org.w3c.dom.*;
import model.Intersection;
import model.Road;

import javax.xml.parsers.*;
import java.io.*;
import java.util.*;

public class MapLoader {

    // Load from the .osm file that is located in resources
    public static void loadFromFile(MapGraph theGraph, String theFilename) throws Exception {
        InputStream fileStream = MapLoader.class
                .getClassLoader()
                .getResourceAsStream(theFilename);

        if (fileStream == null) {
            throw new FileNotFoundException("Could not find: " + theFilename);
        }

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(fileStream);
        doc.getDocumentElement().normalize();

        // First pass — collect all nodes (intersections)
        Map<String, Intersection> nodeMap = new HashMap<>();
        NodeList nodes = doc.getElementsByTagName("node");

        for (int i = 0; i < nodes.getLength(); i++) {
            Element element = (Element) nodes.item(i);
            String id = element.getAttribute("id");
            double latitude = Double.parseDouble(element.getAttribute("lat"));
            double longitude = Double.parseDouble(element.getAttribute("lon"));

            // Check if this node has a name tag
            String label = getTag(element, "name");
            if (label == null) label = id; // use id as label if no name

            Intersection intersection = new Intersection(id, latitude, longitude, label);

//            // Check if it's a traffic signal (might be useful info for safety later)
//            String highway = getTag(element, "highway");
//            if ("traffic_signals".equals(highway)) {
//                // come up with smth
//            }

            nodeMap.put(id, intersection);
        }

        // Second pass — build roads from ways
        Set<String> roadNodeIds = new HashSet<>();
        List<Road> pendingRoads = new ArrayList<>();

        NodeList roadWays = doc.getElementsByTagName("way");

        for (int i = 0; i < roadWays.getLength(); i++) {
            Element way = (Element) roadWays.item(i);

            // Only care about roads, not buildings/parks/etc
            String roadType = getTag(way, "highway");
            if (roadType == null) continue; // skip non-roads

            // Get speed limit if available, default based on road type
            int speedLimit = getDefaultSpeed(roadType);
            String listedSpeed = getTag(way, "maxspeed");
            if (listedSpeed != null) {
                try {
                    speedLimit = Integer.parseInt(listedSpeed.replaceAll("[^0-9]", ""));
                } catch (Exception ignored) {}
            }

            // Check if it's a one-way road
            boolean isOneWay = "yes".equals(getTag(way, "oneway"));

            // Get the sequence of node refs
            NodeList roadPoints = way.getElementsByTagName("nd");
            List<String> intersectionIds = new ArrayList<>();
            for (int j = 0; j < roadPoints.getLength(); j++) {
                Element point = (Element) roadPoints.item(j);
                // "ref" is the ID of the intersection this point connects to
                intersectionIds.add(point.getAttribute("ref"));
            }

            // Create roads between consecutive nodes
            for (int j = 0; j < intersectionIds.size() - 1; j++) {
                String startId = intersectionIds.get(j);
                String endId = intersectionIds.get(j + 1);
                Intersection startPoint = nodeMap.get(startId);
                Intersection endPoint = nodeMap.get(endId);

                if (startPoint == null || endPoint == null) continue;

                roadNodeIds.add(startId);
                roadNodeIds.add(endId);

                double distanceInMiles = calculateDistanceMiles(
                        startPoint.getX(), startPoint.getY(),
                        endPoint.getX(),   endPoint.getY()
                );

                pendingRoads.add(new Road(startPoint, endPoint, distanceInMiles, speedLimit));
                if (!isOneWay) {
                    // add reverse direction too for two-way roads
                    pendingRoads.add(new Road(endPoint, startPoint, distanceInMiles, speedLimit));
                }
            }
        }

        for (String id :roadNodeIds) {
            theGraph.addIntersection(nodeMap.get(id));
        }

        for (Road road : pendingRoads) {
            theGraph.addRoad(road);
        }

        System.out.println("Loaded " + roadNodeIds.size() + " road intersections from " + theFilename);
    }

    // Helper — get a tag value from an OpenSourceMap element
    private static String getTag(Element theElement, String theKey) {
        NodeList tags = theElement.getElementsByTagName("tag");
        for (int i = 0; i < tags.getLength(); i++) {
            Element tag = (Element) tags.item(i);
            if (theKey.equals(tag.getAttribute("k"))) { // k is a key
                return tag.getAttribute("v"); // "v" is the value for that key
            }
        }
        return null;
    }

    // Speed defaults by road type
    private static int getDefaultSpeed(String theRoadType) {
        switch (theRoadType) {
            case "trunk":        return 65;
            case "primary":      return 45;
            case "secondary":    return 35;
            case "residential":  return 25;
            case "service":      return 15;
            default:             return 30;
        }
    }

    // Distance between two lat/lon points in miles
    private static double calculateDistanceMiles(double theStartLatitude, double theStartLongitude,
                                                 double theEndLatitude, double theEndLongitude) {
        final int EARTH_RADIUS_KM = 6371;
        final double KM_TO_MILES  = 0.621371;

        double latDifference = Math.toRadians(theEndLatitude  - theStartLatitude);
        double lonDifference = Math.toRadians(theEndLongitude - theStartLongitude);

        double a = Math.sin(latDifference / 2) * Math.sin(latDifference / 2) +
                Math.cos(Math.toRadians(theStartLatitude)) * Math.cos(Math.toRadians(theEndLatitude)) *
                        Math.sin(lonDifference / 2) * Math.sin(lonDifference / 2);

        double distanceKm = EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return distanceKm * KM_TO_MILES;
    }

////    // Distance between two lat/lon points in km
////    private static double calculateDistanceKm(double theLat1, double theLon1,
////                                                 double theLat2, double theLon2) {
////        final int EARTH_RADIUS_KM = 6371;
////        double dLat = Math.toRadians(theLat2 - theLat1);
////        double dLon = Math.toRadians(theLon2 - theLon1);
////        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
////                Math.cos(Math.toRadians(theLat1)) *
////                        Math.cos(Math.toRadians(theLat2)) *
////                        Math.sin(dLon/2) * Math.sin(dLon/2);
////        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
////    }
}