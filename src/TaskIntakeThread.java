import java.util.Random;

public class TaskIntakeThread implements Runnable {
    // Add or remove items here to customize random task names.
    private static final String[] TASK_TITLE_POOL = {
        "Workout",
        "Basuh Pinggan",
        "Solat",
        "Beli barang basah",
        "Buat Assignment",
        "Lipat Baju",
        "Pakai Skincare",
        "Sambung baca buku chap 5"
    };

    private final TaskCoordinator coordinator;
    private final Random random;
    private int taskIdCounter;

    public TaskIntakeThread(TaskCoordinator coordinator) {
        this.coordinator = coordinator;
        this.random = new Random();
        this.taskIdCounter = 1;
    }

    @Override
    public void run() {
        while (coordinator.isRunning() && !Thread.currentThread().isInterrupted()) {
            try {
                int id = taskIdCounter++;
                int priority = 1 + random.nextInt(5);
                int estimatedMs = 500 + random.nextInt(2500);
                String baseTitle = TASK_TITLE_POOL[random.nextInt(TASK_TITLE_POOL.length)];
                TaskItem item = new TaskItem(id, baseTitle + " #" + id, priority, estimatedMs);

                coordinator.tasksById.put(item.getId(), item);
                coordinator.incomingQueue.put(item);

                Thread.sleep(300);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}