import java.util.*;

public class SmartHomePlatform {
    private Map<String, IoTDevice> devices;
    private AutomationEngine automationEngine;
    private MobileInterface mobileInterface;

    public SmartHomePlatform() {
        devices = new HashMap<>();
        automationEngine = new AutomationEngine();
        mobileInterface = new MobileInterface();
    }

    public void addDevice(String deviceId, IoTDevice device) {
        devices.put(deviceId, device);
    }

    public void automateTask(String taskId, Task task) {
        automationEngine.addTask(taskId, task);
    }

    public void controlLighting(String deviceId, boolean turnOn) {
        IoTDevice device = devices.get(deviceId);
        if (device instanceof LightingDevice) {
            ((LightingDevice) device).controlLighting(turnOn);
        }
    }

    public void controlTemperature(String deviceId, double temperature) {
        IoTDevice device = devices.get(deviceId);
        if (device instanceof TemperatureDevice) {
            ((TemperatureDevice) device).controlTemperature(temperature);
        }
    }

    public void remoteManagement() {
        mobileInterface.remoteManagement();
    }
}
import java.util.*;

public class IoTDevice {
    private String id;

    public IoTDevice(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
import java.util.*;

public class LightingDevice extends IoTDevice {
    public LightingDevice(String id) {
        super(id);
    }

    public void controlLighting(boolean turnOn) {
        // Implement logic to control lighting
    }
}
import java.util.*;

public class TemperatureDevice extends IoTDevice {
    public TemperatureDevice(String id) {
        super(id);
    }

    public void controlTemperature(double temperature) {
        // Implement logic to control temperature
    }
}
import java.util.*;

public class AutomationEngine {
    private Map<String, Task> tasks;

    public AutomationEngine() {
        tasks = new HashMap<>();
    }

    public void addTask(String taskId, Task task) {
        tasks.put(taskId, task);
    }

    public void executeTask(String taskId) {
        Task task = tasks.get(taskId);
        task.execute();
    }
}
import java.util.*;

public class Task {
    private String id;

    public Task(String id) {
        this.id = id;
    }

    public void execute() {
        // Implement logic to execute task
    }
}
import java.util.*;

public class MobileInterface {
    public void remoteManagement() {
        // Implement logic for remote management
    }
}
import java.util.*;

public class RemoteManagement {
    private MobileInterface mobileInterface;

    public RemoteManagement(MobileInterface mobileInterface) {
        this.mobileInterface = mobileInterface;
    }

    public void remoteManagement() {
        mobileInterface.remoteManagement();
    }
}
import java.util.*;

public class SmartHome {
    private SmartHomePlatform smartHomePlatform;

    public SmartHome(SmartHomePlatform smartHomePlatform) {
        this.smartHomePlatform = smartHomePlatform;
    }

    public void addDevice(String deviceId, IoTDevice device) {
        smartHomePlatform.addDevice(deviceId, device);
    }

    public void automateTask(String taskId, Task task) {
        smartHomePlatform.automateTask(taskId, task);
    }

    public void controlLighting(String deviceId, boolean turnOn) {
        smartHomePlatform.controlLighting(deviceId, turnOn);
    }

    public void controlTemperature(String deviceId, double temperature) {
        smartHomePlatform.controlTemperature(deviceId, temperature);
    }

    public void remoteManagement() {
        smartHomePlatform.remoteManagement();
    }
}