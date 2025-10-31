package dou.demo.threads;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class SpaceThreadsSimulator {

    private static final int NUMBER_OF_SYSTEMS = 1000;

    // The task: simulates a 1-second network I/O call
    private void runDiagnostic(int systemId) {
        try {
            Thread.sleep(1000); // 1 second I/O wait
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void simulate() throws InterruptedException {
        simulateThreads();
        simulateVirtualThreads();
    }

    private void simulateThreads() throws InterruptedException {
        System.out.println("[REAL] Starting diagnostic with PLATFORM threads...");
        Instant start = Instant.now();

        // 1. Create a "heavy" thread pool, limited to 200 OS threads
        // This is our bottleneck.
        try (ExecutorService executor = Executors.newFixedThreadPool(200)) {

            // 2. Submit all 100,000 tasks
            for (int i = 0; i < NUMBER_OF_SYSTEMS; i++) {
                int id = i;
                executor.submit(() -> runDiagnostic(id));
            }

            // 3. Wait for all tasks to finish
            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.HOURS);
        }

        Instant finish = Instant.now();
        IO.println("[REAL] Diagnostic complete.");
        IO.println(String.format(">> Total time: %d seconds\n", Duration.between(start, finish).toSeconds()));
    }

    private void simulateVirtualThreads() throws InterruptedException {
        IO.println("[VIRTUAL] Starting diagnostic with VIRTUAL threads...");
        Instant start = Instant.now();

        // No pool, no bottleneck.
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {

            // 2. Submit all 100,000 tasks
            for (int i = 0; i < NUMBER_OF_SYSTEMS; i++) {
                int id = i;
                executor.submit(() -> runDiagnostic(id));
            }

            // 3. Wait for all tasks to finish
            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.HOURS);
        }

        Instant finish = Instant.now();
        IO.println("[VIRTUAL] Diagnostic complete.");
        IO.println(String.format(">> Total time: %d seconds\n", Duration.between(start, finish).toSeconds()));
    }

}
