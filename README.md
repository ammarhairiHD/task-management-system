Task Management Concurrency Simulation (Phase 1)

Overview
This module is a beginner-friendly Java concurrency simulation based on a task pipeline:
1) Intake -> 2) Validation -> 3) Worker Processing -> 4) Completion

It demonstrates:
- Producer-consumer flow with BlockingQueue
- Multiple worker threads processing in parallel
- Priority-based scheduling using PriorityBlockingQueue
- Dual intake modes: random stress-test and manual JSON input
- Periodic queue status reporting
- Shared state tracking with ConcurrentHashMap and AtomicInteger
- Desktop UI dashboard using Java Swing

Project Structure
- src/TaskCoordinator.java
- src/TaskDashboardApp.java
- src/TaskItem.java
- src/TaskStatus.java
- src/TaskIntakeThread.java
- src/TaskJsonIntakeThread.java
- src/TaskJsonLoader.java
- src/TaskValidatorThread.java
- src/TaskWorkerThread.java
- src/TaskCompletionThread.java
- src/TaskStatusThread.java

How to Run
From this folder (task-management):

mkdir -p out
javac -d out src/*.java

Alternative (if you are inside src):
javac -d out *.java

Random stress-test mode (default):
java -cp out TaskCoordinator

Manual JSON mode (sample file):
java -cp out TaskCoordinator --mode=manual --json=data/tasks.json --duration=20

Manual JSON mode (if you run from src):
java -cp out TaskCoordinator --mode=manual --json=../data/tasks.json --duration=20

Desktop UI mode (Swing):
java -cp out TaskDashboardApp

JSON task format:
[
	{ "title": "Task title", "priority": 1, "estimatedMs": 1500 }
]

Notes:
- priority uses 1 to 5 (5 is highest)
- estimatedMs is simulated processing time in milliseconds
- duration is minimum 5 seconds

What We Should See:
- Incoming tasks generated continuously (random mode)
- Or tasks loaded from JSON (manual mode)
- Validator moving tasks to ready queue
- Ammar and Mira processing tasks concurrently
- Completion thread finalizing tasks
- Status report every 3 seconds with queue sizes and completed count

In Desktop UI:
- Start or stop simulation from buttons
- Choose Random or Manual JSON mode
- Set runtime duration
- View queue metrics live (incoming, priority, completed, finalized, tracked)
- See all tasks and their current status in a table

Next Planned Step (Phase 3)
- Add retry and failure simulation
- Add deadline monitoring thread
- Add starvation prevention via aging
