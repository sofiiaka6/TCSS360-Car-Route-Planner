package view;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.GeoPosition;

import java.awt.*;
import java.awt.geom.Point2D;

public class RouteInfoPainter implements Painter<JXMapViewer> {

    private final GeoPosition myPosition;
    private final String myTimeText;
    private final String myDistanceText;

    public RouteInfoPainter(final GeoPosition thePosition,
                            final String theTimeText,
                            final String theDistanceText) {
        myPosition = thePosition;
        myTimeText = theTimeText;
        myDistanceText = theDistanceText;
    }

    @Override
    public void paint(final Graphics2D theG, final JXMapViewer theMap, final int theWidth, final int theHeight) {
        Graphics2D g2 = (Graphics2D) theG.create();

        Rectangle viewport = theMap.getViewportBounds();
        g2.translate(-viewport.x, -viewport.y);

        Point2D point = theMap.getTileFactory().geoToPixel(myPosition, theMap.getZoom());

        int x = (int) point.getX() + 15;
        int y = (int) point.getY() - 45;

        int boxWidth = 150;
        int boxHeight = 58;

        g2.setColor(new Color(35, 35, 40));
        g2.fillRoundRect(x, y, boxWidth, boxHeight, 8, 8);

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(x, y, boxWidth, boxHeight, 8, 8);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2.drawString("🚗 " + myTimeText, x + 12, y + 24);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 15));
        g2.drawString(myDistanceText, x + 38, y + 46);

        g2.dispose();
    }
}

