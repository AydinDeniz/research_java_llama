import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

public class CSVFileMonitor {
    public static void main(String[] args) throws IOException, SQLException {
        // Create a WatchService instance
        WatchService watchService = FileSystems.getDefault().newWatchService();

        // Register the directory to be monitored
        Path directory = Paths.get("/path/to/directory");
        directory.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);

        // Create a database connection
        Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/database", "username", "password");

        // Create a table to store the aggregated data
        createTable(connection);

        // Start the monitoring loop
        while (true) {
            WatchKey key = watchService.take();
            for (WatchEvent<?> event : key.pollEvents()) {
                if (event.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                    // Get the file path
                    Path filePath = directory.resolve((Path) event.context());

                    // Check if the file is a CSV file
                    if (filePath.toString().endsWith(".csv")) {
                        // Parse the CSV file
                        List<CSVRecord> records = parseCSVFile(filePath);

                        // Aggregate the data and store it in the database
                        aggregateData(records, connection);
                    }
                }
            }
            key.reset();
        }
    }

    private static List<CSVRecord> parseCSVFile(Path filePath) throws IOException {
        // Create a CSV parser
        CSVParser parser = CSVFormat.DEFAULT.parse(new File(filePath.toString()));

        // Get the CSV records
        List<CSVRecord> records = new ArrayList<>();
        for (CSVRecord record : parser) {
            records.add(record);
        }
        return records;
    }

    private static void aggregateData(List<CSVRecord> records, Connection connection) throws SQLException {
        // Create a prepared statement to insert data into the database
        PreparedStatement statement = connection.prepareStatement("INSERT INTO aggregated_data (column1, column2, column3) VALUES (?, ?, ?)");

        // Aggregate the data and store it in the database
        for (CSVRecord record : records) {
            statement.setString(1, record.get(0));
            statement.setString(2, record.get(1));
            statement.setString(3, record.get(2));
            statement.executeUpdate();
        }
    }

    private static void createTable(Connection connection) throws SQLException {
        // Create a statement to create the table
        PreparedStatement statement = connection.prepareStatement("CREATE TABLE IF NOT EXISTS aggregated_data (id INT PRIMARY KEY AUTO_INCREMENT, column1 VARCHAR(255), column2 VARCHAR(255), column3 VARCHAR(255))");

        // Execute the statement
        statement.executeUpdate();
    }
}