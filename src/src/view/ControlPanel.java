package view;

import javax.swing.*;
import java.awt.*;

public class ControlPanel {

    private final JButton myGetDirections;
    private final JButton mySimulateConditionsButton;
    private final JButton myClear;

    public ControlPanel() {


        //enable once start and end is selected

        ImageIcon original = new ImageIcon(
                getClass().getClassLoader().getResource("directions-icon-size_128.png"));

        Image scaled = original.getImage()
                .getScaledInstance(20, 20, Image.SCALE_SMOOTH);

        myGetDirections = new JButton(
                "Directions",
                new ImageIcon(scaled));
        myGetDirections.setHorizontalAlignment(SwingConstants.LEFT);
        myGetDirections.setHorizontalTextPosition(SwingConstants.RIGHT);
        myGetDirections.setIconTextGap(6);
        myGetDirections.setEnabled(false);

        mySimulateConditionsButton = new JButton("Simulate Conditions");

        ImageIcon clear = new ImageIcon(
                getClass().getClassLoader().getResource("clear.png"));

        Image scaledCLear = clear.getImage()
                .getScaledInstance(20, 20, Image.SCALE_SMOOTH);

        myClear = new JButton(
                "Clear",
                new ImageIcon(scaledCLear));
        myGetDirections.setHorizontalAlignment(SwingConstants.RIGHT);
        myGetDirections.setIconTextGap(0);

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
