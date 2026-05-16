package view;

import org.jxmapviewer.viewer.GeoPosition;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.function.Consumer;


public class PlannerDashboard extends JFrame  {

    final private Dimension myScreenSize = Toolkit.getDefaultToolkit().getScreenSize();
    private model.RoutePlanner myRoutePlanner;
    private MapPanel myMapPanel;
    private MenuBar myMenuBar;
    private ControlPanel myControlPanel;
    private SafetyPanel mySafetyPanel;
    private SimulationPanel mySimulationPanel;

    public PlannerDashboard() {

        setTitle("Self-Driving Car Route Planner and Safety Checker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        final int width = myScreenSize.width;
        final int height = myScreenSize.height;

        myControlPanel = new ControlPanel();
        myMenuBar = new MenuBar();
        setJMenuBar(myMenuBar);

        // Control Panel
        JPanel topControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));

        topControlPanel.add(myControlPanel.getMyPlanRouteButton());
        topControlPanel.add(myControlPanel.getMySimulateConditionsButton());

        // Main Panels

        myMapPanel = new view.MapPanel(this);
        mySafetyPanel = new view.SafetyPanel();
        mySimulationPanel = new SimulationPanel(this);
        myMapPanel = new MapPanel(this);


        setLayout(new BorderLayout());

        add(topControlPanel, BorderLayout.NORTH);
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

    public void mapClicked(GeoPosition theLocation) {

        myRoutePlanner.addPoint(theLocation);

        String currentText = "";


        if (myRoutePlanner.getMyStartPoint() != null) {

            currentText += "Start Position:\n";
            currentText += myRoutePlanner.getMyStartPoint().getLatitude() + "\n\n";
        }

        if (myRoutePlanner.getMyEndPoint() != null) {

            currentText += "End Position:\n";
            currentText += myRoutePlanner.getMyEndPoint().getLongitude();
        }

        mySafetyPanel.updateLog(currentText);
    }

    public void updateSafetyLog(final String theText) {
        mySafetyPanel.updateLog(theText);
    }

    public void enabledPlanRoute(final boolean theEnabled) {
        myControlPanel.getMyPlanRouteButton().setEnabled(theEnabled);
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
        myControlPanel.getMyPlanRouteButton().addActionListener(theListener);
    }


    public void addSimulateConditionsListener(final ActionListener theListener) {
        myControlPanel.getMySimulateConditionsButton().addActionListener(theListener);
    }

    public SimulationPanel getSimulationPanel() {
        return mySimulationPanel;
    }

    public void showSimulationPanel() {
        mySimulationPanel.setVisible(true);
    }

}


