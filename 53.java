53
import java.util.concurrent.*;

public class StockTradingSystem {

    public static void main(String[] args) {
        BlockingQueue<TradeOrder> tradeQueue = new LinkedBlockingQueue<>();

        // Create producer threads
        Thread producer1 = new Thread(new TradeOrderProducer(tradeQueue, "Producer 1"));
        Thread producer2 = new Thread(new TradeOrderProducer(tradeQueue, "Producer 2"));

        // Create consumer threads
        Thread consumer1 = new Thread(new TradeOrderConsumer(tradeQueue, "Consumer 1"));
        Thread consumer2 = new Thread(new TradeOrderConsumer(tradeQueue, "Consumer 2"));

        // Start producer threads
        producer1.start();
        producer2.start();

        // Start consumer threads
        consumer1.start();
        consumer2.start();
    }
}

class TradeOrder {
    private String stockSymbol;
    private int quantity;
    private double price;

    public TradeOrder(String stockSymbol, int quantity, double price) {
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.price = price;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return "TradeOrder{" +
                "stockSymbol='" + stockSymbol + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                '}';
    }
}

class TradeOrderProducer implements Runnable {
    private BlockingQueue<TradeOrder> tradeQueue;
    private String producerName;

    public TradeOrderProducer(BlockingQueue<TradeOrder> tradeQueue, String producerName) {
        this.tradeQueue = tradeQueue;
        this.producerName = producerName;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < 10; i++) {
                TradeOrder order = new TradeOrder("Stock" + i, i * 10, i * 100.0);
                tradeQueue.put(order);
                System.out.println(producerName + " produced: " + order);
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

class TradeOrderConsumer implements Runnable {
    private BlockingQueue<TradeOrder> tradeQueue;
    private String consumerName;

    public TradeOrderConsumer(BlockingQueue<TradeOrder> tradeQueue, String consumerName) {
        this.tradeQueue = tradeQueue;
        this.consumerName = consumerName;
    }

    @Override
    public void run() {
        try {
            while (true) {
                TradeOrder order = tradeQueue.take();
                processOrder(order);
                System.out.println(consumerName + " processed: " + order);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void processOrder(TradeOrder order) {
        // Simulate processing the trade order
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

class TradeLogger {
    public static void logTrade(TradeOrder order) {
        System.out.println("Logging trade: " + order);
    }
}

class TradeProcessor {
    public static void processTrade(TradeOrder order) {
        System.out.println("Processing trade: " + order);
    }
}

class TradeSimulator {
    public static void simulateTrade(TradeOrder order) {
        System.out.println("Simulating trade: " + order);
    }
}

class TradeOrderGenerator {
    public static TradeOrder generateOrder(String stockSymbol, int quantity, double price) {
        return new TradeOrder(stockSymbol, quantity, price);
    }
}

class TradeOrderHandler {
    public static void handleOrder(TradeOrder order) {
        System.out.println("Handling trade order: " + order);
    }
}

class TradeOrderQueue {
    private BlockingQueue<TradeOrder> queue;

    public TradeOrderQueue() {
        this.queue = new LinkedBlockingQueue<>();
    }

    public void addOrder(TradeOrder order) {
        try {
            queue.put(order);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public TradeOrder getOrder() {
        try {
            return queue.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
}

class TradeOrderManager {
    private TradeOrderQueue orderQueue;

    public TradeOrderManager() {
        this.orderQueue = new TradeOrderQueue();
    }

    public void submitOrder(TradeOrder order) {
        orderQueue.addOrder(order);
    }

    public void processOrders() {
        while (true) {
            TradeOrder order = orderQueue.getOrder();
            if (order != null) {
                handleOrder(order);
            }
        }
    }

    private void handleOrder(TradeOrder order) {
        System.out.println("Handling trade order: " + order);
    }
}