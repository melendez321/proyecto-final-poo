package com.flappybird.view;

import com.flappybird.model.Score;
import com.flappybird.persistence.DatabaseManager;
import com.flappybird.model.GameConfig;
import com.flappybird.controller.GameController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.HashMap;

public class MenuPanel extends JPanel {
    private JFrame parentFrame;
    private Color selectedBirdColor;
    private JTextField nameField;
    // Estadísticas de elección de color por usuario
    private HashMap<String, HashMap<String, Integer>> colorChoiceStats = new HashMap<>();

    public MenuPanel(JFrame frame) {
        this.parentFrame = frame;
        this.selectedBirdColor = new Color(255, 200, 0);

        setLayout(new BorderLayout());
        setBackground(new Color(135, 206, 235));

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(135, 206, 235));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));

        JLabel title = new JLabel("FLAPPY BIRD 2D");
        title.setFont(new Font("Arial", Font.BOLD, 60));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(title);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JLabel nameLabel = new JLabel("Nombre del jugador:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 24));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(nameLabel);

        nameField = new JTextField();
        nameField.setMaximumSize(new Dimension(300, 40));
        nameField.setFont(new Font("Arial", Font.PLAIN, 22));
        nameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameField.setText("Jugador");
        centerPanel.add(nameField);

        centerPanel.add(Box.createRigidArea(new Dimension(0, 18)));

        JButton playButton = createStyledButton("🎮 JUGAR");
        playButton.addActionListener(e -> startGame());
        centerPanel.add(playButton);

        centerPanel.add(Box.createRigidArea(new Dimension(0, 18)));

        JButton colorButton = createStyledButton("🎨 CAMBIAR COLOR");
        colorButton.addActionListener(e -> showColorSelector());
        centerPanel.add(colorButton);

        centerPanel.add(Box.createRigidArea(new Dimension(0, 18)));

        JButton scoresButton = createStyledButton("🏆 VER PUNTAJES");
        scoresButton.addActionListener(e -> showScores());
        centerPanel.add(scoresButton);

        centerPanel.add(Box.createRigidArea(new Dimension(0, 18)));

        JButton statsButton = createStyledButton("📊 ANALIZAR ELECCIÓN DE COLORES");
        statsButton.addActionListener(e -> showColorStats());
        centerPanel.add(statsButton);

        centerPanel.add(Box.createRigidArea(new Dimension(0, 18)));

        JButton exitButton = createStyledButton("❌ SALIR");
        exitButton.addActionListener(e -> System.exit(0));
        centerPanel.add(exitButton);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 24));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(350, 60));
        button.setFocusPainted(false);
        button.setBackground(new Color(46, 204, 113));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(39, 174, 96));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(46, 204, 113));
            }
        });
        return button;
    }

    private void startGame() {
        String playerName = nameField.getText().isEmpty() ? "Jugador" : nameField.getText();
        GameConfig config = new GameConfig(playerName, "Medio", true, 80);
        GameController controller = new GameController(config);
        parentFrame.getContentPane().removeAll();
        GamePanel gamePanel = new GamePanel(controller, parentFrame, selectedBirdColor);
        parentFrame.add(gamePanel);
        parentFrame.revalidate();
        parentFrame.repaint();
        gamePanel.requestFocusInWindow();
    }

    private void showColorSelector() {
        JDialog colorDialog = new JDialog(parentFrame, "Seleccionar Color del Pájaro", true);
        colorDialog.setSize(550, 400);
        colorDialog.setLocationRelativeTo(parentFrame);
        colorDialog.setLayout(new GridLayout(3, 4, 15, 15));
        colorDialog.getContentPane().setBackground(new Color(44, 62, 80));
        Color[] colors = {
            new Color(255, 200, 0),    // Amarillo
            new Color(231, 76, 60),    // Rojo
            new Color(52, 152, 219),   // Azul
            new Color(46, 204, 113),   // Verde
            new Color(155, 89, 182),   // Morado
            new Color(241, 196, 15),   // Dorado
            new Color(230, 126, 34),   // Naranja
            new Color(189, 195, 199),  // Gris
            new Color(236, 240, 241),  // Blanco
            new Color(255, 105, 180)   // Rosa (nuevo)
        };
        String[] colorNames = {
            "Amarillo", "Rojo", "Azul", "Verde", "Morado",
            "Dorado", "Naranja", "Gris", "Blanco", "Rosa"
        };
        for (int i = 0; i < colors.length; i++) {
            final Color color = colors[i];
            final String name = colorNames[i];
            JButton colorBtn = new JButton(name);
            colorBtn.setBackground(color);
            colorBtn.setForeground((color.equals(new Color(236, 240, 241)) || color.equals(new Color(255, 105, 180))) ? Color.BLACK : Color.WHITE);
            colorBtn.setFont(new Font("Arial", Font.BOLD, 18));
            colorBtn.setFocusPainted(false);
            colorBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            colorBtn.addActionListener(e -> {
                selectedBirdColor = color;
                trackColorChoice(nameField.getText(), name);
                JOptionPane.showMessageDialog(colorDialog, "¡Color " + name + " seleccionado!",
                    "Color Cambiado", JOptionPane.INFORMATION_MESSAGE);
                colorDialog.dispose();
            });
            colorDialog.add(colorBtn);
        }
        colorDialog.setVisible(true);
    }

    // Registra cada selección de color por nombre de usuario
    private void trackColorChoice(String playerName, String colorName) {
        if (playerName == null || playerName.isEmpty()) playerName = "Jugador";
        colorChoiceStats.putIfAbsent(playerName, new HashMap<>());
        HashMap<String, Integer> stats = colorChoiceStats.get(playerName);
        stats.put(colorName, stats.getOrDefault(colorName, 0) + 1);
    }

    private void showScores() {
        JDialog scoresDialog = new JDialog(parentFrame, "Top Puntajes", true);
        scoresDialog.setSize(500, 400);
        scoresDialog.setLocationRelativeTo(parentFrame);
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(44, 62, 80));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel titleLabel = new JLabel("🏆 MEJORES PUNTAJES 🏆");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));
        List<Score> topScores = DatabaseManager.getInstance().getTopScores(10);
        if (topScores.isEmpty()) {
            JLabel emptyLabel = new JLabel("¡No hay puntajes todavía!");
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 20));
            emptyLabel.setForeground(Color.WHITE);
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(emptyLabel);
        } else {
            String[] medals = {"🥇", "🥈", "🥉"};
            for (int i = 0; i < topScores.size(); i++) {
                Score score = topScores.get(i);
                String medal = i < 3 ? medals[i] + " " : (i + 1) + ". ";
                JLabel scoreLabel = new JLabel(medal + score.getPlayerName() + ": " + score.getPoints() + " pts");
                scoreLabel.setFont(new Font("Arial", Font.BOLD, 20));
                scoreLabel.setForeground(i < 3 ? new Color(255, 215, 0) : Color.WHITE);
                scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                panel.add(scoreLabel);
                panel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        JButton closeButton = new JButton("Cerrar");
        closeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        closeButton.setFont(new Font("Arial", Font.BOLD, 18));
        closeButton.setBackground(new Color(231, 76, 60));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(e -> scoresDialog.dispose());
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(closeButton);
        JScrollPane scrollPane = new JScrollPane(panel);
        scoresDialog.add(scrollPane);
        scoresDialog.setVisible(true);
    }

    private void showColorStats() {
        StringBuilder sb = new StringBuilder();
        for (String player : colorChoiceStats.keySet()) {
            sb.append("Jugador: ").append(player).append("\n");
            HashMap<String, Integer> stats = colorChoiceStats.get(player);
            for (String color : stats.keySet()) {
                sb.append("  ").append(color).append(": ").append(stats.get(color)).append(" veces\n");
            }
            sb.append("\n");
        }
        JOptionPane.showMessageDialog(parentFrame,
            sb.length() == 0 ? "Aún no hay elecciones registradas." : sb.toString(),
            "Estadística de elección de colores", JOptionPane.INFORMATION_MESSAGE);
    }

    public Color getSelectedBirdColor() {
        return selectedBirdColor;
    }
}
