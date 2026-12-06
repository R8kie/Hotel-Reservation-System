package util;

import javax.swing.SwingUtilities;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Shahina MULTITHREADING with java.util.concurrent
 * Runs slow work (database queries) on a separate "db-worker" thread so the window never freezes,
 * then hands the result back to the Swing thread (Event Dispatch Thread).
 * ONE worker thread is used on purpose: all database calls run one after another,
 * so two threads never use the same SQLite connection at the same time (no synchronization bugs).
 */
public class BackgroundTask {
    private static final ExecutorService DB_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "db-worker");
        t.setDaemon(true);   // daemon thread will not keep the program alive after the window closes
        return t;
    });

    private BackgroundTask() { }

    /**
     * @param work      the slow job (runs in the background thread)
     * @param onSuccess receives the result (runs on the Swing thread, safe to touch GUI components)
     * @param onError   receives any exception (runs on the Swing thread)
     */
    public static <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onError) {
        DB_EXECUTOR.submit(() -> {
            try {
                T result = work.call();
                SwingUtilities.invokeLater(() -> onSuccess.accept(result));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> onError.accept(e));
            }
        });
    }

    /** Called when the window closes: finish pending jobs (max 2 seconds) before closing the database. */
    public static void shutdownAndWait() {
        DB_EXECUTOR.shutdown();
        try {
            DB_EXECUTOR.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
