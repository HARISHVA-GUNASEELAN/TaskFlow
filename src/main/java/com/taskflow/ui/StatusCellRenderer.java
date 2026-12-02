package com.taskflow.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class StatusCellRenderer
        extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

        super.getTableCellRendererComponent(
            table, value, isSelected,
            hasFocus, row, column
        );

        setHorizontalAlignment(SwingConstants.CENTER);

        setFont(getFont().deriveFont(Font.BOLD));

        String status = String.valueOf(value);

        Color color = switch (status) {

            case "COMPLETED" ->
                new Color(22, 163, 74);

            case "RUNNING" ->
                new Color(37, 99, 235);

            case "FAILED" ->
                new Color(220, 38, 38);

            case "RETRYING" ->
                new Color(217, 119, 6);

            case "WAITING" ->
                new Color(147, 51, 234);

            default ->
                new Color(100, 116, 139);
        };

        setForeground(
            isSelected
                ? table.getSelectionForeground()
                : color
        );

        return this;
    }
}
