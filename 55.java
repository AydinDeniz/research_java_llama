import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.util.StatusPrinter;

public class TaskScheduler {
    public static void main(String[] args) {
        // Load the JSON configuration file
        JSONParser parser = new JSONParser();
        try (FileReader reader = new FileReader("tasks.json")) {
            JSONObject config = (JSONObject) parser.parse(reader);

            // Create a ScheduledExecutorService instance
            ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(5);

            // Schedule tasks
            for (Object task : config.get("tasks")) {
                JSONObject taskConfig = (JSONObject) task;
                String taskName = (String) taskConfig.get("name");
                String taskClass = (String) taskConfig.get("class");
                long delay = (long) taskConfig.get("delay");
                long period = (long) taskConfig.get("period");

                // Create a task instance
                Task taskInstance = (Task) Class.forName(taskClass).newInstance();

                // Schedule the task
                scheduler.scheduleAtFixedRate(() -> {
                    try {
                        taskInstance.execute();
                    } catch (Exception e) {
                        System.out.println("Error executing task " + taskName + ": " + e.getMessage());
                    }
                }, delay, period, TimeUnit.SECONDS);
            }

            // Configure logging
            LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
            JoranConfigurator configurator = new JoranConfigurator();
            configurator.setContext(context);
            context.reset();

            try {
                configurator.doConfigure("logback.xml");
            } catch (JoranException e) {
                System.out.println("Error configuring logging: " + e.getMessage());
            }

            StatusPrinter.printInCaseOfErrorsOrWarnings(context);
        } catch (IOException | ParseException | InstantiationException | IllegalAccessException | ClassNotFoundException e) {
            System.out.println("Error loading configuration: " + e.getMessage());
        }
    }
}

interface Task {
    void execute() throws Exception;
}

class MyTask implements Task {
    @Override
    public void execute() throws Exception {
        // Task implementation
        System.out.println("Task executed");
    }
}