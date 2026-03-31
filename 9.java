import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.script.ScriptEngineManager;
import javax.script.ScriptEngine;
import javax.script.ScriptException;

// Smart home device class
class SmartHomeDevice {
    private String name;
    private boolean status;

    public SmartHomeDevice(String name) {
        this.name = name;
        this.status = false;
    }

    public String getName() {
        return name;
    }

    public boolean getStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }
}

// Smart home environment class
class SmartHomeEnvironment {
    private List<SmartHomeDevice> devices;
    private ScriptEngineManager scriptEngineManager;
    private ScriptEngine scriptEngine;

    public SmartHomeEnvironment() {
        this.devices = new ArrayList<>();
        this.scriptEngineManager = new ScriptEngineManager();
        this.scriptEngine = scriptEngineManager.getEngineByName("js");
    }

    public void addDevice(SmartHomeDevice device) {
        devices.add(device);
    }

    public void removeDevice(SmartHomeDevice device) {
        devices.remove(device);
    }

    public void controlDevice(SmartHomeDevice device, boolean status) {
        device.setStatus(status);
    }

    public void automate(String script) throws ScriptException {
        scriptEngine.eval(script);
    }
}

// Graphical interface class
class SmartHomeGUI extends JFrame {
    private SmartHomeEnvironment smartHomeEnvironment;
    private JList<SmartHomeDevice> deviceList;
    private DefaultListModel<SmartHomeDevice> deviceListModel;
    private JButton controlButton;
    private JButton automateButton;
    private JTextArea scriptTextArea;

    public SmartHomeGUI(SmartHomeEnvironment smartHomeEnvironment) {
        this.smartHomeEnvironment = smartHomeEnvironment;
        this.deviceListModel = new DefaultListModel<>();
        this.deviceList = new JList<>(deviceListModel);
        this.controlButton = new JButton("Control Device");
        this.automateButton = new JButton("Automate");
        this.scriptTextArea = new JTextArea(10, 20);

        // Create device list
        for (SmartHomeDevice device : smartHomeEnvironment.devices) {
            deviceListModel.addElement(device);
        }

        // Create control button action listener
        controlButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                SmartHomeDevice selectedDevice = deviceList.getSelectedValue();
                if (selectedDevice != null) {
                    smartHomeEnvironment.controlDevice(selectedDevice, !selectedDevice.getStatus());
                }
            }
        });

        // Create automate button action listener
        automateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String script = scriptTextArea.getText();
                try {
                    smartHomeEnvironment.automate(script);
                } catch (ScriptException ex) {
                    JOptionPane.showMessageDialog(null, "Error executing script: " + ex.getMessage());
                }
            }
        });

        // Create GUI layout
        JPanel devicePanel = new JPanel();
        devicePanel.add(new JScrollPane(deviceList));
        devicePanel.add(controlButton);

        JPanel automatePanel = new JPanel();
        automatePanel.add(new JScrollPane(scriptTextArea));
        automatePanel.add(automateButton);

        add(devicePanel, BorderLayout.NORTH);
        add(automatePanel, BorderLayout.CENTER);

        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }
}

public class Main {
    public static void main(String[] args) {
        SmartHomeEnvironment smartHomeEnvironment = new SmartHomeEnvironment();

        // Create devices
        SmartHomeDevice light = new SmartHomeDevice("Light");
        SmartHomeDevice thermostat = new SmartHomeDevice("Thermostat");

        // Add devices to smart home environment
        smartHomeEnvironment.addDevice(light);
        smartHomeEnvironment.addDevice(thermostat);

        // Create GUI
        new SmartHomeGUI(smartHomeEnvironment);
    }
}