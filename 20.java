import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.sql.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SystemMonitor extends Application {

    private static final String DB_URL = "jdbc:sqlite:system_metrics.db";
    private static final String CPU_USAGE_QUERY = "INSERT INTO cpu_usage (usage, timestamp) VALUES (?, ?)";
    private static final String MEMORY_USAGE_QUERY = "INSERT INTO memory_usage (usage, timestamp) VALUES (?, ?)";
    private static final String DISK_USAGE_QUERY = "INSERT INTO disk_usage (usage, timestamp) VALUES (?, ?)";

    private Label cpuLabel;
    private Label memoryLabel;
    private Label diskLabel;

    private ScheduledExecutorService scheduler;

    @Override
    public void start(Stage primaryStage) {
        cpuLabel = new Label("CPU: 0%");
        memoryLabel = new Label("Memory: 0%");
        diskLabel = new Label("Disk: 0%");

        VBox root = new VBox(10);
        root.getChildren().addAll(cpuLabel, memoryLabel, diskLabel);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 300, 200);
        primaryStage.setTitle("System Monitor");
        primaryStage.setScene(scene);
        primaryStage.show();

        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::updateMetrics, 0, 5, TimeUnit.SECONDS);
    }

    private void updateMetrics() {
        double cpuUsage = getCPUUsage();
        double memoryUsage = getMemoryUsage();
        double diskUsage = getDiskUsage();

        cpuLabel.setText(String.format("CPU: %.2f%%", cpuUsage));
        memoryLabel.setText(String.format("Memory: %.2f%%", memoryUsage));
        diskLabel.setText(String.format("Disk: %.2f%%", diskUsage));

        archiveMetrics(cpuUsage, memoryUsage, diskUsage);
    }

    private double getCPUUsage() {
        OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        return osBean.getSystemCpuLoad() * 100;
    }

    private double getMemoryUsage() {
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        double usedMemory = memoryBean.getHeapMemoryUsage().getUsed();
        double maxMemory = memoryBean.getHeapMemoryUsage().getMax();
        return (usedMemory / maxMemory) * 100;
    }

    private double getDiskUsage() {
        // Implement disk usage calculation
        return 0;
    }

    private void archiveMetrics(double cpuUsage, double memoryUsage, double diskUsage) {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement cpuStmt = conn.prepareStatement(CPU_USAGE_QUERY);
             PreparedStatement memoryStmt = conn.prepareStatement(MEMORY_USAGE_QUERY);
             PreparedStatement diskStmt = conn.prepareStatement(DISK_USAGE_QUERY)) {

            cpuStmt.setDouble(1, cpuUsage);
            cpuStmt.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            cpuStmt.executeUpdate();

            memoryStmt.setDouble(1, memoryUsage);
            memoryStmt.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            memoryStmt.executeUpdate();

            diskStmt.setDouble(1, diskUsage);
            diskStmt.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            diskStmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error archiving metrics: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}