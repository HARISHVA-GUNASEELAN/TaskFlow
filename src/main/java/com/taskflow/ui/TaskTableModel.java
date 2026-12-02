package com.taskflow.ui;

import com.taskflow.model.Task;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class TaskTableModel extends AbstractTableModel {

    private final List<Task> tasks;

    private final String[] columns = {
        "Task ID",
        "Task Name",
        "Priority",
        "Duration (ms)",
        "Dependencies",
        "Status",
        "Retries",
        "Execution (ms)"
    };

    public TaskTableModel(List<Task> tasks) {
        this.tasks = tasks;
    }

    @Override
    public int getRowCount() {
        return tasks.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int row, int column) {

        Task task = tasks.get(row);

        return switch (column) {

            case 0 -> task.getId();

            case 1 -> task.getName();

            case 2 -> task.getPriority();

            case 3 -> task.getDuration();

            case 4 -> String.join(
                ", ", task.getDependencies()
            );

            case 5 -> task.getStatus();

            case 6 -> task.getRetryCount()
                + "/" + task.getMaxRetries();

            case 7 -> task.getExecutionTime();

            default -> "";
        };
    }

    public void refresh() {
        fireTableDataChanged();
    }
}
