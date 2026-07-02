import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TaskStatusThread implements Runnable {
    private final TaskCoordinator coordinator;
    private final ScheduledExecutorService scheduler;

    public TaskStatusThread(TaskCoordinator coordinator) {
        this.coordinator = coordinator;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "status-reporter");
            thread.setDaemon(true);
            return thread;
        });
    }

    @Override
    public void run() {
        scheduler.scheduleAtFixedRate(() -> {
            if (!coordinator.isRunning()) {
                return;
            }
            System.out.printf(
                "[status] incoming=%d priority=%d completedQueue=%d finalized=%d tracked=%d%n",
                coordinator.getIncomingQueueSize(),
                coordinator.getPriorityQueueSize(),
                coordinator.getCompletedQueueSize(),
                coordinator.getCompletedCount(),
                coordinator.getTrackedTaskCount()
            );
        }, 0, 3, TimeUnit.SECONDS);

        try {
            while (coordinator.isRunning() && !Thread.currentThread().isInterrupted()) {
                Thread.sleep(300);
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } finally {
            scheduler.shutdownNow();
        }
    }
}