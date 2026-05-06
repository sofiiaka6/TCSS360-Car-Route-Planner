package src.view;

import model.MapGraph;
import javax.swing.*;
import java.awt.*;


public class PlannerDashboard extends JFrame  {

    private MapPanel myMapPanel;
    private MenuBar myMenuBar;

    public PlannerDashboard(MapGraph myGraph) {
        setTitle("Self-Driving Car Route Planner and Safety Checker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        myMenuBar = new MenuBar();
        setJMenuBar(myMenuBar);


        myMapPanel = new MapPanel();
        add(myMapPanel, BorderLayout.CENTER);

        JPanel sidePanel = new JPanel();
        sidePanel.setPreferredSize(new Dimension(250,0));
        sidePanel.add(new JLabel("Route Information / Safety Log"));
        add(sidePanel, BorderLayout.EAST);


        // Keyboard shortcuts
//        myMenuBar.getMySaveRoute().setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
//        myMenuBar.getMyAbout().setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, KeyEvent.CTRL_DOWN_MASK));

        setSize(1000, 700);
        pack();
        setLocationRelativeTo(null);
        requestFocusInWindow();
        setVisible(true);
    }

    public MapPanel getMapPanel() {
        return  myMapPanel;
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


7890-