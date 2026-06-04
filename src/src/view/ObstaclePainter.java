package view;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.painter.Painter;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.ArrayList;

public class ObstaclePainter implements Painter<JXMapViewer> {

    private final List<GeoPosition> myObstaclePositions;
    private BufferedImage myObstacleImage;

    // Icon size on the map in pixels
    private static final int ICON_SIZE = 12;

    public ObstaclePainter(final List<GeoPosition> thePositions) {
        myObstaclePositions = new ArrayList<>(thePositions);

        // Load obstacle image from resources
        try {
            InputStream stream = ObstaclePainter.class
                    .getClassLoader()
                    .getResourceAsStream("obstacle.png");

            if (stream != null) {
                myObstacleImage = ImageIO.read(stream);
            } else {
                System.out.println("obstacle.png not found in resources.");
            }
        } catch (IOException e) {
            System.out.println("Could not load obstacle image: " + e.getMessage());
        }
    }

    @Override
    public void paint(final Graphics2D theGraphics,
                      final JXMapViewer theMap,
                      final int theWidth,
                      final int theHeight) {

        if (myObstaclePositions.isEmpty()) return;

        Graphics2D g = (Graphics2D) theGraphics.create();

        Rectangle rect = theMap.getViewportBounds();
        g.translate(-rect.x, -rect.y);

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        for (GeoPosition position : myObstaclePositions) {
            Point2D point = theMap.getTileFactory()
                    .geoToPixel(position, theMap.getZoom());

            int x = (int) point.getX();
            int y = (int) point.getY();

            if (myObstacleImage != null) {
                // Draw image centered on the position
                g.drawImage(myObstacleImage,
                        x - ICON_SIZE / 2,
                        y - ICON_SIZE / 2,
                        ICON_SIZE, ICON_SIZE, null);
            } else {
                // Fallback — draw a red X if image not found
                g.setColor(Color.RED);
                g.setStroke(new BasicStroke(3));
                g.drawLine(x - 8, y - 8, x + 8, y + 8);
                g.drawLine(x + 8, y - 8, x - 8, y + 8);
            }
        }

        g.dispose();
    }
}