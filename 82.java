// 82_SystemMonitor.java

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Timer;
import java.util.TimerTask;

public class SystemMonitor {
    private static final String REMOTE_SERVER_URL = "http://example.com/monitor";
    private static final int INTERVAL = 10000; // 10 seconds

    public static void main(String[] args) {
        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new MonitorTask(), 0, INTERVAL);
    }

    private static class MonitorTask extends TimerTask {
        @Override
        public void run() {
            try {
                collectAndSendStatistics();
            } catch (IOException e) {
                System.out.println("Error sending statistics");
            }
        }
    }

    private static void collectAndSendStatistics() throws IOException {
        OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();

        double cpuUsage = osBean.getSystemCpuLoad();
        double ramUsage = (memoryBean.getHeapMemoryUsage().getUsed() / (double) memoryBean.getHeapMemoryUsage().getMax()) * 100;
        double diskUsage = (osBean.getTotalPhysicalMemorySize() - osBean.getFreePhysicalMemorySize()) / (double) osBean.getTotalPhysicalMemorySize() * 100;

        String json = "{\"cpu\": " + cpuUsage + ", \"ram\": " + ramUsage + ", \"disk\": " + diskUsage + "}";

        URL url = new URL(REMOTE_SERVER_URL);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);

        connection.getOutputStream().write(json.getBytes());
        connection.getOutputStream().close();

        int responseCode = connection.getResponseCode();
        if (responseCode != 200) {
            System.out.println("Error sending statistics: " + responseCode);
        }
    }
}