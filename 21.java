import java.util.concurrent.*;

public class BigDataProcessingFramework {
    private ExecutorService executorService;
    private CompletionService<String> completionService;

    public BigDataProcessingFramework(int numThreads) {
        executorService = Executors.newFixedThreadPool(numThreads);
        completionService = new ExecutorCompletionService<>(executorService);
    }

    public void processBigData(String[] data) {
        for (String datum : data) {
            completionService.submit(new DataProcessor(datum));
        }
    }

    public void shutDown() {
        executorService.shutdown();
        try {
            executorService.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private class DataProcessor implements Callable<String> {
        private String data;

        public DataProcessor(String data) {
            this.data = data;
        }

        @Override
        public String call() {
            // Process the data
            return data.toUpperCase();
        }
    }

    public static void main(String[] args) {
        BigDataProcessingFramework framework = new BigDataProcessingFramework(5);
        String[] data = {"hello", "world", "java", "concurrency", "big data"};
        framework.processBigData(data);
        framework.shutDown();
    }
}