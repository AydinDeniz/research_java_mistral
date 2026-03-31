import com.profesorfalken.jpowershell.PowerShell;
import com.profesorfalken.jpowershell.PowerShellResponse;

public class SystemMetrics {
    public static double getCpuUsage() {
        PowerShell powerShell = PowerShell.openSession();
        PowerShellResponse response = powerShell.executeCommand("Get-WmiObject -Class Win32_Processor | Measure-Object -Property LoadPercentage -Average | Select-Object -ExpandProperty Average");
        double cpuUsage = Double.parseDouble(response.getCommandOutput().trim());
        powerShell.close();
        return cpuUsage;
    }

    public static long getTotalMemory() {
        return Runtime.getRuntime().totalMemory();
    }

    public static long getFreeMemory() {
        return Runtime.getRuntime().freeMemory();
    }

    public static long getUsedMemory() {
        return getTotalMemory() - getFreeMemory();
    }

    public static long getTotalDiskSpace() {
        return new File("/").getTotalSpace();
    }

    public static long getFreeDiskSpace() {
        return new File("/").getFreeSpace();
    }

    public static long getUsedDiskSpace() {
        return getTotalDiskSpace() - getFreeDiskSpace();
    }
}
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Timer;
import java.util.TimerTask;

public class Dashboard extends Application {
    private Label cpuLabel = new Label();
    private Label memoryLabel = new Label();
    private Label diskLabel = new Label();

    @Override
    public void start(Stage primaryStage) {
        VBox vbox = new VBox(10);
        vbox.getChildren().addAll(cpuLabel, memoryLabel, diskLabel);

        Scene scene = new Scene(vbox, 400, 300);
        primaryStage.setScene(scene);
        primaryStage.setTitle("System Performance Dashboard");
        primaryStage.show();

        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                updateMetrics();
            }
        }, 0, 5000); // Update every 5 seconds
    }

    private void updateMetrics() {
        double cpuUsage = SystemMetrics.getCpuUsage();
        long usedMemory = SystemMetrics.getUsedMemory();
        long totalMemory = SystemMetrics.getTotalMemory();
        long usedDiskSpace = SystemMetrics.getUsedDiskSpace();
        long totalDiskSpace = SystemMetrics.getTotalDiskSpace();

        cpuLabel.setText("CPU Usage: " + cpuUsage + "%");
        memoryLabel.setText("Memory Usage: " + usedMemory + " / " + totalMemory + " bytes");
        diskLabel.setText("Disk Usage: " + usedDiskSpace + " / " + totalDiskSpace + " bytes");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:metrics.db";

    public static void createTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "CREATE TABLE IF NOT EXISTS metrics (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "date TEXT NOT NULL," +
                    "cpu_usage REAL NOT NULL," +
                    "used_memory INTEGER NOT NULL," +
                    "total_memory INTEGER NOT NULL," +
                    "used_disk_space INTEGER NOT NULL," +
                    "total_disk_space INTEGER NOT NULL)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void archiveMetrics(double cpuUsage, long usedMemory, long totalMemory, long usedDiskSpace, long totalDiskSpace) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "INSERT INTO metrics(date, cpu_usage, used_memory, total_memory, used_disk_space, total_disk_space) VALUES(?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, LocalDate.now().toString());
                pstmt.setDouble(2, cpuUsage);
                pstmt.setLong(3, usedMemory);
                pstmt.setLong(4, totalMemory);
                pstmt.setLong(5, usedDiskSpace);
                pstmt.setLong(6, totalDiskSpace);
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
import java.util.Timer;
import java.util.TimerTask;

public class Dashboard extends Application {
    private Label cpuLabel = new Label();
    private Label memoryLabel = new Label();
    private Label diskLabel = new Label();

    @Override
    public void start(Stage primaryStage) {
        VBox vbox = new VBox(10);
        vbox.getChildren().addAll(cpuLabel, memoryLabel, diskLabel);

        Scene scene = new Scene(vbox, 400, 300);
        primaryStage.setScene(scene);
        primaryStage.setTitle("System Performance Dashboard");
        primaryStage.show();

        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                updateMetrics();
            }
        }, 0, 5000); // Update every 5 seconds

        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                archiveMetrics();
            }
        }, 0, 24 * 60 * 60 * 1000); // Archive daily
    }

    private void updateMetrics() {
        double cpuUsage = SystemMetrics.getCpuUsage();
        long usedMemory = SystemMetrics.getUsedMemory();
        long totalMemory = SystemMetrics.getTotalMemory();
        long usedDiskSpace = SystemMetrics.getUsedDiskSpace();
        long totalDiskSpace = SystemMetrics.getTotalDiskSpace();

        cpuLabel.setText("CPU Usage: " + cpuUsage + "%");
        memoryLabel.setText("Memory Usage: " + usedMemory + " / " + totalMemory + " bytes");
        diskLabel.setText("Disk Usage: " + usedDiskSpace + " / " + totalDiskSpace + " bytes");
    }

    private void archiveMetrics() {
        double cpuUsage = SystemMetrics.getCpuUsage();
        long usedMemory = SystemMetrics.getUsedMemory();
        long totalMemory = SystemMetrics.getTotalMemory();
        long usedDiskSpace = SystemMetrics.getUsedDiskSpace();
        long totalDiskSpace = SystemMetrics.getTotalDiskSpace();

        DatabaseManager.archiveMetrics(cpuUsage, usedMemory, totalMemory, usedDiskSpace, totalDiskSpace);
    }

    public static void main(String[] args) {
        DatabaseManager.createTable();
        launch(args);
    }
}