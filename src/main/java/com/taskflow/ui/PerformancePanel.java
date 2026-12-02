package com.taskflow.ui;

import com.taskflow.model.Task;
import com.taskflow.monitor.ExecutionMetrics;
import com.taskflow.monitor.PerformanceMonitor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.util.List;

public class PerformancePanel extends JPanel {

    private final JLabel elapsedLabel =
        new JLabel("0.00 s");

    private final JLabel sequentialLabel =
        new JLabel("0.00 s");

    private final JLabel speedupLabel =
        new JLabel("0.00x");

    private final JLabel throughputLabel =
        new JLabel("0.00 tasks/s");

    private final JLabel utilizationLabel =
        new JLabel("0.00%");

    private final JLabel successLabel =
        new JLabel("0.00%");

    private final JLabel averageLabel =
        new JLabel("0 ms");

    private final JLabel attemptsLabel =
        new JLabel("0");

    private final PerformanceChart chart =
        new PerformanceChart();

    public PerformancePanel() {

        setLayout(new BorderLayout(10, 10));

        setBorder(new EmptyBorder(
            10, 10, 10, 10
        ));

        JPanel metrics = new JPanel(
            new GridLayout(2, 4, 10, 10)
        );

        metrics.add(metricCard(
            "Elapsed Time", elapsedLabel
        ));

        metrics.add(metricCard(
            "Sequential Estimate", sequentialLabel
        ));

        metrics.add(metricCard(
            "Speedup", speedupLabel
        ));

        metrics.add(metricCard(
            "Throughput", throughputLabel
        ));

        metrics.add(metricCard(
            "Worker Utilization", utilizationLabel
        ));

        metrics.add(metricCard(
            "Success Rate", successLabel
        ));

        metrics.add(metricCard(
            "Average Execution", averageLabel
        ));

        metrics.add(metricCard(
            "Total Attempts", attemptsLabel
        ));

        add(metrics, BorderLayout.NORTH);

        add(chart, BorderLayout.CENTER);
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
                new EmptyBorder(12, 12, 12, 12)
            )
        );

        value.setFont(new Font(
            "SansSerif", Font.BOLD, 22
        ));

        panel.add(
            new JLabel(title),
            BorderLayout.NORTH
        );

        panel.add(value, BorderLayout.CENTER);

        return panel;
    }

    public void refresh(
            PerformanceMonitor monitor,
            ExecutionMetrics metrics,
            List<Task> tasks) {

        elapsedLabel.setText(String.format(
            "%.2f s",
            monitor.getElapsedSeconds()
        ));

        sequentialLabel.setText(String.format(
            "%.2f s",
            monitor.getSequentialSeconds(tasks)
        ));

        speedupLabel.setText(String.format(
            "%.2fx",
            monitor.getSpeedup(tasks)
        ));

        throughputLabel.setText(String.format(
            "%.2f tasks/s",
            monitor.getThroughput(
                metrics.getCompleted()
            )
        ));

        utilizationLabel.setText(String.format(
            "%.2f%%",
            monitor.getUtilization()
        ));

        successLabel.setText(String.format(
            "%.2f%%",
            monitor.getSuccessRate(
                metrics.getCompleted(),
                tasks.size()
            )
        ));

        averageLabel.setText(String.format(
            "%.0f ms",
            monitor.getAverageExecutionTime(tasks)
        ));

        attemptsLabel.setText(
            String.valueOf(metrics.getAttempts())
        );

        chart.setMonitor(monitor);
    }

    public void reset() {

        elapsedLabel.setText("0.00 s");
        sequentialLabel.setText("0.00 s");
        speedupLabel.setText("0.00x");
        throughputLabel.setText("0.00 tasks/s");
        utilizationLabel.setText("0.00%");
        successLabel.setText("0.00%");
        averageLabel.setText("0 ms");
        attemptsLabel.setText("0");

        chart.setMonitor(null);
    }
}
