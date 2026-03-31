55
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class TaskScheduler {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java TaskScheduler <config-file>");
            return;
        }

        String configFile = args[0];
        List<TaskConfig> tasks = readConfig(configFile);
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(tasks.size());
        Logger logger = setupLogger();

        for (TaskConfig task : tasks) {
            scheduler.scheduleAtFixedRate(() -> {
                try {
                    TaskResult result = task.getTask().execute();
                    logger.info("Task " + task.getName() + " executed successfully: " + result.getResult());
                } catch (Exception e) {
                    logger.severe("Task " + task.getName() + " failed: " + e.getMessage());
                }
            }, 0, task.getInterval(), TimeUnit.SECONDS);
        }
    }

    private static List<TaskConfig> readConfig(String configFile) {
        try (FileReader reader = new FileReader(configFile)) {
            Type listType = new TypeToken<List<TaskConfig>>() {}.getType();
            return new Gson().fromJson(reader, listType);
        } catch (IOException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    private static Logger setupLogger() {
        Logger logger = Logger.getLogger("TaskSchedulerLogger");
        try {
            FileHandler fileHandler = new FileHandler("task_scheduler.log", 1024 * 1024, 5, true);
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
            logger.setLevel(Level.INFO);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return logger;
    }
}

class TaskConfig {
    private String name;
    private long interval;
    private Task task;

    public String getName() {
        return name;
    }

    public long getInterval() {
        return interval;
    }

    public Task getTask() {
        return task;
    }
}

interface Task {
    TaskResult execute() throws Exception;
}

class TaskResult {
    private String result;

    public TaskResult(String result) {
        this.result = result;
    }

    public String getResult() {
        return result;
    }
}

class ExampleTask implements Task {
    @Override
    public TaskResult execute() throws Exception {
        // Simulate task execution
        return new TaskResult("Task executed successfully");
    }
}

class TaskConfigExample {
    public static void main(String[] args) {
        TaskConfig config = new TaskConfig();
        config.setName("ExampleTask");
        config.setInterval(60);
        config.setTask(new ExampleTask());

        Gson gson = new Gson();
        String json = gson.toJson(config);
        System.out.println(json);
    }
}

class TaskSchedulerApp {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java TaskSchedulerApp <config-file>");
            return;
        }

        String configFile = args[0];
        List<TaskConfig> tasks = readConfig(configFile);
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(tasks.size());
        Logger logger = setupLogger();

        for (TaskConfig task : tasks) {
            scheduler.scheduleAtFixedRate(() -> {
                try {
                    TaskResult result = task.getTask().execute();
                    logger.info("Task " + task.getName() + " executed successfully: " + result.getResult());
                } catch (Exception e) {
                    logger.severe("Task " + task.getName() + " failed: " + e.getMessage());
                }
            }, 0, task.getInterval(), TimeUnit.SECONDS);
        }
    }

    private static List<TaskConfig> readConfig(String configFile) {
        try (FileReader reader = new FileReader(configFile)) {
            Type listType = new TypeToken<List<TaskConfig>>() {}.getType();
            return new Gson().fromJson(reader, listType);
        } catch (IOException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    private static Logger setupLogger() {
        Logger logger = Logger.getLogger("TaskSchedulerAppLogger");
        try {
            FileHandler fileHandler = new FileHandler("task_scheduler_app.log", 1024 * 1024, 5, true);
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
            logger.setLevel(Level.INFO);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return logger;
    }
}

class TaskSchedulerExample {
    public static void main(String[] args) {
        TaskConfig config = new TaskConfig();
        config.setName("ExampleTask");
        config.setInterval(60);
        config.setTask(new ExampleTask());

        Gson gson = new Gson();
        String json = gson.toJson(config);
        System.out.println(json);
    }
}

class TaskSchedulerLogger {
    private static final Logger logger = Logger.getLogger("TaskSchedulerLogger");

    static {
        try {
            FileHandler fileHandler = new FileHandler("task_scheduler.log", 1024 * 1024, 5, true);
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
            logger.setLevel(Level.INFO);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void logInfo(String message) {
        logger.info(message);
    }

    public static void logSevere(String message) {
        logger.severe(message);
    }
}

class TaskSchedulerConfig {
    private String name;
    private long interval;
    private Task task;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getInterval() {
        return interval;
    }

    public void setInterval(long interval) {
        this.interval = interval;
    }

    public Task getTask() {
        return task;
    }

    public void setTask(Task task) {
        this.task = task;
    }
}

class TaskSchedulerExampleApp {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java TaskSchedulerExampleApp <config-file>");
            return;
        }

        String configFile = args[0];
        List<TaskSchedulerConfig> tasks = readConfig(configFile);
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(tasks.size());

        for (TaskSchedulerConfig task : tasks) {
            scheduler.scheduleAtFixedRate(() -> {
                try {
                    TaskResult result = task.getTask().execute();
                    TaskSchedulerLogger.logInfo("Task " + task.getName() + " executed successfully: " + result.getResult());
                } catch (Exception e) {
                    TaskSchedulerLogger.logSevere("Task " + task.getName() + " failed: " + e.getMessage());
                }
            }, 0, task.getInterval(), TimeUnit.SECONDS);
        }
    }

    private static List<TaskSchedulerConfig> readConfig(String configFile) {
        try (FileReader reader = new FileReader(configFile)) {
            Type listType = new TypeToken<List<TaskSchedulerConfig>>() {}.getType();
            return new Gson().fromJson(reader, listType);
        } catch (IOException e) {
            e.printStackTrace();
            return List.of();
        }
    }
}