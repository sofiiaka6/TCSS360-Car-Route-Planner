package view;

import model.Environment;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionListener;

public class SimulationPanel extends JDialog {

    // Weather dropdown
    private final JComboBox<Environment> myWeatherComboBox;

    // Traffic slider — 0 (no traffic) to 100 (gridlock)
    // We divide by 100.0 when passing to EnvironmentSimulator to get 0.0-1.0
    private final JSlider myTrafficSlider;
    private final JLabel myTrafficLabel;
    private JSlider myObstacleSlider;
    private JLabel myObstacleLabel;

    // Buttons
    private final JButton myApplyButton;
    private final JButton myResetButton;
    private final JButton myCloseButton;


    public SimulationPanel(final JFrame theParent) {
        // true = modal, blocks the map until user closes this dialog
        super(theParent, "Simulate Conditions", true);

        setLayout(new BorderLayout(10, 10));
        setResizable(false);

        // ── Weather Section ──────────────────────────────────────────────────
        JPanel weatherPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        weatherPanel.setBorder(new TitledBorder("Weather Condition"));


        JLabel weatherLabel = new JLabel("Select weather:");
        myWeatherComboBox = new JComboBox<>(Environment.values());
        myWeatherComboBox.setSelectedItem(Environment.CLEAR);

        // Show risk factor next to each option using a custom renderer
        myWeatherComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                if (value instanceof Environment) {
                    Environment env = (Environment) value;
                    setText(env.name() + "  (risk: " + env.getRiskFactor() + ")");
                }
                return this;
            }
        });

        weatherPanel.add(weatherLabel);
        weatherPanel.add(myWeatherComboBox);

        // ── Traffic Section ───────────────────────────────────────────────────
        JPanel trafficPanel = new JPanel(new BorderLayout(10, 10));
        trafficPanel.setBorder(new TitledBorder("Traffic Density"));

        // Labels under the slider
        JPanel sliderLabels = new JPanel(new BorderLayout());
        sliderLabels.add(new JLabel("No Traffic"), BorderLayout.WEST);
        sliderLabels.add(new JLabel("Gridlock", SwingConstants.RIGHT), BorderLayout.EAST);

        myTrafficSlider = new JSlider(0, 100, 0);
        myTrafficSlider.setMajorTickSpacing(25);
        myTrafficSlider.setMinorTickSpacing(5);
        myTrafficSlider.setPaintTicks(true);

        // Live label that updates as you drag the slider
        myTrafficLabel = new JLabel("Current traffic density: 0%",
                SwingConstants.CENTER);

        myTrafficSlider.addChangeListener(theEvent -> {
            int value = myTrafficSlider.getValue();
            myTrafficLabel.setText("Current traffic density: " + value + "%");
        });

        trafficPanel.add(myTrafficLabel, BorderLayout.NORTH);
        trafficPanel.add(myTrafficSlider, BorderLayout.CENTER);
        trafficPanel.add(sliderLabels, BorderLayout.SOUTH);

        // ── Risk Preview Section ──────────────────────────────────────────────
        // Shows the user what the combined risk will look like before applying
        JPanel previewPanel = new JPanel(new BorderLayout());
        previewPanel.setBorder(new TitledBorder("Risk Preview"));
        JLabel previewLabel = new JLabel("Select conditions above to preview risk.",
                SwingConstants.CENTER);
        previewLabel.setFont(previewLabel.getFont().deriveFont(Font.ITALIC));
        previewPanel.add(previewLabel, BorderLayout.CENTER);

        // Update preview when weather or traffic changes
        ActionListener updatePreview = e -> {
            Environment selectedWeather =
                    (Environment) myWeatherComboBox.getSelectedItem();
            double trafficDensity = myTrafficSlider.getValue() / 100.0;

            if (selectedWeather != null) {
                double combinedRisk = selectedWeather.getRiskFactor()
                        + trafficDensity;
                String riskLevel;
                Color riskColor;

                if (combinedRisk < 0.3) {
                    riskLevel = "LOW";
                    riskColor = new Color(0, 150, 0); // green
                } else if (combinedRisk < 0.8) {
                    riskLevel = "MODERATE";
                    riskColor = new Color(200, 130, 0); // orange
                } else {
                    riskLevel = "HIGH";
                    riskColor = Color.RED;
                }

                previewLabel.setText(
                        "Combined risk factor: " +
                                String.format("%.2f", combinedRisk) +
                                "  →  " + riskLevel
                );
                previewLabel.setForeground(riskColor);
                previewLabel.setFont(
                        previewLabel.getFont().deriveFont(Font.BOLD, 13f));
            }
        };

        myWeatherComboBox.addActionListener(updatePreview);
        myTrafficSlider.addChangeListener(e -> updatePreview.actionPerformed(null));

        // ── Buttons ───────────────────────────────────────────────────────────
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        myApplyButton = new JButton("Apply Conditions");
        myApplyButton.setBackground(new Color(30, 80, 140));
        myApplyButton.setForeground(Color.WHITE);
        myApplyButton.setFocusPainted(false);

        myResetButton = new JButton("Reset All");
        myResetButton.setBackground(new Color(180, 60, 60));
        myResetButton.setForeground(Color.WHITE);
        myResetButton.setFocusPainted(false);

        myCloseButton = new JButton("Close");

        buttonPanel.add(myApplyButton);
        buttonPanel.add(myResetButton);
        buttonPanel.add(myCloseButton);

        // ── Layout ────────────────────────────────────────────────────────────
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        centerPanel.add(weatherPanel);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(trafficPanel);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(buildObstacleSection());
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(previewPanel);

        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        // Center over parent window
        setLocationRelativeTo(theParent);

        // Close button just hides the dialog, doesn't destroy it
        myCloseButton.addActionListener(e -> setVisible(false));
    }

    private JPanel buildObstacleSection() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new TitledBorder("Road Obstacles"));

        JPanel sliderLabels = new JPanel(new BorderLayout());
        sliderLabels.add(new JLabel("None"), BorderLayout.WEST);
        sliderLabels.add(new JLabel("Many", SwingConstants.RIGHT), BorderLayout.EAST);

        myObstacleSlider = new JSlider(0, 100, 0);
        myObstacleSlider.setMajorTickSpacing(25);
        myObstacleSlider.setMinorTickSpacing(5);
        myObstacleSlider.setPaintTicks(true);

        myObstacleLabel = new JLabel("Roads blocked: 0%", SwingConstants.CENTER);

        myObstacleSlider.addChangeListener(e -> {
            myObstacleLabel.setText("Roads blocked: " + myObstacleSlider.getValue() + "%");
        });

        panel.add(myObstacleLabel, BorderLayout.NORTH);
        panel.add(myObstacleSlider, BorderLayout.CENTER);
        panel.add(sliderLabels, BorderLayout.SOUTH);

        return panel;
    }

    // Returns what percentage of roads should be randomly blocked (0.0 to 1.0)
    public double getObstacleDensity() {
        return myObstacleSlider.getValue() / 10000.0;
    }

    // Returns whichever weather condition is currently selected
    public Environment getSelectedWeather() {
        return (Environment) myWeatherComboBox.getSelectedItem();
    }

    // Returns traffic density as 0.0-1.0 (slider is 0-100)
    public double getTrafficDensity() {
        return myTrafficSlider.getValue() / 100.0;
    }

    // Resets the panel controls back to default visually
    public void resetControls() {
        myWeatherComboBox.setSelectedItem(Environment.CLEAR);
        myTrafficSlider.setValue(0);
        myObstacleSlider.setValue(0);
    }

    // Listeners — controller wires these up
    public void addApplyListener(final ActionListener theListener) {
        myApplyButton.addActionListener(theListener);
    }

    public void addResetListener(final ActionListener theListener) {
        myResetButton.addActionListener(theListener);
    }
}