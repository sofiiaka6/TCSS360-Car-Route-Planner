package view;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.viewer.*;
import org.jxmapviewer.OSMTileFactoryInfo;

import javax.swing.*;
import javax.swing.event.MouseInputAdapter;
import javax.swing.event.MouseInputListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public class MapPanel extends JPanel {

    private view.PlannerDashboard myPlannerDashboard;
    private JXMapViewer myMapViewer;
     private RoutePainter myRoutePainter;
    //takes an input and does something but returns nothing
    private Consumer<GeoPosition> myMapClickListener;

    public MapPanel(view.PlannerDashboard thePlannerDashboard) {

        myPlannerDashboard = thePlannerDashboard;
        setLayout(new BorderLayout());
        myMapViewer = new JXMapViewer();


        // OpenStreetMap tiles
        TileFactoryInfo info = new OSMTileFactoryInfo("OpenStreetMap",
                "https://tile.openstreetmap.org");

        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        myMapViewer.setTileFactory(tileFactory);
        //copy coordinates from openstreetmap City:Tacoma
        // need to change it so that we can load from a database instead
        GeoPosition tacoma = new GeoPosition(47.24947, -122.45750);


        setLayout(new BorderLayout());
        add(myMapViewer, BorderLayout.CENTER);

        //route painter
        myRoutePainter = new RoutePainter();
        //  myMapViewer.setOverlayPainter(myRoutePainter);


        //can adjust the map's zoom based on how big of an area we want to cover

                myMapViewer.setAddressLocation(tacoma);
                myMapViewer.setZoom(3);

        MouseInputListener panListener = new PanMouseInputListener(myMapViewer);
        myMapViewer.addMouseListener(panListener);
        myMapViewer.addMouseMotionListener(panListener);


        myMapViewer.addMouseListener(new MouseAdapter() {


            private Point myPressPoint;

            @Override
            public void mousePressed(final MouseEvent theEvent) {
                myPressPoint = theEvent.getPoint();
            }

            @Override
            public void mouseReleased(final MouseEvent theEvent) {
                if (myMapClickListener == null || myPressPoint == null) {
                    return;
                }
                // Only fire if the mouse barely moved (not a pan drag)
                double distance = myPressPoint.distance(theEvent.getPoint());
                if (distance < 5) {
                    GeoPosition clicked =
                            viewportPixelToGeo(theEvent.getPoint());

                    if (clicked != null) {
                        myMapClickListener.accept(clicked);
                    }

                }
            }
        });
    }

    public JXMapViewer getMapViewer() {
        return myMapViewer;
    }


        public void setMyMapClickListener ( final Consumer<GeoPosition> theListener){
            myMapClickListener = theListener;
        }


        private GeoPosition viewportPixelToGeo (final Point thePoint) {

        Rectangle viewport = new Rectangle(thePoint);

        if (viewport == null) {
            return null;
        }

            // Absolute pixel position in the full tile map
            int absX = viewport.x + thePoint.x;
            int absY = viewport.y + thePoint.y;

            TileFactory tf = myMapViewer.getTileFactory();
            TileFactoryInfo tfi = tf.getInfo();
            int zoom = myMapViewer.getZoom();
            int zoomLevel = tfi.getMaximumZoomLevel() - zoom;

            // Total map size in pixels at this zoom level
            int mapSize = tfi.getMapWidthInTilesAtZoom(zoomLevel) * tfi.getTileSize(zoomLevel);

            // Web Mercator projection: pixel -> longitude
            double lon = (absX / (double) mapSize) * 360.0 - 180.0;

            // Web Mercator projection: pixel -> latitude
            double n = Math.PI - (2.0 * Math.PI * absY) / mapSize;
            double lat = Math.toDegrees(Math.atan(Math.sinh(n)));

            return new GeoPosition(lat, lon);
        }

    //    //public view.RoutePainter getRoutePainter() {
//        return myRoutePainter;
//    }


    }




//removed dragging the mouse and moving to a different part of the map for simplicity
//        MouseInputListener mouse =  new PanMouseInputListener(myMapViewer);
//        myMapViewer.addMouseListener(mouse);
//        //drag the mouse so we move around the map
//        myMapViewer.addMouseMotionListener(mouse);
//removes zooming in on the map
//       myMapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCenter(myMapViewer));
