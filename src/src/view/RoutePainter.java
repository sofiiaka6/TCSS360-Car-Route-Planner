package view;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.painter.Painter;

import java.awt.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;


public class RoutePainter implements Painter<JXMapViewer> {

    private Color myColor;

    private List<GeoPosition> myTrack;

    public RoutePainter(final List<GeoPosition> theTrack, final Color theColor) {

        myTrack = new ArrayList<>(theTrack);
        myColor = theColor;
    }

    @Override
    public void paint(Graphics2D theGraphics, final JXMapViewer theMap, final int theWidth, final int theHeight) {
        if (myTrack == null || myTrack.size() < 2) {
            return;
        }

        theGraphics = (Graphics2D) theGraphics.create();

        // Correct way to offset for JXMapViewer viewport
        Rectangle rect = theMap.getViewportBounds();
        theGraphics.translate(-rect.getX(), -rect.getY());

        theGraphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Black outline
        theGraphics.setColor(Color.BLACK);
        theGraphics.setStroke(new BasicStroke(4));
        drawRoute(theGraphics, theMap);

        // Colored line on top
        theGraphics.setColor(myColor);
        theGraphics.setStroke(new BasicStroke(2));
        drawRoute(theGraphics, theMap);

        theGraphics.dispose();
    }

    private void drawRoute(final Graphics2D theG, final JXMapViewer theMap) {

        int lastX = 0;
        int lastY = 0;

        boolean first = true;

        for (GeoPosition geopos : myTrack) {

            //convert geo-coordinate to bitmap pixel
            Point2D point = theMap.getTileFactory().geoToPixel(geopos, theMap.getZoom());

            if (first) {
                first = false;
            } else {
                theG.drawLine(lastX, lastY, (int) point.getX(), (int) point.getY());
            }

            lastX = (int) point.getX();
            lastY = (int) point.getY();

        }
    }
}