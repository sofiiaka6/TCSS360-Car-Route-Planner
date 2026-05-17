package view;

import org.jxmapviewer.viewer.GeoPosition;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.function.Consumer;
import model.RoutePlanner;


public class PlannerDashboard extends JFrame  {

    final private Dimension myScreenSize = Toolkit.getDefaultToolkit().getScreenSize();
    private RoutePlanner myRoutePlanner;

    private MapPanel myMapPanel;
    private MenuBar myMenuBar;
    private ControlPanel myControlPanel;
    private SafetyPanel mySafetyPanel;

    public PlannerDashboard() {

        setTitle("Self-Driving Car Route Planner and Safety Checker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        final int width = myScreenSize.width;
        final int height = myScreenSize.height;

        myControlPanel = new view.ControlPanel();
        myMenuBar = new MenuBar();
        setJMenuBar(myMenuBar);

        // Control Panel
        JPanel topControlPanel = new JPanel();
        topControlPanel.setLayout(new BoxLayout(topControlPanel, BoxLayout.Y_AXIS));


        topControlPanel.add(myControlPanel.getMySimulateConditionsButton());
        topControlPanel.add(myControlPanel.getMyGetDirections());
        topControlPanel.add(myControlPanel.getMyClear());

        // Main Panels

        myMapPanel = new MapPanel();
        mySafetyPanel = new SafetyPanel();

        setLayout(new BorderLayout());

        add(topControlPanel, BorderLayout.WEST);
        add(myMapPanel, BorderLayout.CENTER);
        add(mySafetyPanel, BorderLayout.SOUTH);

        // Keyboard shortcuts
//        myMenuBar.getMySaveRoute().setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
//        myMenuBar.getMyAbout().setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, KeyEvent.CTRL_DOWN_MASK));

        setSize(width, height);
        setLocationRelativeTo(null);
        requestFocusInWindow();
        setVisible(true);
        setResizable(false);

    }



    public MapPanel getMapPanel() {
        return  myMapPanel;
    }


    public void setMapClickedListener(final Consumer<GeoPosition> theListener) {
        myMapPanel.setMyMapClickListener(theListener);
    }

    public void setWaypoints(final GeoPosition theStart, final GeoPosition theEnd) {
        myMapPanel.setWaypoints(theStart, theEnd);
    }

    public void updateSafetyLog(final String theText) {
        mySafetyPanel.updateLog(theText);
    }

    public void enabledGetDirections(final boolean theEnabled) {
        myControlPanel.getMyGetDirections().setEnabled(theEnabled);
    }

    //Listeners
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
        myControlPanel.getMyGetDirections().addActionListener(theListener);
    }


    public void addSimulateConditionsListener(final ActionListener theListener) {
        myControlPanel.getMySimulateConditionsButton().addActionListener(theListener);
    }

    public void addClearListener(final ActionListener theListener) {
        myControlPanel.getMyClear().addActionListener(theListener);
    }

    public void clearMap(){
        myMapPanel.clearAll();
    }

    public void setRoutePainter(final RoutePainter theRoutePainter) {
        myMapPanel.setRoutePainter(theRoutePainter);
    }


}


