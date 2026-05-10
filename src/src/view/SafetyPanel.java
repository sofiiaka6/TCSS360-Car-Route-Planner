package view;

import javax.swing.*;
import java.awt.*;

public class SafetyPanel extends JPanel {

    private final JTextArea mySafetyLog;

    public SafetyPanel() {
        setPreferredSize(new Dimension(100,150));
        setLayout(new BorderLayout());
        setBackground(Color.LIGHT_GRAY);

        JLabel title = new JLabel("Safety Log / Report");
        mySafetyLog = new JTextArea();
        mySafetyLog.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(mySafetyLog);

        add(title, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

    }

    public void updateLog(String myUpdate){
        mySafetyLog.setText(myUpdate);
    }
}
