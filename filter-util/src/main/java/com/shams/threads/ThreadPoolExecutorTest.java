package com.shams.threads;

import java.util.concurrent.*;

public class ThreadPoolExecutorTest {

  static ExecutorService executorService;
  static ScheduledExecutorService monitor;

  static {
    executorService = new ThreadPoolExecutor(
        80, // corePoolSize
        80, // maxPoolSize
        60L, TimeUnit.SECONDS,
        new LinkedBlockingQueue<>(1000), // bounded queue
        new ThreadPoolExecutor.CallerRunsPolicy()
    );

    monitor = Executors.newSingleThreadScheduledExecutor();
    monitor.scheduleAtFixedRate(() -> {
      ThreadPoolExecutor pool = (ThreadPoolExecutor) executorService;
      System.out.println(String.format(
          "Monitoring ThreadPoolExecutor - Active: %d, PoolSize: %d, Queue: %d, Completed: %d",
          pool.getActiveCount(),
          pool.getPoolSize(),
          pool.getQueue().size(),
          pool.getCompletedTaskCount()));
      System.out.println("Executor instance hash: " + System.identityHashCode(executorService));

      Thread.getAllStackTraces().keySet().stream()
          .filter(t -> t.getName().contains("pool"))
          .forEach(t -> System.out.println(String.format(
              "Thread [%s] - State: %s, Alive: %s",
              t.getName(), t.getState(), t.isAlive())));
    }, 0, 5, TimeUnit.SECONDS);
  }

  public static void main(String[] args) throws InterruptedException {

    // Submit some tasks
    for (int i = 0; i < 200; i++) {
      final int taskId = i;
      executorService.submit(() -> {
        System.out.println("Task " + taskId + " started by " + Thread.currentThread().getName());
        try {
          Thread.sleep(2000); // Simulate work
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
        System.out.println("Task " + taskId + " finished by " + Thread.currentThread().getName());
      });
    }

    // Allow tasks and monitoring to run for a while
    Thread.sleep(30000);

    // Shutdown
    executorService.shutdown();
    monitor.shutdown();
    executorService.awaitTermination(10, TimeUnit.SECONDS);
    monitor.awaitTermination(5, TimeUnit.SECONDS);
    System.out.println("All tasks completed and executor shut down.");
  }
}