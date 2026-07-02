import java.io.IOException;
import java.util.List;

public class TaskJsonIntakeThread implements Runnable {
    private final TaskCoordinator coordinator;
    private final String jsonPath;

    public TaskJsonIntakeThread(TaskCoordinator coordinator, String jsonPath) {
        this.coordinator = coordinator;
        this.jsonPath = jsonPath;
    }

    @Override
    public void run() {
        try {
            List<TaskItem> tasks = TaskJsonLoader.loadTasks(jsonPath);
            for (TaskItem item : tasks) {
                if (!coordinator.isRunning() || Thread.currentThread().isInterrupted()) {
                    break;
                }
                coordinator.tasksById.put(item.getId(), item);
                coordinator.incomingQueue.put(item);
                Thread.sleep(100);
            }
        } catch (IOException ex) {
            System.err.println("Failed to load JSON tasks from: " + jsonPath);
            System.err.println(ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}