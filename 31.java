import java.util.*;

public class SmartBuildingEnergyOptimizer {
    private Map<String, Device> devices;
    private IoTIntegration iotIntegration;
    private PredictiveAnalytics predictiveAnalytics;

    public SmartBuildingEnergyOptimizer() {
        devices = new HashMap<>();
        iotIntegration = new IoTIntegration();
        predictiveAnalytics = new PredictiveAnalytics();
    }

    public void addDevice(String id, String type) {
        devices.put(id, new Device(id, type));
    }

    public void collectData() {
        // Collect real-time data from devices using IoT integration
        for (Device device : devices.values()) {
            device.setData(iotIntegration.collectData(device.getId()));
        }
    }

    public void optimizeEnergyConsumption() {
        // Apply predictive analytics to reduce energy usage
        for (Device device : devices.values()) {
            double predictedEnergyConsumption = predictiveAnalytics.predict(device.getData());
            device.setOptimizedEnergyConsumption(predictedEnergyConsumption);
        }
    }

    private class Device {
        private String id;
        private String type;
        private double data;
        private double optimizedEnergyConsumption;

        public Device(String id, String type) {
            this.id = id;
            this.type = type;
        }

        public String getId() {
            return id;
        }

        public String getType() {
            return type;
        }

        public double getData() {
            return data;
        }

        public void setData(double data) {
            this.data = data;
        }

        public double getOptimizedEnergyConsumption() {
            return optimizedEnergyConsumption;
        }

        public void setOptimizedEnergyConsumption(double optimizedEnergyConsumption) {
            this.optimizedEnergyConsumption = optimizedEnergyConsumption;
        }
    }
}
import java.util.*;

public class IoTIntegration {
    public double collectData(String deviceId) {
        // Simulate collecting data from IoT devices
        return Math.random() * 100;
    }
}
import java.util.*;

public class PredictiveAnalytics {
    public double predict(double data) {
        // Simulate applying predictive analytics to reduce energy usage
        return data * 0.8;
    }
}
import java.util.*;

public class EnergyConsumptionMonitor {
    private Map<String, Device> devices;

    public EnergyConsumptionMonitor(Map<String, Device> devices) {
        this.devices = devices;
    }

    public void monitorEnergyConsumption() {
        for (Device device : devices.values()) {
            System.out.println("Device " + device.getId() + " is consuming " + device.getData() + " units of energy");
        }
    }
}
import java.util.*;

public class EnergyOptimizationController {
    private Map<String, Device> devices;

    public EnergyOptimizationController(Map<String, Device> devices) {
        this.devices = devices;
    }

    public void optimizeEnergyConsumption() {
        for (Device device : devices.values()) {
            System.out.println("Device " + device.getId() + " optimized energy consumption is " + device.getOptimizedEnergyConsumption() + " units");
        }
    }
}