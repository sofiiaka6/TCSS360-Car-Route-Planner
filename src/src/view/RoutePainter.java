package view;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.List;
import org.jxmapviewer.painter.Painter;


public class RoutePainter implements Painter<JXMapViewer> {

    private Color myColor;

    private List<GeoPosition> myTrack;

    public RoutePainter(final List<GeoPosition> theTrack, final Color theColor) {

        myTrack = new ArrayList<>(theTrack);
        myColor = theColor;
    }
    @Override
    public void paint(Graphics2D theG, JXMapViewer theMap, int theWidth, int theHeight) {

        theG = (Graphics2D)  theG.create();

        Rectangle rect = new Rectangle(theMap.getViewportBounds());
        theG.translate(-rect.getX(), -rect.getY());

            theG.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            //drawing
            theG.setColor(Color.BLACK);
            theG.setStroke(new BasicStroke(4));

            drawRoute(theG, theMap);

            theG.setColor(myColor);
            theG.setStroke(new BasicStroke(2));

            drawRoute(theG, theMap);

            theG.dispose();

    }

    private void drawRoute(Graphics2D theG, JXMapViewer theMap) {

        int lastX = 0;
        int lastY = 0;

        boolean first = true;

        for (GeoPosition geopos : myTrack) {

            //convert geo-coordinate to bitmap pixel
            Point2D point = theMap.getTileFactory().geoToPixel(geopos, theMap.getZoom());

            if (first) {
                first = false;
            }
            else {
                theG.drawLine(lastX, lastY, (int) point.getX(), (int) point.getY());
            }

            lastX = (int) point.getX();
            lastY = (int) point.getY();

        }
    }
}
