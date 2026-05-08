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

public class MapPanel extends JPanel {

    private JXMapViewer myMapViewer;
    private RoutePainter myRoutePainter;


    public MapPanel() {

        setLayout(new BorderLayout());
        myMapViewer = new JXMapViewer();


        // OpenStreetMap tiles
        TileFactoryInfo info = new OSMTileFactoryInfo(
                "OpenStreetMap" ,
                "https://tile.openstreetmap.org"
        );
        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        myMapViewer.setTileFactory(tileFactory);
        //copy coordinates from openstreetmap
        GeoPosition geoCity = new GeoPosition(47.24947, -122.45750);
        myMapViewer.setAddressLocation(geoCity);

        //can adjust the map's zoom based on how big of an area we want to cover
        myMapViewer.setZoom(5);

        setLayout(new BorderLayout());
        add(myMapViewer, BorderLayout.CENTER);


        //  mouse interactions

//removed dragging the mouse and moving to a different part of the map for simplicity
//        MouseInputListener mouse =  new PanMouseInputListener(myMapViewer);
//        myMapViewer.addMouseListener(mouse);
//        //drag the mouse so we move around the map
//        myMapViewer.addMouseMotionListener(mouse);
        //removes zooming in on the map
 //       myMapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCenter(myMapViewer));

        //route painter
        myRoutePainter = new RoutePainter();
      //  myMapViewer.setOverlayPainter(myRoutePainter);


    }
        public JXMapViewer getMapViewer() {
            return myMapViewer;
        }

        public RoutePainter getRoutePainter() {
        return myRoutePainter;
        }

    }
