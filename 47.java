import java.util.ArrayList;
import java.util.List;

import org.eclipse.paho.client.mqttv3.IMqttClient;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class SmartCitySimulation {
    public static void main(String[] args) throws MqttException {
        // Create a MQTT client
        IMqttClient client = new MqttClient("tcp://localhost:1883", "smart-city-simulation");
        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);
        options.setConnectionTimeout(10);
        client.connect(options);

        // Create a list of IoT devices
        List<IoTDevice> devices = new ArrayList<>();
        devices.add(new TrafficLight("Traffic Light 1", "Main Street"));
        devices.add(new EnergyMeter("Energy Meter 1", "City Hall"));
        devices.add(new PublicServiceDevice("Public Service Device 1", "Park"));

        // Simulate IoT devices sending data to the MQTT broker
        while (true) {
            for (IoTDevice device : devices) {
                String topic = device.getTopic();
                String message = device.getMessage();
                client.publish(topic, new MqttMessage(message.getBytes()));
                System.out.println("Published message to topic " + topic + ": " + message);
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

class IoTDevice {
    private String id;
    private String location;

    public IoTDevice(String id, String location) {
        this.id = id;
        this.location = location;
    }

    public String getTopic() {
        return "smart-city/" + id;
    }

    public String getMessage() {
        Gson gson = new GsonBuilder().create();
        IoTData data = new IoTData(id, location, "sample data");
        return gson.toJson(data);
    }
}

class IoTData {
    private String id;
    private String location;
    private String data;

    public IoTData(String id, String location, String data) {
        this.id = id;
        this.location = location;
        this.data = data;
    }
}

class TrafficLight extends IoTDevice {
    public TrafficLight(String id, String location) {
        super(id, location);
    }

    @Override
    public String getMessage() {
        Gson gson = new GsonBuilder().create();
        TrafficLightData data = new TrafficLightData(getId(), getLocation(), "green");
        return gson.toJson(data);
    }
}

class TrafficLightData extends IoTData {
    private String status;

    public TrafficLightData(String id, String location, String status) {
        super(id, location, "");
        this.status = status;
    }
}

class EnergyMeter extends IoTDevice {
    public EnergyMeter(String id, String location) {
        super(id, location);
    }

    @Override
    public String getMessage() {
        Gson gson = new GsonBuilder().create();
        EnergyMeterData data = new EnergyMeterData(getId(), getLocation(), 100);
        return gson.toJson(data);
    }
}

class EnergyMeterData extends IoTData {
    private double consumption;

    public EnergyMeterData(String id, String location, double consumption) {
        super(id, location, "");
        this.consumption = consumption;
    }
}

class PublicServiceDevice extends IoTDevice {
    public PublicServiceDevice(String id, String location) {
        super(id, location);
    }

    @Override
    public String getMessage() {
        Gson gson = new GsonBuilder().create();
        PublicServiceData data = new PublicServiceData(getId(), getLocation(), "available");
        return gson.toJson(data);
    }
}

class PublicServiceData extends IoTData {
    private String status;

    public PublicServiceData(String id, String location, String status) {
        super(id, location, "");
        this.status = status;
    }
}