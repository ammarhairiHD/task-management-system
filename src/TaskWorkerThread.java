import java.util.concurrent.TimeUnit;

public class TaskWorkerThread implements Runnable {
    private final TaskCoordinator coordinator;
    private final String workerName;

    public TaskWorkerThread(TaskCoordinator coordinator, String workerName) {
        this.coordinator = coordinator;
        this.workerName = workerName;
    }

    @Override
    public void run() {
        while (coordinator.isRunning() && !Thread.currentThread().isInterrupted()) {
            try {
                TaskItem item = coordinator.readyQueue.poll(300, TimeUnit.MILLISECONDS);
                if (item == null) {
                    continue;
                }

                item.setAssignedWorker(workerName);
                item.setStatus(TaskStatus.IN_PROGRESS);

                Thread.sleep(item.getEstimatedMs());

                item.setStatus(TaskStatus.COMPLETED);
                coordinator.completedQueue.put(item);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}