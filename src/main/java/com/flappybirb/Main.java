package com.flappybird;

import com.flappybird.persistence.DatabaseManager;
import com.flappybird.view.MenuPanel;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DatabaseManager.getInstance();
            JFrame frame = new JFrame("Flappy Bird 2D");
            MenuPanel menuPanel = new MenuPanel(frame);
            frame.add(menuPanel);
            frame.setSize(800, 600);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);
            frame.setVisible(true);
        });
    }
}
