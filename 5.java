import java.util.ArrayList;
import java.util.List;

// Market data class
class MarketData {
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
}

// Trading strategy interface
interface TradingStrategy {
    void onMarketData(MarketData marketData);
}

// Example trading strategy
class MeanReversionStrategy implements TradingStrategy {
    private double shortWindow;
    private double longWindow;
    private List<MarketData> marketDataList;

    public MeanReversionStrategy(double shortWindow, double longWindow) {
        this.shortWindow = shortWindow;
        this.longWindow = longWindow;
        this.marketDataList = new ArrayList<>();
    }

    @Override
    public void onMarketData(MarketData marketData) {
        marketDataList.add(marketData);
        if (marketDataList.size() > longWindow) {
            marketDataList.remove(0);
        }
        double shortAverage = calculateAverage(marketDataList, shortWindow);
        double longAverage = calculateAverage(marketDataList, longWindow);
        if (shortAverage > longAverage) {
            System.out.println("Buy signal");
        } else if (shortAverage < longAverage) {
            System.out.println("Sell signal");
        }
    }

    private double calculateAverage(List<MarketData> marketDataList, double window) {
        double sum = 0;
        for (int i = marketDataList.size() - (int) window; i < marketDataList.size(); i++) {
            sum += marketDataList.get(i).getPrice();
        }
        return sum / window;
    }
}

// Risk management class
class RiskManagement {
    private double stopLoss;
    private double takeProfit;

    public RiskManagement(double stopLoss, double takeProfit) {
        this.stopLoss = stopLoss;
        this.takeProfit = takeProfit;
    }

    public void manageRisk(MarketData marketData, TradingStrategy tradingStrategy) {
        if (marketData.getPrice() < stopLoss) {
            System.out.println("Stop loss triggered");
        } else if (marketData.getPrice() > takeProfit) {
            System.out.println("Take profit triggered");
        }
    }
}

// Portfolio rebalancing class
class PortfolioRebalancing {
    private List<String> symbols;
    private List<Double> weights;

    public PortfolioRebalancing(List<String> symbols, List<Double> weights) {
        this.symbols = symbols;
        this.weights = weights;
    }

    public void rebalancePortfolio(List<MarketData> marketDataList) {
        for (int i = 0; i < symbols.size(); i++) {
            MarketData marketData = marketDataList.get(i);
            double weight = weights.get(i);
            if (marketData.getPrice() * weight > 10000) {
                System.out.println("Rebalance portfolio");
            }
        }
    }
}

public class AlgorithmicTradingSystem {
    public static void main(String[] args) {
        TradingStrategy tradingStrategy = new MeanReversionStrategy(10, 20);
        RiskManagement riskManagement = new RiskManagement(50, 100);
        PortfolioRebalancing portfolioRebalancing = new PortfolioRebalancing(Arrays.asList("AAPL", "GOOG"), Arrays.asList(0.5, 0.5));

        MarketData marketData = new MarketData("AAPL", 75, System.currentTimeMillis());
        tradingStrategy.onMarketData(marketData);
        riskManagement.manageRisk(marketData, tradingStrategy);

        List<MarketData> marketDataList = Arrays.asList(new MarketData("AAPL", 75, System.currentTimeMillis()), new MarketData("GOOG", 100, System.currentTimeMillis()));
        portfolioRebalancing.rebalancePortfolio(marketDataList);
    }
}