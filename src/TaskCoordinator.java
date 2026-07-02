import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class TaskCoordinator {
    private static final String DEFAULT_JSON_PATH = "data/tasks.json";
    private static final int DEFAULT_RUNTIME_SECONDS = 20;
    private static final int WORKER_COUNT = 2;

    public final BlockingQueue<TaskItem> incomingQueue;
    public final BlockingQueue<TaskItem> readyQueue;
    public final BlockingQueue<TaskItem> completedQueue;
    public final ConcurrentHashMap<Integer, TaskItem> tasksById;
    public final AtomicInteger completedCount;

    private volatile ExecutorService threadPool;
    private volatile boolean running;

    public TaskCoordinator() {
        this.incomingQueue = new LinkedBlockingQueue<>();
        this.readyQueue = new PriorityBlockingQueue<>(32, Comparator
            .comparingInt(TaskItem::getPriority).reversed()
            .thenComparingInt(TaskItem::getId));
        this.completedQueue = new LinkedBlockingQueue<>();
        this.tasksById = new ConcurrentHashMap<>();
        this.completedCount = new AtomicInteger(0);
        this.running = false;
    }

    public synchronized void startSimulation(boolean manualMode, String jsonPath, int durationSeconds) {
        runSimulation(manualMode, jsonPath, durationSeconds, true);
    }

    public synchronized boolean startSimulationAsync(boolean manualMode, String jsonPath, int durationSeconds, boolean daemon) {
        if (running) {
            return false;
        }

        Thread launcher = new Thread(() -> runSimulation(manualMode, jsonPath, durationSeconds, false), "simulation-launcher");
        launcher.setDaemon(daemon);
        launcher.start();
        return true;
    }

    public synchronized void stopSimulation() {
        running = false;
        if (threadPool != null) {
            threadPool.shutdownNow();
            try {
                threadPool.awaitTermination(2, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            threadPool = null;
        }
    }

    public boolean isRunning() {
        return running;
    }

    public int getIncomingQueueSize() {
        return incomingQueue.size();
    }

    public int getPriorityQueueSize() {
        return readyQueue.size();
    }

    public int getCompletedQueueSize() {
        return completedQueue.size();
    }

    public int getCompletedCount() {
        return completedCount.get();
    }

    public int getTrackedTaskCount() {
        return tasksById.size();
    }

    public List<TaskItem> getTasksSnapshot() {
        List<TaskItem> snapshot = new ArrayList<>(tasksById.values());
        snapshot.sort(Comparator.comparingInt(TaskItem::getId));
        return snapshot;
    }

    private synchronized void runSimulation(boolean manualMode, String jsonPath, int durationSeconds, boolean blockingCall) {
        if (running) {
            return;
        }

        resetState();
        running = true;
        int safeDuration = Math.max(5, durationSeconds);
        String safeJsonPath = (jsonPath == null || jsonPath.isBlank()) ? DEFAULT_JSON_PATH : jsonPath;

        threadPool = Executors.newFixedThreadPool(6);
        threadPool.execute(manualMode ? new TaskJsonIntakeThread(this, safeJsonPath) : new TaskIntakeThread(this));
        threadPool.execute(new TaskValidatorThread(this));
        threadPool.execute(new TaskWorkerThread(this, "Ammar"));
        threadPool.execute(new TaskWorkerThread(this, "Mira"));
        threadPool.execute(new TaskCompletionThread(this));
        threadPool.execute(new TaskStatusThread(this));

        long deadline = System.currentTimeMillis() + safeDuration * 1000L;
        try {
            while (running && System.currentTimeMillis() < deadline) {
                Thread.sleep(250);
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } finally {
            stopSimulation();
        }
    }

    private void resetState() {
        incomingQueue.clear();
        readyQueue.clear();
        completedQueue.clear();
        tasksById.clear();
        completedCount.set(0);
    }

    public static void main(String[] args) {
        boolean manualMode = false;
        String jsonPath = DEFAULT_JSON_PATH;
        int durationSeconds = DEFAULT_RUNTIME_SECONDS;

        for (String arg : args) {
            if (arg.equalsIgnoreCase("--mode=manual")) {
                manualMode = true;
            } else if (arg.startsWith("--json=")) {
                jsonPath = arg.substring("--json=".length());
            } else if (arg.startsWith("--duration=")) {
                try {
                    durationSeconds = Integer.parseInt(arg.substring("--duration=".length()));
                } catch (NumberFormatException ignored) {
                    durationSeconds = DEFAULT_RUNTIME_SECONDS;
                }
            }
        }

        TaskCoordinator coordinator = new TaskCoordinator();
        coordinator.startSimulation(manualMode, jsonPath, durationSeconds);
    }
}