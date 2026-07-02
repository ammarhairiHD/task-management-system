public class TaskItem {
    private final int id;
    private final String title;
    private final int priority;
    private final int estimatedMs;
    private volatile TaskStatus status;
    private volatile String assignedWorker;

    public TaskItem(int id, String title, int priority, int estimatedMs) {
        this.id = id;
        this.title = title == null ? "Untitled" : title;
        this.priority = Math.max(1, Math.min(5, priority));
        this.estimatedMs = Math.max(100, estimatedMs);
        this.status = TaskStatus.CREATED;
        this.assignedWorker = "-";
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getPriority() {
        return priority;
    }

    public int getEstimatedMs() {
        return estimatedMs;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public String getAssignedWorker() {
        return assignedWorker;
    }

    public void setAssignedWorker(String assignedWorker) {
        this.assignedWorker = assignedWorker == null ? "-" : assignedWorker;
    }

    @Override
    public String toString() {
        return String.format(
            "TaskItem{id=%d, title='%s', priority=%d, estimatedMs=%d, status=%s, worker=%s}",
            id,
            title,
            priority,
            estimatedMs,
            status,
            assignedWorker
        );
    }
}