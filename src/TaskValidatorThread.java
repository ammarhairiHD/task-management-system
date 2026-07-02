import java.util.concurrent.TimeUnit;

public class TaskValidatorThread implements Runnable {
    private final TaskCoordinator coordinator;

    public TaskValidatorThread(TaskCoordinator coordinator) {
        this.coordinator = coordinator;
    }

    @Override
    public void run() {
        while (coordinator.isRunning() && !Thread.currentThread().isInterrupted()) {
            try {
                TaskItem item = coordinator.incomingQueue.poll(300, TimeUnit.MILLISECONDS);
                if (item == null) {
                    continue;
                }

                boolean valid = item.getPriority() >= 1 && item.getPriority() <= 5 && item.getEstimatedMs() > 0;
                if (!valid) {
                    item.setStatus(TaskStatus.FAILED);
                    coordinator.completedQueue.put(item);
                    continue;
                }

                item.setStatus(TaskStatus.VALIDATED);
                coordinator.readyQueue.put(item);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}