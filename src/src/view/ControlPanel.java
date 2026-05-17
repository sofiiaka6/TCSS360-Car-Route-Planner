package view;

import javax.swing.*;

public class ControlPanel {

    private final JButton myGetDirections;

    private final JButton mySimulateConditionsButton;

    private final JButton myClear;


    public ControlPanel() {

        myGetDirections = new JButton("Directions");
        // button icon
      //  myGetDirections.setIcon(new ImageIcon(getClass().getResource("/images/getDirections.png")));


        //enable once start and end is selected
        myGetDirections.setEnabled(false);

        mySimulateConditionsButton = new JButton("Simulate Conditions");

        myClear = new JButton("Clear");


    }

    public JButton getSimulateConditions() {
        return mySimulateConditionsButton;
    }

    public JButton getGetDirections() {
        return myGetDirections;
    }

    public JButton getClear() {
        return myClear;
    }

}
