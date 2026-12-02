package com.taskflow;

import com.taskflow.ui.DashboardFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                    UIManager
                        .getSystemLookAndFeelClassName()
                );

            } catch (Exception e) {

                System.err.println(
                    "Using default look and feel."
                );
            }

            DashboardFrame dashboard =
                    new DashboardFrame();

            dashboard.setVisible(true);
        });
    }
}
