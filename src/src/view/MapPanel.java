package src.view;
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
    private GeoPosition myStartPoint;
    private GeoPosition myEndPoint;
    private boolean selectingStart;

    public MapPanel() {

        setLayout(new BorderLayout());
        myMapViewer = new JXMapViewer();

        myStartPoint = null;
        myEndPoint = null;
        selectingStart = true;

        // OpenStreetMap tiles
        TileFactoryInfo info = new OSMTileFactoryInfo();
        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        myMapViewer.setTileFactory(tileFactory);
        //copy coordinates from openstreetmap
        GeoPosition geoPosition = new GeoPosition(47.24947, -122.45750);
        myMapViewer.setAddressLocation(geoPosition);

        //can adjust the map's zoom based on how big of an area we want to cover
        myMapViewer.setZoom(10);

        // even mouse moves

        MouseInputListener mouseInput =  new PanMouseInputListener(myMapViewer);
        myMapViewer.addMouseListener(mouseInput);
        //drag the mouse so we move around the map
        myMapViewer.addMouseMotionListener(mouseInput);





    }
}
