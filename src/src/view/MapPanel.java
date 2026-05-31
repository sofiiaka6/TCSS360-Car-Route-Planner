package view;

import javax.swing.SwingUtilities;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.viewer.*;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.painter.CompoundPainter;

import javax.swing.*;
import javax.swing.event.MouseInputListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

import org.jxmapviewer.input.ZoomMouseWheelListenerCenter;

public class MapPanel extends JPanel {

    private JXMapViewer myMapViewer;
    private RoutePainter myRoutePainter;
    private ObstaclePainter myObstaclePainter;
    private RouteInfoPainter myRouteInfoPainter;

    //takes an input and does something but returns nothing
    private Consumer<GeoPosition> myMapClickListener;
    private WaypointPainter<DefaultWaypoint> myWaypointPainter = new WaypointPainter<>();
    private Set<DefaultWaypoint> myWaypoints = new HashSet<>();


    private GeoPosition myStartPoint;
    private GeoPosition myEndPoint;

    public MapPanel() {

        setLayout(new BorderLayout());
        myMapViewer = new JXMapViewer();


        // OpenStreetMap tiles
        TileFactoryInfo info = new OSMTileFactoryInfo("OpenStreetMap",
                "https://tile.openstreetmap.org");

        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        myMapViewer.setTileFactory(tileFactory);
        //copy coordinates from openstreetmap City:Tacoma

        GeoPosition tacoma = new GeoPosition(47.24947, -122.45750);


        setLayout(new BorderLayout());
        add(myMapViewer, BorderLayout.CENTER);

        //can adjust the map's zoom based on how big of an area we want to cover

        myMapViewer.setAddressLocation(tacoma);
        myMapViewer.setZoom(5);
        myMapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCenter(myMapViewer));


        MouseInputListener panListener = new PanMouseInputListener(myMapViewer);
        myMapViewer.addMouseListener(panListener);
        myMapViewer.addMouseMotionListener(panListener);


        myMapViewer.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (SwingUtilities.isLeftMouseButton(e)
                        && e.getClickCount() == 1) {

                    GeoPosition clickedPosition =
                            myMapViewer.convertPointToGeoPosition(e.getPoint());

                    System.out.println("Latitude: "
                            + clickedPosition.getLatitude());

                    System.out.println("Longitude: "
                            + clickedPosition.getLongitude());

                    if (myMapClickListener != null) {
                        myMapClickListener.accept(clickedPosition);
                    }
                }
            }
        });
    }

    public void setWaypoints(final GeoPosition theStart, final  GeoPosition theEnd) {
        myStartPoint = theStart;
        myEndPoint = theEnd;

        myWaypoints.clear();

        if (theStart != null) {
            myWaypoints.add(new DefaultWaypoint(theStart));
        }
        if (theEnd != null) {
            myWaypoints.add(new DefaultWaypoint(theEnd));
        }

        myWaypointPainter.setWaypoints(myWaypoints);
        updatePainters();
        myMapViewer.repaint();

    }

    public void clearAll() {
        myRoutePainter = null;
        myRouteInfoPainter = null;
        myStartPoint = null;
        myEndPoint = null;

        myWaypoints.clear();
        myWaypointPainter.setWaypoints(myWaypoints);
        updatePainters();
        myMapViewer.repaint();

    }

    // Sets the route line painter and redraws
    public void setRoutePainter(final RoutePainter theRoutePainter) {
        myRoutePainter = theRoutePainter;
        updatePainters();
    }

    // Combines waypoint pins and route line into one painter
    public void updatePainters() {
        CompoundPainter<JXMapViewer> compound = new CompoundPainter<>();
        compound.addPainter(myWaypointPainter);
        if (myRoutePainter != null) {
            compound.addPainter(myRoutePainter);
        }
        if (myObstaclePainter != null) {
            compound.addPainter(myObstaclePainter);
        }
        if (myRouteInfoPainter != null) {
            compound.addPainter(myRouteInfoPainter);
        }

        myMapViewer.setOverlayPainter(compound);
        myMapViewer.repaint();
    }

    public void setObstaclePainter(final ObstaclePainter thePainter) {
        myObstaclePainter = thePainter;
        updatePainters();
    }

    public JXMapViewer getMapViewer() {
        return myMapViewer;
    }

    public void setMyMapClickListener ( final Consumer<GeoPosition> theListener){
        myMapClickListener = theListener;
    }

    public void setRouteInfoPainter(final RouteInfoPainter thePainter) {
        myRouteInfoPainter = thePainter;
        updatePainters();
    }



//        private GeoPosition viewportPixelToGeo(final Point thePoint) {
//
//        Rectangle viewport = new Rectangle(thePoint);
//
//        if (viewport == null) {
//            return null;
//        }
//
//            // Absolute pixel position in the full tile map
//            int absX = viewport.x + thePoint.x;
//            int absY = viewport.y + thePoint.y;
//
//            TileFactory tf = myMapViewer.getTileFactory();
//            TileFactoryInfo tfi = tf.getInfo();
//            int zoom = myMapViewer.getZoom();
//            int zoomLevel = tfi.getMaximumZoomLevel() - zoom;
//
//            // Total map size in pixels at this zoom level
//            int mapSize = tfi.getMapWidthInTilesAtZoom(zoomLevel) * tfi.getTileSize(zoomLevel);
//
//            // Web Mercator projection: pixel -> longitude
//            double lon = (absX / (double) mapSize) * 360.0 - 180.0;
//
//            // Web Mercator projection: pixel -> latitude
//            double n = Math.PI - (2.0 * Math.PI * absY) / mapSize;
//            double lat = Math.toDegrees(Math.atan(Math.sinh(n)));
//
//            return new GeoPosition(lat, lon);
//        }

//    }


}




//removed dragging the mouse and moving to a different part of the map for simplicity
//        MouseInputListener mouse =  new PanMouseInputListener(myMapViewer);
//        myMapViewer.addMouseListener(mouse);
//        //drag the mouse so we move around the map
//        myMapViewer.addMouseMotionListener(mouse);
//removes zooming in on the map
//       myMapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCenter(myMapViewer));