// 83_TaskScheduler.java

import java.util.concurrent.*;

public class TaskScheduler {
    private final ScheduledExecutorService scheduler;

    public TaskScheduler() {
        this.scheduler = Executors.newScheduledThreadPool(10);
    }

    public void scheduleTask(Runnable task, long delay, TimeUnit unit) {
        scheduler.schedule(task, delay, unit);
    }

    public void scheduleTaskAtFixedRate(Runnable task, long initialDelay, long period, TimeUnit unit) {
        scheduler.scheduleAtFixedRate(task, initialDelay, period, unit);
    }

    public void scheduleTaskWithFixedDelay(Runnable task, long initialDelay, long delay, TimeUnit unit) {
        scheduler.scheduleWithFixedDelay(task, initialDelay, delay, unit);
    }

    public static void main(String[] args) {
        TaskScheduler scheduler = new TaskScheduler();

        Runnable task1 = () -> System.out.println("Task 1 executed");
        scheduler.scheduleTask(task1, 5, TimeUnit.SECONDS);

        Runnable task2 = () -> System.out.println("Task 2 executed");
        scheduler.scheduleTaskAtFixedRate(task2, 0, 2, TimeUnit.SECONDS);

        Runnable task3 = () -> System.out.println("Task 3 executed");
        scheduler.scheduleTaskWithFixedDelay(task3, 0, 3, TimeUnit.SECONDS);
    }

    public static class Task implements Runnable {
        private final String name;

        public Task(String name) {
            this.name = name;
        }

        @Override
        public void run() {
            System.out.println(name + " executed");
        }
    }

    public static void scheduleTask(TaskScheduler scheduler, Task task, long delay, TimeUnit unit) {
        scheduler.scheduleTask(task, delay, unit);
    }

    public static void scheduleTaskAtFixedRate(TaskScheduler scheduler, Task task, long initialDelay, long period, TimeUnit unit) {
        scheduler.scheduleTaskAtFixedRate(task, initialDelay, period, unit);
    }

    public static void scheduleTaskWithFixedDelay(TaskScheduler scheduler, Task task, long initialDelay, long delay, TimeUnit unit) {
        scheduler.scheduleTaskWithFixedDelay(task, initialDelay, delay, unit);
    }
}