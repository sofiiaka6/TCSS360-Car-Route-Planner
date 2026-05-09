package view;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCenter;
import org.jxmapviewer.viewer.*;
import org.jxmapviewer.OSMTileFactoryInfo;

import javax.swing.*;
import javax.swing.event.MouseInputAdapter;
import javax.swing.event.MouseInputListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public class MapPanel extends JPanel {

    private PlannerDashboard myPlannerDashboard;
    private JXMapViewer myMapViewer;
    private RoutePainter myRoutePainter;
    //takes an input and does something but returns nothing
    private Consumer<GeoPosition> myMapClickListener;

    public MapPanel(PlannerDashboard thePlannerDashboard) {

        myPlannerDashboard = thePlannerDashboard;
        setLayout(new BorderLayout());
        myMapViewer = new JXMapViewer();


        // OpenStreetMap tiles
        TileFactoryInfo info = new OSMTileFactoryInfo("OpenStreetMap",
                  "https://tile.openstreetmap.or");

        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        myMapViewer.setTileFactory(tileFactory);
        //copy coordinates from openstreetmap City:Tacoma
        // need to change it so that we can load from a database instead
        GeoPosition geoCity = new GeoPosition(47.24947, -122.45750);
        myMapViewer.setAddressLocation(geoCity);

        //can adjust the map's zoom based on how big of an area we want to cover
        myMapViewer.setZoom(3);

        setLayout(new BorderLayout());
        add(myMapViewer, BorderLayout.CENTER);


        //route painter
        myRoutePainter = new RoutePainter();
        //  myMapViewer.setOverlayPainter(myRoutePainter);


        myMapViewer.addMouseListener(new MouseAdapter() {

            public void mouseClicked(MouseEvent theEvent) {
                GeoPosition clickedPosition =
                        myMapViewer.convertPointToGeoPosition(theEvent.getPoint());

                System.out.println("Click" + theEvent.getPoint());
                System.out.println("Geo:" + clickedPosition);


                if(myMapClickListener != null) {
                    myMapClickListener.accept(clickedPosition);
                }
            }
        });
    }

    public JXMapViewer getMapViewer() {
        return myMapViewer;
    }

    public RoutePainter getRoutePainter() {
        return myRoutePainter;
    }

    public void setMyMapClickListener(final Consumer<GeoPosition> theListener) {
        this.myMapClickListener = theListener;
    }
}



//removed dragging the mouse and moving to a different part of the map for simplicity
//        MouseInputListener mouse =  new PanMouseInputListener(myMapViewer);
//        myMapViewer.addMouseListener(mouse);
//        //drag the mouse so we move around the map
//        myMapViewer.addMouseMotionListener(mouse);
//removes zooming in on the map
//       myMapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCenter(myMapViewer));
