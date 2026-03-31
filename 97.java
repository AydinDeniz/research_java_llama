import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MediaPlayerApp extends Application {

    private static final String DB_URL = "jdbc:h2:~/mediaplayer";
    private static final String DB_USERNAME = "sa";
    private static final String DB_PASSWORD = "";

    private ListView<String> listView;
    private TextField textField;
    private Button browseButton;
    private Button createPlaylistButton;
    private Button saveButton;

    private ObservableList<String> mediaFiles = FXCollections.observableArrayList();
    private List<String> selectedFiles = new ArrayList<>();

    @Override
    public void start(Stage primaryStage) {
        listView = new ListView<>(mediaFiles);
        listView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                selectedFiles.add(newValue);
            }
        });

        textField = new TextField();
        browseButton = new Button("Browse");
        browseButton.setOnAction(event -> browseFiles());

        createPlaylistButton = new Button("Create Playlist");
        createPlaylistButton.setOnAction(event -> createPlaylist());

        saveButton = new Button("Save");
        saveButton.setOnAction(event -> savePreferences());

        VBox root = new VBox(10);
        root.getChildren().addAll(listView, textField, browseButton, createPlaylistButton, saveButton);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 600, 400);
        primaryStage.setTitle("Media Player");
        primaryStage.setScene(scene);
        primaryStage.show();

        loadPreferences();
    }

    private void browseFiles() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        File directory = directoryChooser.showDialog(null);
        if (directory != null) {
            File[] files = directory.listFiles();
            for (File file : files) {
                mediaFiles.add(file.getAbsolutePath());
            }
        }
    }

    private void createPlaylist() {
        // Create a new playlist with the selected files
        String playlistName = textField.getText();
        if (!playlistName.isEmpty()) {
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
                PreparedStatement stmt = conn.prepareStatement("INSERT INTO playlists (name) VALUES (?)");
                stmt.setString(1, playlistName);
                stmt.executeUpdate();

                stmt = conn.prepareStatement("INSERT INTO playlist_files (playlist_id, file_path) VALUES (?, ?)");
                for (String file : selectedFiles) {
                    stmt.setInt(1, getPlaylistId(conn, playlistName));
                    stmt.setString(2, file);
                    stmt.executeUpdate();
                }
            } catch (SQLException e) {
                System.out.println("Error creating playlist: " + e.getMessage());
            }
        }
    }

    private int getPlaylistId(Connection conn, String playlistName) throws SQLException {
        PreparedStatement stmt = conn.prepareStatement("SELECT id FROM playlists WHERE name = ?");
        stmt.setString(1, playlistName);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getInt("id");
        } else {
            return -1;
        }
    }

    private void savePreferences() {
        // Save the current media files and playlists to the database
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            PreparedStatement stmt = conn.prepareStatement("INSERT INTO media_files (file_path) VALUES (?)");
            for (String file : mediaFiles) {
                stmt.setString(1, file);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            System.out.println("Error saving preferences: " + e.getMessage());
        }
    }

    private void loadPreferences() {
        // Load the saved media files and playlists from the database
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            PreparedStatement stmt = conn.prepareStatement("SELECT file_path FROM media_files");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                mediaFiles.add(rs.getString("file_path"));
            }
        } catch (SQLException e) {
            System.out.println("Error loading preferences: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}