import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import weka.classifiers.Evaluation;
import weka.classifiers.trees.J48;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.FastVector;
import weka.core.Instance;
import weka.core.Instances;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class WeatherPredictionSystem {
    public static void main(String[] args) throws Exception {
        // Get weather data from API
        URL url = new URL("http://api.openweathermap.org/data/2.5/forecast?q=London,uk&appid=YOUR_API_KEY");
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        int responseCode = connection.getResponseCode();
        if (responseCode == 200) {
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuffer response = new StringBuffer();
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();
            JSONObject jsonObject = new JSONObject(response.toString());
            JSONArray jsonArray = jsonObject.getJSONArray("list");
            List<WeatherData> weatherDataList = new ArrayList<>();
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject weatherObject = jsonArray.getJSONObject(i);
                WeatherData weatherData = new WeatherData();
                weatherData.setTemperature(weatherObject.getJSONObject("main").getDouble("temp"));
                weatherData.setHumidity(weatherObject.getJSONObject("main").getDouble("humidity"));
                weatherData.setPressure(weatherObject.getJSONObject("main").getDouble("pressure"));
                weatherDataList.add(weatherData);
            }

            // Create machine learning model
            Attribute temperatureAttribute = new Attribute("temperature");
            Attribute humidityAttribute = new Attribute("humidity");
            Attribute pressureAttribute = new Attribute("pressure");
            FastVector attributes = new FastVector();
            attributes.addElement(temperatureAttribute);
            attributes.addElement(humidityAttribute);
            attributes.addElement(pressureAttribute);
            Instances instances = new Instances("weather", attributes, 0);
            instances.setClassIndex(instances.numAttributes() - 1);
            for (WeatherData weatherData : weatherDataList) {
                Instance instance = new DenseInstance(3);
                instance.setValue(temperatureAttribute, weatherData.getTemperature());
                instance.setValue(humidityAttribute, weatherData.getHumidity());
                instance.setValue(pressureAttribute, weatherData.getPressure());
                instances.add(instance);
            }
            J48 tree = new J48();
            tree.buildClassifier(instances);
            Evaluation evaluation = new Evaluation(instances);
            evaluation.evaluateModel(tree, instances);

            // Create GUI
            JFrame frame = new JFrame("Weather Prediction System");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout());
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            JLabel temperatureLabel = new JLabel("Temperature: ");
            JLabel humidityLabel = new JLabel("Humidity: ");
            JLabel pressureLabel = new JLabel("Pressure: ");
            panel.add(temperatureLabel);
            panel.add(humidityLabel);
            panel.add(pressureLabel);
            frame.add(panel, BorderLayout.CENTER);
            frame.pack();
            frame.setVisible(true);

            // Update GUI with live data
            Timer timer = new Timer(1000, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Get latest weather data from API
                    URL url = new URL("http://api.openweathermap.org/data/2.5/forecast?q=London,uk&appid=YOUR_API_KEY");
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("GET");
                    int responseCode = connection.getResponseCode();
                    if (responseCode == 200) {
                        BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                        String inputLine;
                        StringBuffer response = new StringBuffer();
                        while ((inputLine = in.readLine()) != null) {
                            response.append(inputLine);
                        }
                        in.close();
                        JSONObject jsonObject = new JSONObject(response.toString());
                        JSONArray jsonArray = jsonObject.getJSONArray("list");
                        List<WeatherData> weatherDataList = new ArrayList<>();
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject weatherObject = jsonArray.getJSONObject(i);
                            WeatherData weatherData = new WeatherData();
                            weatherData.setTemperature(weatherObject.getJSONObject("main").getDouble("temp"));
                            weatherData.setHumidity(weatherObject.getJSONObject("main").getDouble("humidity"));
                            weatherData.setPressure(weatherObject.getJSONObject("main").getDouble("pressure"));
                            weatherDataList.add(weatherData);
                        }

                        // Update GUI
                        temperatureLabel.setText("Temperature: " + weatherDataList.get(0).getTemperature());
                        humidityLabel.setText("Humidity: " + weatherDataList.get(0).getHumidity());
                        pressureLabel.setText("Pressure: " + weatherDataList.get(0).getPressure());
                    }
                }
            });
            timer.start();
        }
    }
}

class WeatherData {
    private double temperature;
    private double humidity;
    private double pressure;

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getHumidity() {
        return humidity;
    }

    public void setHumidity(double humidity) {
        this.humidity = humidity;
    }

    public double getPressure() {
        return pressure;
    }

    public void setPressure(double pressure) {
        this.pressure = pressure;
    }
}