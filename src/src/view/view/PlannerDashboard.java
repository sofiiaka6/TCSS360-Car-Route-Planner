package view;

import org.jxmapviewer.viewer.GeoPosition;

import javax.swing.*;
import java.awt.*;


public class PlannerDashboard extends JFrame  {

    final private Dimension myScreenSize = Toolkit.getDefaultToolkit().getScreenSize();
    private model.RoutePlanner myRoutePlanner;
    private MapPanel myMapPanel;
    private MenuBar myMenuBar;
    private SafetyPanel mySafetyPanel;

    private JButton myPlanRouteButton;
    private JButton mySimulateConditionsButton;

    public PlannerDashboard() {

        setTitle("Self-Driving Car Route Planner and Safety Checker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        final int width = myScreenSize.width;
        final int height = myScreenSize.height;

        myMenuBar = new MenuBar();
        setJMenuBar(myMenuBar);

        // Control Panel
        JPanel topControlPanel = new JPanel();
        myPlanRouteButton = new JButton("Plan Route");
        mySimulateConditionsButton = new JButton("Simulate Conditions");

        topControlPanel.add(myPlanRouteButton);
        topControlPanel.add(mySimulateConditionsButton);

        // Main Panels

        myRoutePlanner = new model.RoutePlanner();
        myMapPanel = new MapPanel(this);
        mySafetyPanel = new SafetyPanel();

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



//    public void addSaveRouteListener(final ActionListener theListener) {
//        myMenuBar.getMySaveRoute().addActionListener(theListener);
//    }
//
//    public void addLoadRouteListener(final ActionListener theListener) {
//        myMenuBar.getMyLoadRoute().addActionListener(theListener);
//    }
//
//    public void addExitListener(final ActionListener theListener) {
//        myMenuBar.getMyExit().addActionListener(theListener);
//    }
//
//    public void addAboutListener(final ActionListener theListener) {
//        myMenuBar.getMyAbout().addActionListener(theListener);
//    }
//
//    public void addInstructionsListener(final ActionListener theListener) {
//        myMenuBar.getMyInstructions().addActionListener(theListener);
//    }
//
//    @Override // gets new values from the model -> getNewValue()
//    public void propertyChange(final PropertyChangeEvent theEvent) {
//
//        switch (theEvent.getPropertyName()) {
//            case "routeUpdated":
//                (theEvent.getNewValue().toString());
//                break;
//        }
//
//    }
}


