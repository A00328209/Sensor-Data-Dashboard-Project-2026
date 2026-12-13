package com.sensordashboard.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import com.sensordashboard.alerts.ThresholdMonitor;
import com.sensordashboard.data.SensorDataStore;
import com.sensordashboard.model.SensorReading;
import com.sensordashboard.model.Threshold;
import com.sensordashboard.model.Unit;

/*
 * The main window: choose a sensor and a unit at the top, and see its graph below
 *
 * The user can also set a low and high limit for the chosen sensor. When a
 * reading goes outside the limits a notification pops up and is shown in the
 * alert bar at the bottom of the window
 *
 * The button at the end of the controls switches between dark mode (the
 * default) and light mode
 *
 * Jira: SDD-2 - Display sensor data on a graph
 * Jira: SDD-4 - Limits and thresholds for live sensor readings
 */
public class GraphWindow extends JFrame {

    private final SensorDataStore store;
    private final ThresholdMonitor monitor;
    private final GraphPanel graph;
    private final JComboBox<String> sensorBox = new JComboBox<String>();
    private final JComboBox<Unit> unitBox = new JComboBox<Unit>();
    private final JTextField lowField = new JTextField(6);
    private final JTextField highField = new JTextField(6);
    private final JLabel alertLabel = new JLabel("No alerts");
    private final JButton themeButton = new JButton();
    private Theme theme = Theme.DEFAULT;
    private boolean showingAlert; // true while the alert bar shows a crossed limit

    public GraphWindow(SensorDataStore store, ThresholdMonitor monitor) {
        super("Sensor Dashboard");
        this.store = store;
        this.monitor = monitor;
        this.graph = new GraphPanel(store, monitor);

        JButton setLimitsButton = new JButton("Set limits");
        JButton clearLimitsButton = new JButton("Clear limits");

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Sensor:"));
        controls.add(sensorBox);
        controls.add(new JLabel("Unit:"));
        controls.add(unitBox);
        controls.add(new JLabel("   Low limit:"));
        controls.add(lowField);
        controls.add(new JLabel("High limit:"));
        controls.add(highField);
        controls.add(setLimitsButton);
        controls.add(clearLimitsButton);
        controls.add(new JLabel("   "));
        controls.add(themeButton);

        alertLabel.setOpaque(true);
        alertLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        add(controls, BorderLayout.NORTH);
        add(graph, BorderLayout.CENTER);
        add(alertLabel, BorderLayout.SOUTH);

        sensorBox.addActionListener(e -> sensorChanged());
        unitBox.addActionListener(e -> unitChanged());
        setLimitsButton.addActionListener(e -> setLimits());
        clearLimitsButton.addActionListener(e -> clearLimits());
        themeButton.addActionListener(e -> applyTheme(theme.other()));
        applyTheme(theme);

        // Alerts come from the network threads, so pass them to the Swing thread
        monitor.addNotifier((subject, message) -> SwingUtilities.invokeLater(() -> showAlert(subject, message)));

        // Check for new sensors every second and add them to the list
        new Timer(1000, e -> addNewSensors()).start();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 580);
        setLocationRelativeTo(null);
    }

    // Switches the window and graph to light or dark mode
    private void applyTheme(Theme newTheme) {
        theme = newTheme;
        setThemeColors(getContentPane());
        alertLabel.setBackground(showingAlert ? theme.alert : theme.normal);
        themeButton.setText(theme.getSwitchLabel());
        graph.setTheme(theme);
        repaint();
    }

    // Colours a component and everything inside it
    private void setThemeColors(Component component) {
        if (component instanceof GraphPanel) {
            return; // the graph draws its own colours
        }
        boolean isInput = component instanceof JTextField || component instanceof JComboBox
                || component instanceof JButton;
        component.setBackground(isInput ? theme.controlBackground : theme.background);
        component.setForeground(theme.text);
        if (component instanceof JTextField) {
            ((JTextField) component).setCaretColor(theme.text);
        }
        if (component instanceof JComboBox) {
            // The drop down arrow is always drawn in black, so give it a lighter background
            for (Component child : ((JComboBox<?>) component).getComponents()) {
                child.setBackground(theme.arrowBackground);
            }
        } else if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                setThemeColors(child);
            }
        }
    }

    private void addNewSensors() {
        for (String key : store.getSensorKeys()) {
            if (((DefaultComboBoxModel<String>) sensorBox.getModel()).getIndexOf(key) == -1) {
                sensorBox.addItem(key); // the first one added is selected automatically
            }
        }
    }

    // When a new sensor is chosen, offer only the units that sensor can be shown in
    private void sensorChanged() {
        String key = (String) sensorBox.getSelectedItem();
        Unit sensorUnit = null;
        for (SensorReading reading : store.getReadings(key)) {
            sensorUnit = Unit.fromCode(reading.getUnit());
        }

        unitBox.removeAllItems();
        if (sensorUnit != null) {
            for (Unit unit : sensorUnit.compatibleUnits()) {
                unitBox.addItem(unit);
            }
            unitBox.setSelectedItem(sensorUnit);
        }
        unitChanged();
    }

    private void unitChanged() {
        showLimits();
        updateGraph();
    }

    private void updateGraph() {
        graph.setSensor((String) sensorBox.getSelectedItem(), (Unit) unitBox.getSelectedItem());
    }

    // Fills in the limit boxes with the chosen sensor's limits, in the chosen unit
    private void showLimits() {
        Threshold threshold = monitor.getThreshold((String) sensorBox.getSelectedItem());
        Unit unit = (Unit) unitBox.getSelectedItem();
        lowField.setText(threshold != null ? formatLimit(threshold.getLow(unit)) : "");
        highField.setText(threshold != null ? formatLimit(threshold.getHigh(unit)) : "");
    }

    // Saves the limits typed in for the chosen sensor. A box can be left empty for no limit
    private void setLimits() {
        String key = (String) sensorBox.getSelectedItem();
        if (key == null) {
            JOptionPane.showMessageDialog(this, "Wait for a sensor to send data before setting limits.");
            return;
        }
        try {
            Double low = parseLimit(lowField.getText());
            Double high = parseLimit(highField.getText());
            if (low == null && high == null) {
                clearLimits();
                return;
            }
            monitor.setThreshold(key, new Threshold(low, high, (Unit) unitBox.getSelectedItem()));
            graph.repaint();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid limits", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearLimits() {
        monitor.setThreshold((String) sensorBox.getSelectedItem(), null);
        showLimits();
        graph.repaint();
    }

    // Shows an alert at the bottom of the window, and pops up a message if a limit was crossed
    private void showAlert(String subject, String message) {
        String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
        boolean isAlert = subject.equals("Sensor alert");
        alertLabel.setText(time + "  " + subject + ": " + message);
        showingAlert = isAlert;
        alertLabel.setBackground(isAlert ? theme.alert : theme.normal);

        if (isAlert) {
            Toolkit.getDefaultToolkit().beep();
            // Not modal, so the graph keeps updating while the message is open
            JDialog popup = new JOptionPane(message, JOptionPane.WARNING_MESSAGE).createDialog(this, subject);
            popup.setModal(false);
            popup.setVisible(true);
        }
    }

    private static Double parseLimit(String text) {
        if (text.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Limit is not a number: " + text);
        }
    }

    private static String formatLimit(Double limit) {
        return limit != null ? String.format("%.2f", limit) : "";
    }
}
