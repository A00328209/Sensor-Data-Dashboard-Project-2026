package com.sensordashboard.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
 * The main window. Pick a sensor and unit at the top and you get a trend
 * graph plus tiles for the current value, a gauge and a status light,
 * laid out like a moneo dashboard
 *
 * You can also set low/high limits for the sensor. If a reading goes outside
 * them a popup appears and the alert bar at the bottom turns red
 *
 * The button in the header switches between dark mode (default) and light mode
 *
 * Jira: SDD-2 - Display sensor data on a graph
 * Jira: SDD-4 - Limits and thresholds for live sensor readings
 * Jira: SDD-6 - Clear and concise UI for live data monitoring
 * Jira: SDD-7 - UI similar to ifm software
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
    private final JPanel headerBar = new JPanel();
    private final JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 6));
    private final JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 6));
    private final LiveWidget[] widgets; // graph + tiles, they all follow the selected sensor
    private Theme theme = Theme.DEFAULT;
    private boolean showingAlert; // true while the alert bar shows a crossed limit

    public GraphWindow(SensorDataStore store, ThresholdMonitor monitor) {
        super("Sensor Dashboard");
        this.store = store;
        this.monitor = monitor;
        this.graph = new GraphPanel(store, monitor);
        this.widgets = new LiveWidget[] {graph, new ValueTile(store, monitor),
                new GaugePanel(store, monitor), new StatusLight(store, monitor)};

        JButton setLimitsButton = new JButton("Set limits");
        JButton clearLimitsButton = new JButton("Clear limits");

        // header: app name on the left, theme button on the right, orange line underneath
        JLabel title = new JLabel("Sensor Dashboard");
        title.setFont(UiFonts.TITLE);
        JLabel subtitle = new JLabel("   Live data monitoring");
        header.add(title);
        header.add(subtitle);
        headerBar.setLayout(new BorderLayout());
        headerBar.add(header, BorderLayout.WEST);
        headerRight.add(themeButton);
        headerBar.add(headerRight, BorderLayout.EAST);
        headerBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.ACCENT),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        controls.add(new JLabel("Sensor"));
        controls.add(sensorBox);
        controls.add(new JLabel("Unit"));
        controls.add(unitBox);
        controls.add(new JLabel("     Low limit"));
        controls.add(lowField);
        controls.add(new JLabel("High limit"));
        controls.add(highField);
        controls.add(setLimitsButton);
        controls.add(clearLimitsButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(headerBar, BorderLayout.NORTH);
        top.add(controls, BorderLayout.SOUTH);

        // value, gauge and status tiles stacked on the right of the graph
        JPanel tiles = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 10, 0);
        for (int i = 1; i < widgets.length; i++) {
            c.weighty = widgets[i] instanceof GaugePanel ? 1 : 0;
            tiles.add(widgets[i], c);
        }

        JPanel centre = new JPanel(new BorderLayout(10, 0));
        centre.setBorder(BorderFactory.createEmptyBorder(4, 10, 0, 10));
        centre.add(graph, BorderLayout.CENTER);
        centre.add(tiles, BorderLayout.EAST);

        alertLabel.setOpaque(true);
        alertLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        add(top, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        add(alertLabel, BorderLayout.SOUTH);
        setFonts(getContentPane());

        sensorBox.addActionListener(e -> sensorChanged());
        unitBox.addActionListener(e -> unitChanged());
        setLimitsButton.addActionListener(e -> setLimits());
        clearLimitsButton.addActionListener(e -> clearLimits());
        themeButton.addActionListener(e -> applyTheme(theme.other()));
        applyTheme(theme);

        // alerts come in on network threads, so hand them over to the Swing thread
        monitor.addNotifier((subject, message) -> SwingUtilities.invokeLater(() -> showAlert(subject, message)));

        // every second, add any new sensors to the list
        new Timer(1000, e -> addNewSensors()).start();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 680);
        setLocationRelativeTo(null);
    }

    // swap everything to light or dark mode
    private void applyTheme(Theme newTheme) {
        theme = newTheme;
        setThemeColors(getContentPane());
        alertLabel.setBackground(showingAlert ? theme.alert : theme.normal);
        themeButton.setText(theme.getSwitchLabel());
        for (LiveWidget widget : widgets) {
            widget.setTheme(theme);
        }
        repaint();
    }

    // set the dashboard font on every label, button and box (the title keeps its bigger one)
    private void setFonts(Component component) {
        if (component instanceof LiveWidget) {
            return; // the widgets draw their own text
        }
        if (component.getFont() != UiFonts.TITLE) {
            component.setFont(UiFonts.NORMAL);
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                setFonts(child);
            }
        }
    }

    // colour a component and everything in it
    private void setThemeColors(Component component) {
        if (component instanceof LiveWidget) {
            return; // the widgets draw their own colours
        }
        boolean isInput = component instanceof JTextField || component instanceof JComboBox
                || component instanceof JButton;
        boolean inHeader = component == headerBar || component.getParent() == headerBar
                || component.getParent() == header || component.getParent() == headerRight;
        if (inHeader && !isInput) {
            component.setBackground(theme.tile);
        } else {
            component.setBackground(isInput ? theme.controlBackground : theme.background);
        }
        if (component instanceof JLabel && component.getParent() == header
                && ((JLabel) component).getFont() != UiFonts.TITLE) {
            component.setForeground(theme.secondaryText); // subtitle
            return;
        }
        component.setForeground(theme.text);
        if (component instanceof JTextField) {
            ((JTextField) component).setCaretColor(theme.text);
        }
        if (component instanceof JComboBox) {
            // the dropdown arrow is always black so it needs a lighter background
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

    // when the sensor changes, only list units that sensor can actually use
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
        for (LiveWidget widget : widgets) {
            widget.setSensor((String) sensorBox.getSelectedItem(), (Unit) unitBox.getSelectedItem());
        }
    }

    // fill the limit boxes with this sensor's limits (in the selected unit)
    private void showLimits() {
        Threshold threshold = monitor.getThreshold((String) sensorBox.getSelectedItem());
        Unit unit = (Unit) unitBox.getSelectedItem();
        lowField.setText(threshold != null ? formatLimit(threshold.getLow(unit)) : "");
        highField.setText(threshold != null ? formatLimit(threshold.getHigh(unit)) : "");
    }

    // save the typed limits for this sensor. Leave a box empty for no limit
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

    // show the alert in the bottom bar, and a popup if a limit was crossed
    private void showAlert(String subject, String message) {
        String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
        boolean isAlert = subject.equals("Sensor alert");
        alertLabel.setText(time + "  " + subject + ": " + message);
        showingAlert = isAlert;
        alertLabel.setBackground(isAlert ? theme.alert : theme.normal);

        if (isAlert) {
            Toolkit.getDefaultToolkit().beep();
            // not modal, otherwise the graph would freeze while the popup is open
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
