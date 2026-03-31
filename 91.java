import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/maintenance")
public class MaintenanceController {

    private final Map<String, Runnable> taskMap = new HashMap<>();

    public MaintenanceController() {
        taskMap.put("clearCache", this::clearCache);
        taskMap.put("reindex", this::reindex);
        taskMap.put("runCommand", this::runCommand);
    }

    @PostMapping("/execute")
    public String executeTask(@RequestBody Map<String, String> payload) {
        String task = payload.get("task");
        if (task == null) {
            return "Task not specified";
        }

        Runnable operation = taskMap.get(task);
        if (operation == null) {
            return "Unknown task: " + task;
        }

        return executeOperation(operation);
    }

    private String executeOperation(Runnable operation) {
        // Simulate executing the operation and returning the output
        operation.run();
        return "Task executed successfully";
    }

    private void clearCache() {
        // Implement the clear cache logic here
        System.out.println("Clearing cache...");
    }

    private void reindex() {
        // Implement the reindex logic here
        System.out.println("Reindexing...");
    }

    private void runCommand() {
        // Implement the run command logic here
        System.out.println("Running command...");
    }
}
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MaintenanceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MaintenanceApplication.class, args);
    }
}