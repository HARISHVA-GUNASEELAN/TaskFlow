package com.taskflow.ui;

import com.taskflow.monitor.PerformanceMonitor;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PerformanceChart extends JPanel {

    private PerformanceMonitor monitor;

    public PerformanceChart() {

        setPreferredSize(new Dimension(650, 230));

        setBackground(Color.WHITE);
    }

    public void setMonitor(
            PerformanceMonitor monitor) {

        this.monitor = monitor;

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        int left = 45;
        int top = 30;

        int width = getWidth() - 65;
        int height = getHeight() - 70;

        if (width <= 0 || height <= 0) {

            g2.dispose();

            return;
        }

        g2.setColor(new Color(30, 41, 59));

        g2.setFont(new Font(
            "SansSerif", Font.BOLD, 14
        ));

        g2.drawString(
            "Worker Thread Activity",
            left, 20
        );

        if (monitor == null) {

            g2.drawString(
                "No execution data available",
                left, 70
            );

            g2.dispose();

            return;
        }

        List<Integer> history =
            monitor.getWorkerHistory();

        int maxWorkers =
            Math.max(1, monitor.getPoolSize());

        g2.setFont(new Font(
            "SansSerif", Font.PLAIN, 11
        ));

        for (int i = 0; i <= maxWorkers; i++) {

            int y = top + height
                - i * height / maxWorkers;

            g2.setColor(new Color(225, 230, 235));

            g2.drawLine(
                left, y, left + width, y
            );

            g2.setColor(Color.DARK_GRAY);

            g2.drawString(
                String.valueOf(i),
                left - 25, y + 4
            );
        }

        g2.setColor(Color.GRAY);

        g2.drawLine(
            left, top,
            left, top + height
        );

        g2.drawLine(
            left, top + height,
            left + width, top + height
        );

        g2.drawString(
            "Execution samples (approx. 200 ms interval)",
            left, getHeight() - 10
        );

        g2.setColor(new Color(37, 99, 235));

        g2.setStroke(new BasicStroke(2.5f));

        for (int i = 1; i < history.size(); i++) {

            int x1 = left
                + (i - 1) * width
                / Math.max(1, history.size() - 1);

            int x2 = left
                + i * width
                / Math.max(1, history.size() - 1);

            int y1 = top + height
                - history.get(i - 1)
                * height / maxWorkers;

            int y2 = top + height
                - history.get(i)
                * height / maxWorkers;

            g2.drawLine(x1, y1, x2, y2);
        }

        g2.dispose();
    }
}
