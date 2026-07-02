import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

public class TaskDashboardApp {
    private final TaskCoordinator coordinator;
    private JFrame frame;
    private JComboBox<String> modeBox;
    private JTextField jsonPathField;
    private JSpinner durationSpinner;
    private JButton startButton;
    private JButton stopButton;
    private JLabel systemStateValue;
    private JLabel incomingValue;
    private JLabel priorityValue;
    private JLabel completedQueueValue;
    private JLabel finalizedValue;
    private JLabel trackedValue;
    private DefaultTableModel tableModel;

    public TaskDashboardApp() {
        this.coordinator = new TaskCoordinator();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TaskDashboardApp().buildAndShow());
    }

    private void buildAndShow() {
        frame = new JFrame("Task Dashboard");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(8, 8));
        frame.setMinimumSize(new Dimension(960, 620));

        frame.add(buildControlPanel(), BorderLayout.NORTH);
        frame.add(buildMetricsPanel(), BorderLayout.WEST);
        frame.add(buildTaskTablePanel(), BorderLayout.CENTER);

        Timer timer = new Timer(700, this::lambda$buildAndShow$0);
        timer.start();

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 4, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        modeBox = new JComboBox<>(new String[] {"Random", "Manual JSON"});
        jsonPathField = new JTextField("data/tasks.json");
        durationSpinner = new JSpinner(new SpinnerNumberModel(20, 5, 300, 1));
        startButton = new JButton("Start");
        stopButton = new JButton("Stop");
        stopButton.setEnabled(false);

        startButton.addActionListener(this::lambda$buildControlPanel$0);
        stopButton.addActionListener(this::lambda$buildControlPanel$1);
        modeBox.addActionListener(this::lambda$buildControlPanel$2);

        panel.add(new JLabel("Mode", SwingConstants.LEFT));
        panel.add(new JLabel("JSON Path", SwingConstants.LEFT));
        panel.add(new JLabel("Duration (s)", SwingConstants.LEFT));
        panel.add(new JLabel("Actions", SwingConstants.LEFT));

        panel.add(modeBox);
        panel.add(jsonPathField);
        panel.add(durationSpinner);

        JPanel buttonWrap = new JPanel(new GridLayout(1, 2, 6, 6));
        buttonWrap.add(startButton);
        buttonWrap.add(stopButton);
        panel.add(buttonWrap);

        jsonPathField.setEnabled(false);
        return panel;
    }

    private JPanel buildMetricsPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("System Metrics"));
        panel.setPreferredSize(new Dimension(280, 0));

        systemStateValue = new JLabel("Idle", SwingConstants.RIGHT);
        incomingValue = new JLabel("0", SwingConstants.RIGHT);
        priorityValue = new JLabel("0", SwingConstants.RIGHT);
        completedQueueValue = new JLabel("0", SwingConstants.RIGHT);
        finalizedValue = new JLabel("0", SwingConstants.RIGHT);
        trackedValue = new JLabel("0", SwingConstants.RIGHT);

        panel.add(createMetricRow("State", systemStateValue));
        panel.add(createMetricRow("Incoming Queue", incomingValue));
        panel.add(createMetricRow("Priority Queue", priorityValue));
        panel.add(createMetricRow("Completed Queue", completedQueueValue));
        panel.add(createMetricRow("Finalized", finalizedValue));
        panel.add(createMetricRow("Tracked", trackedValue));
        return panel;
    }

    private JPanel createMetricRow(String label, JLabel valueLabel) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.add(new JLabel(label), BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);
        return row;
    }

    private JPanel buildTaskTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Tasks"));

        tableModel = new DefaultTableModel(new String[] {"ID", "Title", "Priority", "ETA(ms)", "Status", "Worker"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void onStartClicked() {
        boolean manual = "Manual JSON".equals(modeBox.getSelectedItem());
        String jsonPath = jsonPathField.getText().trim();
        int duration = (Integer) durationSpinner.getValue();
        boolean started = coordinator.startSimulationAsync(manual, jsonPath, duration, false);

        if (!started) {
            JOptionPane.showMessageDialog(frame, "Simulation is already running.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        startButton.setEnabled(false);
        stopButton.setEnabled(true);
    }

    private void onStopClicked() {
        coordinator.stopSimulation();
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
    }

    private void refreshDashboard() {
        boolean running = coordinator.isRunning();
        systemStateValue.setText(running ? "Running" : "Idle");
        incomingValue.setText(Integer.toString(coordinator.getIncomingQueueSize()));
        priorityValue.setText(Integer.toString(coordinator.getPriorityQueueSize()));
        completedQueueValue.setText(Integer.toString(coordinator.getCompletedQueueSize()));
        finalizedValue.setText(Integer.toString(coordinator.getCompletedCount()));
        trackedValue.setText(Integer.toString(coordinator.getTrackedTaskCount()));

        if (!running) {
            startButton.setEnabled(true);
            stopButton.setEnabled(false);
        }

        List<TaskItem> items = coordinator.getTasksSnapshot();
        tableModel.setRowCount(0);
        for (TaskItem item : items) {
            tableModel.addRow(new Object[] {
                item.getId(),
                item.getTitle(),
                item.getPriority(),
                item.getEstimatedMs(),
                item.getStatus(),
                item.getAssignedWorker()
            });
        }
    }

    private void lambda$buildControlPanel$2(ActionEvent event) {
        boolean manual = "Manual JSON".equals(modeBox.getSelectedItem());
        jsonPathField.setEnabled(manual);
    }

    private void lambda$buildControlPanel$1(ActionEvent event) {
        onStopClicked();
    }

    private void lambda$buildControlPanel$0(ActionEvent event) {
        onStartClicked();
    }

    private void lambda$buildAndShow$0(ActionEvent event) {
        refreshDashboard();
    }
}