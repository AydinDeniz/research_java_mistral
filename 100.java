100.
import java.io.*;
import java.util.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVWriter;

class LogEntry {
    String timestamp;
    String errorType;
    String server;

    public LogEntry(String timestamp, String errorType, String server) {
        this.timestamp = timestamp;
        this.errorType = errorType;
        this.server = server;
    }
}

class ErrorReport {
    String errorType;
    int count;

    public ErrorReport(String errorType, int count) {
        this.errorType = errorType;
        this.count = count;
    }
}

public class LogAnalyzer {
    public static void main(String[] args) throws IOException, ParseException {
        List<LogEntry> logs = readLogs("logs.txt");
        Map<String, Long> errorCounts = aggregateErrors(logs);

        exportToCSV(errorCounts, "error_report.csv");
        exportToJSON(errorCounts, "error_report.json");
    }

    private static List<LogEntry> readLogs(String filePath) throws IOException {
        List<LogEntry> logs = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                logs.add(new LogEntry(parts[0], parts[1], parts[2]));
            }
        }
        return logs;
    }

    private static Map<String, Long> aggregateErrors(List<LogEntry> logs) {
        return logs.stream()
                .collect(Collectors.groupingBy(log -> log.errorType, Collectors.counting()));
    }

    private static void exportToCSV(Map<String, Long> errorCounts, String filePath) throws IOException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(filePath))) {
            writer.writeNext(new String[]{"ErrorType", "Count"});
            for (Map.Entry<String, Long> entry : errorCounts.entrySet()) {
                writer.writeNext(new String[]{entry.getKey(), entry.getValue().toString()});
            }
        }
    }

    private static void exportToJSON(Map<String, Long> errorCounts, String filePath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        List<ErrorReport> reports = errorCounts.entrySet().stream()
                .map(e -> new ErrorReport(e.getKey(), e.getValue().intValue()))
                .collect(Collectors.toList());
        mapper.writeValue(new File(filePath), reports);
    }
}