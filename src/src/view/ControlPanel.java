package view;

import javax.swing.*;
import java.awt.event.ActionListener;

public class ControlPanel {

    private final JButton myPlanRouteButton;

    private final JButton mySimulateConditionsButton;

    public ControlPanel() {

        myPlanRouteButton = new JButton("Plan Route");

        //enable once start and end is selected
        myPlanRouteButton.setEnabled(false);
        mySimulateConditionsButton = new JButton("Simulate Conditions");

    }

    public JButton getMySimulateConditionsButton() {
        return mySimulateConditionsButton;
    }

    public JButton getMyPlanRouteButton() {
        return myPlanRouteButton;
    }

}
