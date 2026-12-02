package com.taskflow.ui;

import com.taskflow.engine.TaskEngine;
import com.taskflow.model.Task;
import com.taskflow.model.TaskPriority;
import com.taskflow.model.TaskStatus;
import com.taskflow.monitor.ExecutionMetrics;
import com.taskflow.scheduler.DependencyResolver;
import com.taskflow.scheduler.DependencyScheduler;
import com.taskflow.monitor.PerformanceMonitor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class DashboardFrame extends JFrame {

    private final List<Task> tasks =
            new ArrayList<>();

    private final Map<String, Integer> failureConfig =
            new HashMap<>();

    private final Map<String, String> previousStates =
            new HashMap<>();

    private final TaskTableModel tableModel =
            new TaskTableModel(tasks);

    private final JTable taskTable =
            new JTable(tableModel);

    private final JTextField nameField =
            new JTextField();

    private final JTextField dependencyField =
            new JTextField();

    private final JComboBox<TaskPriority> priorityBox =
            new JComboBox<>(TaskPriority.values());

    private final JSpinner durationSpinner =
            new JSpinner(
                new SpinnerNumberModel(
                    2000, 100, 60000, 100
                )
            );

    private final JSpinner retrySpinner =
            new JSpinner(
                new SpinnerNumberModel(2, 0, 10, 1)
            );

    private final JSpinner failureSpinner =
            new JSpinner(
                new SpinnerNumberModel(0, 0, 20, 1)
            );

    private final JSpinner poolSpinner =
            new JSpinner(
                new SpinnerNumberModel(3, 1, 16, 1)
            );

    private final JButton addButton =
            new JButton("Add Task");

    private final JButton startButton =
            new JButton("Start Execution");

    private final JButton clearButton =
            new JButton("Clear Tasks");

    private final JButton sampleButton =
            new JButton("Load Sample Tasks");

    private final JButton benchmarkButton =
        new JButton("Load Benchmark");

    private final JLabel totalLabel = new JLabel("0");
    private final JLabel completedLabel = new JLabel("0");
    private final JLabel failedLabel = new JLabel("0");
    private final JLabel cancelledLabel = new JLabel("0");
    private final JLabel activeLabel = new JLabel("0");
    private final JLabel retryLabel = new JLabel("0");

    private final JTextArea logArea =
            new JTextArea(8, 40);

    private final JProgressBar progressBar =
            new JProgressBar(0, 100);

    private final PerformanceMonitor performanceMonitor =
        new PerformanceMonitor();

    private final PerformancePanel performancePanel =
            new PerformancePanel();

    private TaskEngine engine;

    private boolean running = false;

    private boolean executed = false;

    private int nextId = 1;

    private final Timer refreshTimer =
            new Timer(200, e -> refreshDashboard());

    public DashboardFrame() {

        setTitle("TaskFlow - Task Execution Engine");

        setSize(1250, 800);

        setMinimumSize(new Dimension(1000, 650));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        initializeUI();

        registerEvents();

        appendLog("TaskFlow initialized.");

        refreshTimer.start();
    }

    private void initializeUI() {

        JPanel root = new JPanel(new BorderLayout(10, 10));

        root.setBorder(new EmptyBorder(15, 15, 15, 15));

        setContentPane(root);

        JPanel top = new JPanel(new BorderLayout(8, 8));

        JLabel title = new JLabel("TaskFlow");

        title.setFont(new Font(
            "SansSerif", Font.BOLD, 28
        ));

        JLabel subtitle = new JLabel(
            "Multithreaded Task Execution and Scheduling Engine"
        );

        JPanel heading = new JPanel();

        heading.setLayout(
            new BoxLayout(heading, BoxLayout.Y_AXIS)
        );

        heading.add(title);
        heading.add(subtitle);

        top.add(heading, BorderLayout.NORTH);

        top.add(createMetricsPanel(), BorderLayout.CENTER);

        top.add(createInputPanel(), BorderLayout.SOUTH);

        root.add(top, BorderLayout.NORTH);

        taskTable.setRowHeight(30);

        taskTable.setFillsViewportHeight(true);

        taskTable.getTableHeader()
                .setReorderingAllowed(false);

        taskTable.getColumnModel()
                .getColumn(5)
                .setCellRenderer(
                    new StatusCellRenderer()
                );

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab(
            "Task Queue",
            new JScrollPane(taskTable)
        );

        tabs.addTab(
            "Performance Analytics",
            performancePanel
        );

        root.add(tabs, BorderLayout.CENTER);

        JPanel bottom = new JPanel(
            new BorderLayout(8, 8)
        );

        progressBar.setStringPainted(true);

        bottom.add(progressBar, BorderLayout.NORTH);

        logArea.setEditable(false);

        logArea.setFont(new Font(
            Font.MONOSPACED, Font.PLAIN, 12
        ));

        logArea.setBackground(new Color(25, 30, 40));

        logArea.setForeground(new Color(190, 230, 200));

        JScrollPane logScroll =
                new JScrollPane(logArea);

        logScroll.setBorder(
            BorderFactory.createTitledBorder(
                "Execution Logs"
            )
        );

        bottom.add(logScroll, BorderLayout.CENTER);

        root.add(bottom, BorderLayout.SOUTH);
    }

    private JPanel createMetricsPanel() {

        JPanel panel = new JPanel(
            new GridLayout(1, 6, 8, 8)
        );

        panel.add(metricCard("Total Tasks", totalLabel));

        panel.add(metricCard("Completed", completedLabel));

        panel.add(metricCard("Failed", failedLabel));

        panel.add(metricCard("Cancelled", cancelledLabel));

        panel.add(metricCard("Active Threads", activeLabel));

        panel.add(metricCard("Retries", retryLabel));

        return panel;
    }

    private JPanel metricCard(
            String title, JLabel value) {

        JPanel panel = new JPanel(
            new BorderLayout(5, 5)
        );

        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(210, 215, 220)
                ),
                new EmptyBorder(10, 10, 10, 10)
            )
        );

        JLabel label = new JLabel(title);

        value.setFont(new Font(
            "SansSerif", Font.BOLD, 24
        ));

        panel.add(label, BorderLayout.NORTH);

        panel.add(value, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createInputPanel() {

        JPanel container = new JPanel(
            new BorderLayout(8, 8)
        );

        container.setBorder(
            BorderFactory.createTitledBorder(
                "Task Configuration"
            )
        );

        JPanel fields = new JPanel(
            new GridLayout(2, 7, 8, 5)
        );

        fields.add(new JLabel("Task Name"));
        fields.add(new JLabel("Priority"));
        fields.add(new JLabel("Duration (ms)"));
        fields.add(new JLabel("Dependencies"));
        fields.add(new JLabel("Max Retries"));
        fields.add(new JLabel("Failures"));
        fields.add(new JLabel("Workers"));

        fields.add(nameField);
        fields.add(priorityBox);
        fields.add(durationSpinner);
        fields.add(dependencyField);
        fields.add(retrySpinner);
        fields.add(failureSpinner);
        fields.add(poolSpinner);

        dependencyField.setToolTipText(
            "Comma-separated task IDs: T001,T002"
        );

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        buttons.add(addButton);
        buttons.add(benchmarkButton);
        buttons.add(sampleButton);
        buttons.add(startButton);
        buttons.add(clearButton);

        container.add(fields, BorderLayout.CENTER);

        container.add(buttons, BorderLayout.SOUTH);

        return container;
    }

    private void registerEvents() {

        addButton.addActionListener(e -> addTask());

        sampleButton.addActionListener(
            e -> loadSampleTasks()
        );

        startButton.addActionListener(
            e -> startExecution()
        );

        clearButton.addActionListener(
            e -> clearTasks()
        );

        benchmarkButton.addActionListener(
            e -> loadBenchmarkTasks()
        );
    }

    private void addTask() {

        String name = nameField.getText().trim();

        if (name.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Enter a task name."
            );

            return;
        }

        String id = String.format("T%03d", nextId++);

        List<String> dependencies =
            Arrays.stream(
                dependencyField.getText().split(",")
            )
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .distinct()
            .toList();

        Task task = new Task(
            id,
            name,
            (TaskPriority) priorityBox.getSelectedItem(),
            ((Number) durationSpinner.getValue()).longValue(),
            dependencies,
            ((Number) retrySpinner.getValue()).intValue()
        );

        tasks.add(task);

        failureConfig.put(
            id,
            ((Number) failureSpinner.getValue()).intValue()
        );

        nameField.setText("");

        dependencyField.setText("");

        tableModel.refresh();

        appendLog("Task added: " + id + " - " + name);

        refreshDashboard();
    }

    private void loadSampleTasks() {

        clearTasks();

        tasks.add(new Task(
            "T001", "Data Loading",
            TaskPriority.HIGH,
            2000, List.of(), 2
        ));

        tasks.add(new Task(
            "T002", "Data Processing",
            TaskPriority.HIGH,
            2000, List.of("T001"), 2
        ));

        tasks.add(new Task(
            "T003", "File Validation",
            TaskPriority.MEDIUM,
            1500, List.of("T001"), 1
        ));

        tasks.add(new Task(
            "T004", "Report Generation",
            TaskPriority.HIGH,
            2000, List.of("T002", "T003"), 2
        ));

        tasks.add(new Task(
            "T005", "Data Export",
            TaskPriority.LOW,
            1000, List.of("T004"), 2
        ));

        tasks.add(new Task(
            "T006", "Backup Verification",
            TaskPriority.MEDIUM,
            1500, List.of(), 1
        ));

        tasks.add(new Task(
            "T007", "Backup Upload",
            TaskPriority.LOW,
            1000, List.of("T006"), 1
        ));

        failureConfig.put("T002", 2);

        failureConfig.put("T006", 3);

        nextId = 8;

        tableModel.refresh();

        appendLog("Seven sample tasks loaded.");

        refreshDashboard();
    }

    private void startExecution() {

        if (tasks.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Add at least one task."
            );

            return;
        }

        if (running || executed) {
            return;
        }

        try {

            new DependencyResolver().validate(tasks);

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Dependency Error",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        int workers =
            ((Number) poolSpinner.getValue()).intValue();

        engine = new TaskEngine(workers);

        for (Map.Entry<String, Integer> entry
                : failureConfig.entrySet()) {

            engine.getFailureSimulator()
                .configureFailure(
                    entry.getKey(), entry.getValue()
                );
        }

        List<Task> batch = List.copyOf(tasks);

        TaskEngine currentEngine = engine;

        running = true;

        executed = true;

        performanceMonitor.start(workers);

        previousStates.clear();

        updateControls();

        appendLog(
            "Execution started with "
            + workers + " worker threads."
        );

        SwingWorker<Void, Void> worker =
            new SwingWorker<>() {

                @Override
                protected Void doInBackground()
                        throws Exception {

                    try {

                        DependencyScheduler scheduler =
                            new DependencyScheduler(
                                currentEngine
                            );

                        scheduler.execute(batch);

                    } finally {

                        currentEngine.shutdown();
                    }

                    return null;
                }

                @Override
                protected void done() {

                    try {

                        get();

                        appendLog(
                            "Batch execution finished."
                        );

                    } catch (Exception e) {

                        appendLog(
                            "Execution error: "
                            + e.getMessage()
                        );
                    }

                    performanceMonitor.stop();

                    running = false;

                    refreshDashboard();

                    updateControls();
                }
            };

        worker.execute();
    }

    private void refreshDashboard() {

        totalLabel.setText(
            String.valueOf(tasks.size())
        );

        int finished = 0;

        for (Task task : tasks) {

            TaskStatus status = task.getStatus();

            if (status == TaskStatus.COMPLETED
                    || status == TaskStatus.FAILED
                    || status == TaskStatus.CANCELLED) {

                finished++;
            }

            String state = status.name()
                + " | Retries: "
                + task.getRetryCount();

            String previous =
                previousStates.put(task.getId(), state);

            if (executed && !state.equals(previous)) {

                appendLog(
                    task.getId() + " - "
                    + task.getName() + " : "
                    + state
                );
            }
        }

        if (engine != null) {

            ExecutionMetrics metrics =
                engine.getMetrics();
            
            if (running) {

                performanceMonitor.sample(
                    engine.getActiveThreadCount()
                );
            }

            performancePanel.refresh(
                performanceMonitor,
                metrics,
                tasks
            );

            completedLabel.setText(
                String.valueOf(metrics.getCompleted())
            );

            failedLabel.setText(
                String.valueOf(metrics.getFailed())
            );

            cancelledLabel.setText(
                String.valueOf(metrics.getCancelled())
            );

            retryLabel.setText(
                String.valueOf(metrics.getRetried())
            );

            activeLabel.setText(
                String.valueOf(
                    engine.getActiveThreadCount()
                )
            );
        }

        int progress = tasks.isEmpty()
            ? 0
            : finished * 100 / tasks.size();

        progressBar.setValue(progress);

        progressBar.setString(
            finished + "/" + tasks.size()
            + " tasks finished (" + progress + "%)"
        );

        tableModel.refresh();
    }

    private void clearTasks() {

        if (running) {
            return;
        }

        tasks.clear();

        failureConfig.clear();

        previousStates.clear();

        nextId = 1;

        engine = null;

        executed = false;

        performancePanel.reset();

        totalLabel.setText("0");
        completedLabel.setText("0");
        failedLabel.setText("0");
        cancelledLabel.setText("0");
        activeLabel.setText("0");
        retryLabel.setText("0");

        logArea.setText("");

        appendLog("Task queue cleared.");

        tableModel.refresh();

        updateControls();

        refreshDashboard();
    }

    private void updateControls() {

        boolean editable = !running && !executed;

        addButton.setEnabled(editable);

        startButton.setEnabled(editable);

        clearButton.setEnabled(!running);

        sampleButton.setEnabled(!running);

        poolSpinner.setEnabled(editable);

        nameField.setEnabled(editable);

        priorityBox.setEnabled(editable);

        durationSpinner.setEnabled(editable);

        dependencyField.setEnabled(editable);

        retrySpinner.setEnabled(editable);

        failureSpinner.setEnabled(editable);

        benchmarkButton.setEnabled(!running);
    }

    private void appendLog(String message) {

        String time = java.time.LocalTime.now()
            .format(
                java.time.format.DateTimeFormatter
                    .ofPattern("HH:mm:ss")
            );

        logArea.append(
            "[" + time + "] " + message + "\n"
        );

        logArea.setCaretPosition(
            logArea.getDocument().getLength()
        );
    }

    private void loadBenchmarkTasks() {

        if (running) {
            return;
        }

        clearTasks();

        for (int i = 1; i <= 12; i++) {

            String id = String.format("T%03d", i);

            Task task = new Task(
                id,
                "Benchmark Task " + i,
                TaskPriority.MEDIUM,
                2000,
                List.of(),
                0
            );

            tasks.add(task);

            failureConfig.put(id, 0);
        }

        nextId = 13;

        tableModel.refresh();

        appendLog(
            "Benchmark loaded: 12 independent tasks."
        );

        refreshDashboard();
    }
}
