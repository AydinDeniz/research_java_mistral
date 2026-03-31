14
import java.util.ArrayList;
import java.util.List;

public class TradingSimulator {

    public static void main(String[] args) {
        MarketData marketData = new MarketData();
        marketData.loadHistoricalData();

        List<Trade> trades = new ArrayList<>();
        Strategy strategy = new MovingAverageStrategy(marketData);

        for (int i = 0; i < marketData.getSize(); i++) {
            Trade trade = strategy.execute(i);
            if (trade != null) {
                trades.add(trade);
            }
        }

        PerformanceEvaluator evaluator = new PerformanceEvaluator(trades);
        evaluator.printStatistics();

        DataVisualizer visualizer = new DataVisualizer(marketData, trades);
        visualizer.plotData();
    }
}

class MarketData {
    private List<Double> prices;

    public MarketData() {
        prices = new ArrayList<>();
    }

    public void loadHistoricalData() {
        // Load historical market data
        prices.add(100.0);
        prices.add(105.0);
        prices.add(110.0);
        prices.add(107.0);
        prices.add(115.0);
    }

    public int getSize() {
        return prices.size();
    }

    public double getPrice(int index) {
        return prices.get(index);
    }
}

class Trade {
    private int index;
    private double price;
    private boolean isBuy;

    public Trade(int index, double price, boolean isBuy) {
        this.index = index;
        this.price = price;
        this.isBuy = isBuy;
    }

    public int getIndex() {
        return index;
    }

    public double getPrice() {
        return price;
    }

    public boolean isBuy() {
        return isBuy;
    }
}

interface Strategy {
    Trade execute(int index);
}

class MovingAverageStrategy implements Strategy {
    private MarketData marketData;
    private int windowSize;

    public MovingAverageStrategy(MarketData marketData) {
        this.marketData = marketData;
        this.windowSize = 3;
    }

    @Override
    public Trade execute(int index) {
        if (index < windowSize) {
            return null;
        }

        double average = calculateMovingAverage(index);
        double currentPrice = marketData.getPrice(index);

        if (currentPrice > average) {
            return new Trade(index, currentPrice, true);
        } else if (currentPrice < average) {
            return new Trade(index, currentPrice, false);
        }

        return null;
    }

    private double calculateMovingAverage(int index) {
        double sum = 0;
        for (int i = index - windowSize; i < index; i++) {
            sum += marketData.getPrice(i);
        }
        return sum / windowSize;
    }
}

class PerformanceEvaluator {
    private List<Trade> trades;

    public PerformanceEvaluator(List<Trade> trades) {
        this.trades = trades;
    }

    public void printStatistics() {
        double totalProfit = 0;
        int totalTrades = trades.size();

        for (int i = 0; i < totalTrades; i++) {
            Trade trade = trades.get(i);
            if (i > 0) {
                Trade previousTrade = trades.get(i - 1);
                if (trade.isBuy() && !previousTrade.isBuy()) {
                    totalProfit += trade.getPrice() - previousTrade.getPrice();
                } else if (!trade.isBuy() && previousTrade.isBuy()) {
                    totalProfit += previousTrade.getPrice() - trade.getPrice();
                }
            }
        }

        System.out.println("Total Trades: " + totalTrades);
        System.out.println("Total Profit: " + totalProfit);
    }
}

class DataVisualizer {
    private MarketData marketData;
    private List<Trade> trades;

    public DataVisualizer(MarketData marketData, List<Trade> trades) {
        this.marketData = marketData;
        this.trades = trades;
    }

    public void plotData() {
        // Plot market data and trades
        System.out.println("Plotting data...");
        for (int i = 0; i < marketData.getSize(); i++) {
            System.out.println("Index: " + i + ", Price: " + marketData.getPrice(i));
        }
        for (Trade trade : trades) {
            System.out.println("Trade at Index: " + trade.getIndex() + ", Price: " + trade.getPrice() + ", Type: " + (trade.isBuy() ? "Buy" : "Sell"));
        }
    }
}