import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class DataLoader implements Runnable {
    private final BlockingQueue<String> queue;
    private final String dataSource;

    public DataLoader(BlockingQueue<String> queue, String dataSource) {
        this.queue = queue;
        this.dataSource = dataSource;
    }

    @Override
    public void run() {
        try {
            // Simulate loading data from a data source
            for (int i = 0; i < 100; i++) {
                String data = "Data " + i + " from " + dataSource;
                queue.put(data);
                Thread.sleep(100); // Simulate delay
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
import java.util.concurrent.BlockingQueue;

public class DataProcessor implements Runnable {
    private final BlockingQueue<String> queue;

    public DataProcessor(BlockingQueue<String> queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        try {
            while (true) {
                String data = queue.take();
                // Process the data
                System.out.println("Processing: " + data);
                Thread.sleep(200); // Simulate processing delay
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DataPipelineManager {
    private final BlockingQueue<String> queue = new LinkedBlockingQueue<>();
    private final ExecutorService executorService;

    public DataPipelineManager(int numLoaders, int numProcessors) {
        executorService = Executors.newFixedThreadPool(numLoaders + numProcessors);

        for (int i = 0; i < numLoaders; i++) {
            DataLoader loader = new DataLoader(queue, "Source " + i);
            executorService.submit(loader);
        }

        for (int i = 0; i < numProcessors; i++) {
            DataProcessor processor = new DataProcessor(queue);
            executorService.submit(processor);
        }
    }

    public void shutdown() {
        executorService.shutdown();
    }

    public static void main(String[] args) {
        DataPipelineManager manager = new DataPipelineManager(3, 5);

        // Run the pipeline for a specific duration
        try {
            Thread.sleep(10000); // Run for 10 seconds
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        manager.shutdown();
    }
}