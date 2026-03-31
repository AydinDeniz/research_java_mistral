import java.util.Random;

public class MarketData {
    private String symbol;
    private double price;
    private long timestamp;

    public MarketData(String symbol, double price, long timestamp) {
        this.symbol = symbol;
        this.price = price;
        this.timestamp = timestamp;
    }

    public String getSymbol() {
        return symbol;
    }

    public double getPrice() {
        return price;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public static MarketData generateRandomData(String symbol) {
        Random random = new Random();
        double price = 100 + random.nextDouble() * 10;
        long timestamp = System.currentTimeMillis();
        return new MarketData(symbol, price, timestamp);
    }
}
import java.util.List;

public class SimpleStrategy {
    private double buyThreshold;
    private double sellThreshold;

    public SimpleStrategy(double buyThreshold, double sellThreshold) {
        this.buyThreshold = buyThreshold;
        this.sellThreshold = sellThreshold;
    }

    public void backtest(List<MarketData> data) {
        boolean holding = false;
        double capital = 1000;
        double shares = 0;

        for (MarketData marketData : data) {
            if (marketData.getPrice() < buyThreshold && !holding) {
                shares = capital / marketData.getPrice();
                capital = 0;
                holding = true;
                System.out.println("Buy at " + marketData.getPrice());
            } else if (marketData.getPrice() > sellThreshold && holding) {
                capital = shares * marketData.getPrice();
                shares = 0;
                holding = false;
                System.out.println("Sell at " + marketData.getPrice());
            }
        }

        System.out.println("Final capital: " + capital);
    }
}
public class OrderExecution {
    public void executeOrder(String symbol, double price, int quantity) {
        System.out.println("Executing order for " + symbol + " at price " + price + " with quantity " + quantity);
    }
}
public class RiskManagement {
    private double maxLoss;

    public RiskManagement(double maxLoss) {
        this.maxLoss = maxLoss;
    }

    public boolean checkRisk(double currentLoss) {
        return currentLoss < maxLoss;
    }
}
import java.util.HashMap;
import java.util.Map;

public class PortfolioRebalancing {
    private Map<String, Double> targetAllocation;
    private Map<String, Double> currentAllocation;

    public PortfolioRebalancing(Map<String, Double> targetAllocation) {
        this.targetAllocation = targetAllocation;
        this.currentAllocation = new HashMap<>();
    }

    public void rebalance(Map<String, Double> currentPrices) {
        double totalValue = 0;
        for (String symbol : currentPrices.keySet()) {
            totalValue += currentPrices.get(symbol) * currentAllocation.getOrDefault(symbol, 0.0);
        }

        for (String symbol : currentPrices.keySet()) {
            double targetValue = totalValue * targetAllocation.getOrDefault(symbol, 0.0);
            double currentValue = currentPrices.get(symbol) * currentAllocation.getOrDefault(symbol, 0.0);

            if (currentValue < targetValue) {
                double quantity = (targetValue - currentValue) / currentPrices.get(symbol);
                System.out.println("Buy " + quantity + " shares of " + symbol);
            } else if (currentValue > targetValue) {
                double quantity = (currentValue - targetValue) / currentPrices.get(symbol);
                System.out.println("Sell " + quantity + " shares of " + symbol);
            }
        }
    }
}
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        // Generate random market data
        List<MarketData> data = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            data.add(MarketData.generateRandomData("AAPL"));
        }

        // Backtest strategy
        SimpleStrategy strategy = new SimpleStrategy(105, 110);
        strategy.backtest(data);

        // Risk management
        RiskManagement riskManagement = new RiskManagement(50);
        boolean isSafe = riskManagement.checkRisk(40);
        System.out.println("Is the risk safe? " + isSafe);

        // Portfolio rebalancing
        Map<String, Double> targetAllocation = new HashMap<>();
        targetAllocation.put("AAPL", 0.5);
        targetAllocation.put("GOOG", 0.5);

        PortfolioRebalancing portfolioRebalancing = new PortfolioRebalancing(targetAllocation);
        Map<String, Double> currentPrices = new HashMap<>();
        currentPrices.put("AAPL", 150.0);
        currentPrices.put("GOOG", 2000.0);

        portfolioRebalancing.rebalance(currentPrices);
    }
}
