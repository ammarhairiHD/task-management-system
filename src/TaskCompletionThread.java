import java.util.concurrent.TimeUnit;

public class TaskCompletionThread implements Runnable {
    private final TaskCoordinator coordinator;

    public TaskCompletionThread(TaskCoordinator coordinator) {
        this.coordinator = coordinator;
    }

    @Override
    public void run() {
        while (coordinator.isRunning() && !Thread.currentThread().isInterrupted()) {
            try {
                TaskItem item = coordinator.completedQueue.poll(300, TimeUnit.MILLISECONDS);
                if (item == null) {
                    continue;
                }
                if (item.getStatus() == TaskStatus.COMPLETED || item.getStatus() == TaskStatus.FAILED) {
                    coordinator.completedCount.incrementAndGet();
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}