package com.sensordashboard.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import com.sensordashboard.data.SensorDataStore;
import com.sensordashboard.model.SensorReading;
import com.sensordashboard.model.Unit;

/**
 * The main window: choose a sensor and a unit at the top, and see its graph below.
 *
 * Jira: SDD-2 - Display sensor data on a graph
 */
public class GraphWindow extends JFrame {

    private final SensorDataStore store;
    private final GraphPanel graph;
    private final JComboBox<String> sensorBox = new JComboBox<String>();
    private final JComboBox<Unit> unitBox = new JComboBox<Unit>();

    public GraphWindow(SensorDataStore store) {
        super("Sensor Dashboard");
        this.store = store;
        this.graph = new GraphPanel(store);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Sensor:"));
        controls.add(sensorBox);
        controls.add(new JLabel("Unit:"));
        controls.add(unitBox);

        add(controls, BorderLayout.NORTH);
        add(graph, BorderLayout.CENTER);

        sensorBox.addActionListener(e -> sensorChanged());
        unitBox.addActionListener(e -> updateGraph());

        // Check for new sensors every second and add them to the list
        new Timer(1000, e -> addNewSensors()).start();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);
    }

    private void addNewSensors() {
        for (String key : store.getSensorKeys()) {
            if (((DefaultComboBoxModel<String>) sensorBox.getModel()).getIndexOf(key) == -1) {
                sensorBox.addItem(key); // the first one added is selected automatically
            }
        }
    }

    /** When a new sensor is chosen, offer only the units that sensor can be shown in. */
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
        updateGraph();
    }

    private void updateGraph() {
        graph.setSensor((String) sensorBox.getSelectedItem(), (Unit) unitBox.getSelectedItem());
    }
}
