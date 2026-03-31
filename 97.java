97.
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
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

    private ListView<String> playlistView;
    private List<String> playlist;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Media Player");

        playlistView = new ListView<>();
        playlist = new ArrayList<>();

        Button addButton = new Button("Add Media");
        addButton.setOnAction(e -> addMedia());

        Button saveButton = new Button("Save Playlist");
        saveButton.setOnAction(e -> savePlaylist());

        Button loadButton = new Button("Load Playlist");
        loadButton.setOnAction(e -> loadPlaylist());

        VBox vbox = new VBox(10, playlistView, addButton, saveButton, loadButton);
        Scene scene = new Scene(vbox, 400, 300);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void addMedia() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Media File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Media Files", "*.mp3", "*.mp4", "*.avi")
        );
        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            playlist.add(selectedFile.getAbsolutePath());
            playlistView.getItems().add(selectedFile.getName());
        }
    }

    private void savePlaylist() {
        try (Connection conn = getConnection()) {
            String sql = "INSERT INTO playlist (file_path) VALUES (?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                for (String filePath : playlist) {
                    stmt.setString(1, filePath);
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadPlaylist() {
        try (Connection conn = getConnection()) {
            String sql = "SELECT file_path FROM playlist";
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                playlist.clear();
                playlistView.getItems().clear();
                while (rs.next()) {
                    String filePath = rs.getString("file_path");
                    playlist.add(filePath);
                    playlistView.getItems().add(new File(filePath).getName());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:h2:~/media_player", "sa", "");
    }
}