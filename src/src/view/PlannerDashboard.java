package view;

import model.Environment;
import org.jxmapviewer.viewer.GeoPosition;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.function.Consumer;

public class PlannerDashboard extends JFrame {

    private final Dimension myScreenSize = Toolkit.getDefaultToolkit().getScreenSize();

    private final MapPanel        myMapPanel;
    private final MenuBar         myMenuBar;
    private final ControlPanel    myControlPanel;
    private final SafetyPanel     mySafetyPanel;
    private final SimulationPanel mySimulationPanel;

    public PlannerDashboard() {
        setTitle("Self-Driving Car Route Planner and Safety Checker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        final int width = (int) (myScreenSize.width * 0.70);
        final int height = (int) (myScreenSize.height * 0.80);

        myControlPanel    = new ControlPanel();

        styleButtons(myControlPanel.getSimulateConditions());
        styleButtons(myControlPanel.getGetDirections());
        styleButtons(myControlPanel.getClear());

        myMenuBar         = new MenuBar();
        setJMenuBar(myMenuBar);

        // Left sidebar — control buttons stacked vertically
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.X_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        sidebar.add(myControlPanel.getSimulateConditions());
        sidebar.add(Box.createHorizontalStrut(20));
        sidebar.add(myControlPanel.getGetDirections());   // renamed getter
        sidebar.add(Box.createHorizontalStrut(20));
        sidebar.add(myControlPanel.getClear());

        myMapPanel        = new MapPanel();
        mySafetyPanel     = new SafetyPanel();
        mySimulationPanel = new SimulationPanel(this);

        setLayout(new BorderLayout());
        add(sidebar,        BorderLayout.NORTH);
        add(myMapPanel,     BorderLayout.CENTER);
        add(mySafetyPanel,  BorderLayout.SOUTH);

        setSize(width, height);
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    public void setObstaclePainter(final ObstaclePainter thePainter) {
        myMapPanel.setObstaclePainter(thePainter);
    }

    public MapPanel getMapPanel() {
        return myMapPanel;
    }

    public void setMapClickedListener(final Consumer<GeoPosition> theListener) {
        myMapPanel.setMyMapClickListener(theListener);
    }

    public void setWaypoints(final GeoPosition theStart, final GeoPosition theEnd) {
        myMapPanel.setWaypoints(theStart, theEnd);
    }

    public void clearMap() {
        myMapPanel.clearAll();
        mySafetyPanel.resetRouteInfo();
        mySafetyPanel.resetHazards();
    }

    public void setRoutePainter(final RoutePainter theRoutePainter) {
        myMapPanel.setRoutePainter(theRoutePainter);
    }


    public void updateSafetyLog(final String theMessage) {
        mySafetyPanel.updateLog(theMessage);
    }


    public void updateRouteInfo(final double theDistanceMiles,
                                final double theTravelTimeHours,
                                final int theRoadCount,
                                final double theAvgRisk) {
        mySafetyPanel.updateRouteInfo(
                theDistanceMiles, theTravelTimeHours, theAvgRisk);
    }


    public void updateConditions(final Environment theWeather,
                                 final int theTrafficPercent) {
        mySafetyPanel.updateConditions(theWeather, theTrafficPercent);
    }


    public void updateSafetyReport(final List<String> theHazards) {
        mySafetyPanel.updateSafetyReport(theHazards);
    }

    public void resetConditionsDisplay() {
        mySafetyPanel.resetConditions();
    }


    public void enabledGetDirections(final boolean theEnabled) {
        myControlPanel.getGetDirections().setEnabled(theEnabled);
    }



    public SimulationPanel getSimulationPanel() {
        return mySimulationPanel;
    }

    public void showSimulationPanel() {
        mySimulationPanel.setVisible(true);
    }

    private void styleButtons(final JButton theButton) {
        Dimension size = new Dimension(190, 42);

        theButton.setPreferredSize(size);
        theButton.setMinimumSize(size);
        theButton.setMaximumSize(size);

        theButton.setFocusPainted(false);
        theButton.setHorizontalAlignment(SwingConstants.LEFT);
        theButton.setHorizontalTextPosition(SwingConstants.RIGHT);
        theButton.setIconTextGap(6);

    }

    public void setRouteInfoPainter(final RouteInfoPainter thePainter) {
        myMapPanel.setRouteInfoPainter(thePainter);
    }


    public void addSaveRouteListener(final ActionListener theListener) {
        myMenuBar.getMySaveRoute().addActionListener(theListener);
    }

    public void addLoadRouteListener(final ActionListener theListener) {
        myMenuBar.getMyLoadRoute().addActionListener(theListener);
    }

    public void addExitListener(final ActionListener theListener) {
        myMenuBar.getMyExit().addActionListener(theListener);
    }

    public void addAboutListener(final ActionListener theListener) {
        myMenuBar.getMyAbout().addActionListener(theListener);
    }

    public void addInstructionsListener(final ActionListener theListener) {
        myMenuBar.getMyInstructions().addActionListener(theListener);
    }


    public void addPlanRouteListener(final ActionListener theListener) {
        myControlPanel.getGetDirections().addActionListener(theListener);
    }

    public void addSimulateConditionsListener(final ActionListener theListener) {
        myControlPanel.getSimulateConditions().addActionListener(theListener);
    }

    public void addClearListener(final ActionListener theListener) {
        myControlPanel.getClear().addActionListener(theListener);
    }
}