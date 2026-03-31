import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class StockTradingSystem {
    public static void main(String[] args) {
        // Create a blocking queue to store trade orders
        BlockingQueue<TradeOrder> tradeOrders = new LinkedBlockingQueue<>();

        // Create and start multiple producer threads
        for (int i = 0; i < 5; i++) {
            Thread producerThread = new Thread(new TradeOrderProducer(tradeOrders));
            producerThread.start();
        }

        // Create and start multiple consumer threads
        for (int i = 0; i < 3; i++) {
            Thread consumerThread = new Thread(new TradeOrderConsumer(tradeOrders));
            consumerThread.start();
        }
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
}

class TradeOrderProducer implements Runnable {
    private BlockingQueue<TradeOrder> tradeOrders;

    public TradeOrderProducer(BlockingQueue<TradeOrder> tradeOrders) {
        this.tradeOrders = tradeOrders;
    }

    @Override
    public void run() {
        while (true) {
            // Generate a trade order
            TradeOrder tradeOrder = generateTradeOrder();

            // Add the trade order to the queue
            try {
                tradeOrders.put(tradeOrder);
                System.out.println("Produced trade order: " + tradeOrder.getStockSymbol() + " " + tradeOrder.getQuantity() + " " + tradeOrder.getPrice());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // Sleep for a random time
            try {
                TimeUnit.MILLISECONDS.sleep((long) (Math.random() * 1000));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private TradeOrder generateTradeOrder() {
        String stockSymbol = "AAPL";
        int quantity = (int) (Math.random() * 100);
        double price = Math.random() * 100;
        return new TradeOrder(stockSymbol, quantity, price);
    }
}

class TradeOrderConsumer implements Runnable {
    private BlockingQueue<TradeOrder> tradeOrders;

    public TradeOrderConsumer(BlockingQueue<TradeOrder> tradeOrders) {
        this.tradeOrders = tradeOrders;
    }

    @Override
    public void run() {
        while (true) {
            // Take a trade order from the queue
            try {
                TradeOrder tradeOrder = tradeOrders.take();
                System.out.println("Consumed trade order: " + tradeOrder.getStockSymbol() + " " + tradeOrder.getQuantity() + " " + tradeOrder.getPrice());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // Process the trade order
            processTradeOrder();

            // Sleep for a random time
            try {
                TimeUnit.MILLISECONDS.sleep((long) (Math.random() * 1000));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void processTradeOrder() {
        // Simulate processing time
        try {
            TimeUnit.MILLISECONDS.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}