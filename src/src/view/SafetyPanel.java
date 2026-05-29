package view;

import model.Environment;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;

public class SafetyPanel extends JPanel {

    //  Route Info
    private JLabel myDistanceLabel;
    private JLabel myTravelTimeLabel;
    private JLabel myAvgRiskLabel;

    //  Conditions
    private JLabel myWeatherLabel;
    private JLabel myTrafficLabel;
    private JLabel myCombinedRiskLabel;

    //  Safety Log
    private JTextArea myHazardLog;
    private JLabel mySafetyStatusLabel;

    // Colors for the status
    private static final Color COLOR_SAFE = new Color(0, 140, 0);
    private static final Color COLOR_MODERATE = new Color(190, 120, 0);
    private static final Color COLOR_HIGH = Color.RED;

    public SafetyPanel() {
        setPreferredSize(new Dimension(0, 180));
        setLayout(new GridLayout(1, 3, 6, 0));
        setBorder(new EmptyBorder(4, 6, 4, 6));
        setBackground(new Color(245, 245, 245));

        add(buildSafetyLogSection());
        add(buildConditionsSection());
        add(buildRouteInfoSection());

        // Start with blank/default values
        resetRouteInfo();
        resetConditions();
        resetHazards();
    }


    private JPanel buildRouteInfoSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new TitledBorder("Route Info"));
        panel.setOpaque(false);

        myDistanceLabel = makeInfoLabel("Distance: \n");
        myTravelTimeLabel = makeInfoLabel("Estimate time: \n");
        myAvgRiskLabel = makeInfoLabel("Average risk:  \n");

        panel.add(Box.createVerticalStrut(4));
        panel.add(myDistanceLabel);

        panel.add(Box.createVerticalStrut(3));
        panel.add(myTravelTimeLabel);


        panel.add(Box.createVerticalStrut(3));
        panel.add(myAvgRiskLabel);

        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel buildConditionsSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new TitledBorder("Active Conditions"));
        panel.setOpaque(false);

        myWeatherLabel = makeInfoLabel("Weather: — \n");
        myTrafficLabel = makeInfoLabel("Traffic: — \n");
        myCombinedRiskLabel = makeInfoLabel("Combined risk: — \n");

        panel.add(Box.createVerticalStrut(4));
        panel.add(myWeatherLabel);
        panel.add(Box.createVerticalStrut(3));
        panel.add(myTrafficLabel);
        panel.add(Box.createVerticalStrut(3));
        panel.add(myCombinedRiskLabel);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel buildSafetyLogSection() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new TitledBorder("Safety Report"));
        panel.setOpaque(false);

        mySafetyStatusLabel = new JLabel("No route calculated.");
        mySafetyStatusLabel.setFont(
                mySafetyStatusLabel.getFont().deriveFont(Font.BOLD, 12f));
        mySafetyStatusLabel.setBorder(new EmptyBorder(2, 4, 2, 4));


        myHazardLog = new JTextArea();
        myHazardLog.setEditable(false);
        myHazardLog.setLineWrap(true);
        myHazardLog.setWrapStyleWord(true);
        myHazardLog.setRows(8);
        myHazardLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        myHazardLog.setBackground(new Color(245, 245, 245));


        JScrollPane scroll = new JScrollPane(myHazardLog);
        scroll.setBorder(null);

        panel.add(mySafetyStatusLabel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    public void updateRouteInfo(final double theDistanceMiles,
                                final double theTravelTimeHours,
                                final double theAvgRisk) {

        int totalMinutes = (int) Math.round(theTravelTimeHours * 60);
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;

        String timeStr = (hours > 0)
                ? String.format("%d hr %d min", hours, minutes)
                : String.format("%d min", minutes);

        myDistanceLabel.setText(String.format("Distance:      %.2f mi", theDistanceMiles));
        myTravelTimeLabel.setText("Estimate time:     " + timeStr);

        String riskStr = String.format("%.2f", theAvgRisk);
        myAvgRiskLabel.setText("Average risk:      " + riskStr);
        myAvgRiskLabel.setForeground(riskColor(theAvgRisk));
    }


    public void updateConditions(final Environment theWeather, final int theTrafficPercent) {
        double weatherRisk = theWeather.getRiskFactor();
        double trafficRisk = theTrafficPercent / 100.0;
        double combined = weatherRisk + trafficRisk;

        myWeatherLabel.setText(String.format("Weather:       %s (risk %.1f)",
                theWeather.name(), weatherRisk));

        myTrafficLabel.setText(String.format("Traffic:       %d%%", theTrafficPercent));

        myCombinedRiskLabel.setText(String.format("Combined risk: %.2f", combined));
        myCombinedRiskLabel.setForeground(riskColor(combined));
    }


    public void updateSafetyReport(final List<String> theHazards) {
        if (theHazards == null || theHazards.isEmpty()) {
            mySafetyStatusLabel.setText("Route is safe.");
            mySafetyStatusLabel.setForeground(COLOR_SAFE);
            myHazardLog.setText("No hazards detected.");
        } else {
            mySafetyStatusLabel.setText("Hazards detected (" + theHazards.size() + ")");
            mySafetyStatusLabel.setForeground(COLOR_HIGH);

            StringBuilder sb = new StringBuilder();
            for (String hazard : theHazards) {
                sb.append("• ").append(hazard).append("\n");
            }
            myHazardLog.setText(sb.toString().trim());
        }
        myHazardLog.setCaretPosition(0);
    }


    public void updateLog(final String theMessage) {
        mySafetyStatusLabel.setForeground(UIManager.getColor("Label.foreground"));

        myHazardLog.setText(theMessage);
        myHazardLog.setCaretPosition(0);
    }

    // ── Reset helpers ─────────────────────────────────────────────────────────

    public void resetRouteInfo() {
        myDistanceLabel.setText("Distance: —");
        myTravelTimeLabel.setText("Estimate time: —");
        myAvgRiskLabel.setText("Average risk: —");
        myAvgRiskLabel.setForeground(UIManager.getColor("Label.foreground"));
    }

    public void resetConditions() {
        myWeatherLabel.setText("Weather:       CLEAR (risk 0.0)");
        myTrafficLabel.setText("Traffic:       0%");
        myCombinedRiskLabel.setText("Combined risk: 0.00");
        myCombinedRiskLabel.setForeground(COLOR_SAFE);
    }

    public void resetHazards() {
        mySafetyStatusLabel.setText("No route calculated.");
        mySafetyStatusLabel.setForeground(UIManager.getColor("Label.foreground"));
        myHazardLog.setText("");
    }


    private static JLabel makeInfoLabel(final String theText) {
        JLabel label = new JLabel(theText);
        label.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }


    private static Color riskColor(final double theRisk) {
        if (theRisk < 0.3) {
            return COLOR_SAFE;
        } else if (theRisk < 0.6) {
            return COLOR_MODERATE;
        } else {
            return COLOR_HIGH;
        }
    }
}