package com.flappybird.view;

import com.flappybird.controller.GameController;
import com.flappybird.model.Obstacle;
import com.flappybird.model.Player;
import com.flappybird.model.Score;
import com.flappybird.persistence.DatabaseManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.HashMap;
import java.io.*;

public class GamePanel extends JPanel implements ActionListener {
    private GameController controller;
    private Timer timer;
    private int wingAnimation = 0;
    private JFrame parentFrame;
    private Color birdColor;

    // Estadísticas locales de color
    private HashMap<String, HashMap<String, Integer>> colorChoiceStats = new HashMap<>();

    private boolean datosGuardados = false;

    public GamePanel(GameController controller, JFrame frame, Color birdColor) {
        this.controller = controller;
        this.parentFrame = frame;
        this.birdColor = birdColor;

        setPreferredSize(new Dimension(controller.getGameWidth(), controller.getGameHeight()));
        setBackground(new Color(135, 206, 235));
        setFocusable(true);
        setLayout(null);

        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (controller.isGameOver()) {
                    if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                        controller.restartGame();
                        datosGuardados = false;
                        repaint();
                    } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        parentFrame.getContentPane().removeAll();
                        MenuPanel menuPanel = new MenuPanel(parentFrame);
                        parentFrame.add(menuPanel);
                        parentFrame.revalidate();
                        parentFrame.repaint();
                    } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        if (!datosGuardados) {
                            saveGameData();
                            JOptionPane.showMessageDialog(parentFrame, "Datos guardados (nombre, puntaje, color y estadística) con ENTER.");
                            datosGuardados = true;
                        }
                    }
                } else {
                    if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                        controller.playerJump();
                    }
                }
            }
        });

        timer = new Timer(16, this);
        timer.start();

        loadColorStatsFromFile();
    }

    public void actionPerformed(ActionEvent e) {
        controller.update();
        wingAnimation++;
        repaint();
    }

    private void saveGameData() {
        String nombre = controller.getGameConfig().getPlayerName();
        String color = getColorName(birdColor);
        int puntaje = controller.getCurrentScore();

        trackColorChoice(nombre, color);
        saveColorStatsToFile();

        Score score = new Score(nombre, puntaje, controller.getGameConfig().getDifficulty());
        DatabaseManager.getInstance().saveScore(score);

        try (PrintWriter out = new PrintWriter(new FileWriter("partidas.txt", true))) {
            out.println("Nombre: " + nombre + ", Puntaje: " + puntaje + ", Color: " + color);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String getColorName(Color color) {
        if (color.equals(new Color(255, 105, 180))) return "Rosa";
        if (color.equals(new Color(255, 200, 0))) return "Amarillo";
        if (color.equals(new Color(231, 76, 60))) return "Rojo";
        if (color.equals(new Color(52, 152, 219))) return "Azul";
        if (color.equals(new Color(46, 204, 113))) return "Verde";
        if (color.equals(new Color(155, 89, 182))) return "Morado";
        if (color.equals(new Color(241, 196, 15))) return "Dorado";
        if (color.equals(new Color(230, 126, 34))) return "Naranja";
        if (color.equals(new Color(189, 195, 199))) return "Gris";
        if (color.equals(new Color(236, 240, 241))) return "Blanco";
        return "Desconocido";
    }

    private void trackColorChoice(String playerName, String colorName) {
        if (playerName == null || playerName.isEmpty()) playerName = "Jugador";
        colorChoiceStats.putIfAbsent(playerName, new HashMap<>());
        HashMap<String, Integer> stats = colorChoiceStats.get(playerName);
        stats.put(colorName, stats.getOrDefault(colorName, 0) + 1);
    }

    private void saveColorStatsToFile() {
        try (PrintWriter out = new PrintWriter("color_stats.txt")) {
            for (String player : colorChoiceStats.keySet()) {
                out.println("Jugador: " + player);
                HashMap<String, Integer> stats = colorChoiceStats.get(player);
                for (String color : stats.keySet()) {
                    out.println("  " + color + ": " + stats.get(color));
                }
                out.println();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadColorStatsFromFile() {
        colorChoiceStats.clear();
        try (BufferedReader in = new BufferedReader(new FileReader("color_stats.txt"))) {
            String line;
            String currentPlayer = "";
            while ((line = in.readLine()) != null) {
                if (line.startsWith("Jugador: ")) {
                    currentPlayer = line.substring(9).trim();
                    colorChoiceStats.put(currentPlayer, new HashMap<>());
                } else if (line.trim().length() > 0 && currentPlayer.length() > 0) {
                    String[] parts = line.trim().split(":");
                    if (parts.length == 2) {
                        String color = parts[0].trim();
                        int times = Integer.parseInt(parts[1].trim());
                        colorChoiceStats.get(currentPlayer).put(color, times);
                    }
                }
            }
        } catch (FileNotFoundException e) {
            // No existe el archivo, no hay problema
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void drawBird(Graphics2D g2d, int x, int y) {
        g2d.setColor(birdColor);
        g2d.fillOval(x, y, 28, 28);

        Color darkerColor = birdColor.darker();
        g2d.setColor(darkerColor);
        g2d.drawOval(x, y, 28, 28);

        int wingOffset = (wingAnimation / 5) % 2 == 0 ? -3 : 3;
        g2d.setColor(birdColor.brighter());
        g2d.fillOval(x - 5, y + 8 + wingOffset, 15, 12);

        g2d.setColor(new Color(255, 140, 0));
        int[] picoX = {x + 28, x + 28, x + 38};
        int[] picoY = {y + 12, y + 18, y + 15};
        g2d.fillPolygon(picoX, picoY, 3);

        g2d.setColor(Color.WHITE);
        g2d.fillOval(x + 18, y + 8, 8, 8);

        g2d.setColor(Color.BLACK);
        g2d.fillOval(x + 20, y + 10, 4, 4);

        g2d.setColor(darkerColor);
        g2d.drawArc(x + 16, y + 5, 10, 6, 0, 180);
    }

    private void drawPipe(Graphics2D g2d, int x, int y, int width, int height, boolean isTop) {
        Color pipeGreen = new Color(34, 139, 34);
        Color pipeDark = new Color(20, 100, 20);
        Color pipeLight = new Color(50, 180, 50);

        GradientPaint gradient = new GradientPaint(x, y, pipeLight, x + width, y, pipeDark);
        g2d.setPaint(gradient);
        g2d.fillRect(x, y, width, height);

        g2d.setColor(pipeLight);
        g2d.fillRect(x, y, 4, height);

        g2d.setColor(pipeDark);
        g2d.fillRect(x + width - 4, y, 4, height);

        g2d.setColor(new Color(25, 120, 25));
        for (int i = y; i < y + height; i += 30) {
            g2d.fillRect(x, i, width, 3);
        }

        int capHeight = 25;
        int capWidth = width + 10;
        int capX = x - 5;

        if (isTop) {
            int capY = y + height - capHeight;
            g2d.setColor(new Color(15, 80, 15));
            g2d.fillRect(capX + 2, capY + 2, capWidth, capHeight);
            GradientPaint capGradient = new GradientPaint(
                capX, capY, new Color(50, 200, 50),
                capX, capY + capHeight, new Color(34, 139, 34)
            );
            g2d.setPaint(capGradient);
            g2d.fillRect(capX, capY, capWidth, capHeight);
            g2d.setColor(new Color(60, 220, 60));
            g2d.fillRect(capX, capY, capWidth, 4);
            g2d.setColor(new Color(20, 90, 20));
            g2d.fillRect(capX, capY + capHeight - 4, capWidth, 4);
        } else {
            int capY = y;
            g2d.setColor(new Color(15, 80, 15));
            g2d.fillRect(capX + 2, capY + 2, capWidth, capHeight);
            GradientPaint capGradient = new GradientPaint(
                capX, capY, new Color(50, 200, 50),
                capX, capY + capHeight, new Color(34, 139, 34)
            );
            g2d.setPaint(capGradient);
            g2d.fillRect(capX, capY, capWidth, capHeight);
            g2d.setColor(new Color(70, 230, 70));
            g2d.fillRect(capX, capY, capWidth, 5);
            g2d.setColor(new Color(25, 110, 25));
            g2d.fillRect(capX, capY + capHeight - 3, capWidth, 3);
        }

        g2d.setColor(new Color(10, 50, 10));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x, y, width, height);

        if (isTop) {
            g2d.drawRect(capX, y + height - capHeight, capWidth, capHeight);
        } else {
            g2d.drawRect(capX, y, capWidth, capHeight);
        }
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Player player = controller.getPlayer();
        drawBird(g2d, (int) player.getX(), (int) player.getY());

        for (Obstacle obs : controller.getObstacles()) {
            int x = (int) obs.getX();
            int y = (int) obs.getY();
            int width = obs.getWidth();
            int height = obs.getHeight();
            boolean isTop = (y == 0);
            drawPipe(g2d, x, y, width, height, isTop);
        }

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 30));
        g2d.drawString("Score: " + controller.getCurrentScore(), 10, 40);
        g2d.setFont(new Font("Arial", Font.PLAIN, 14));
        g2d.drawString("ESC = Menú | ENTER = Guardar datos", 10, 580);

        if (controller.isGameOver()) {
            g2d.setColor(new Color(0, 0, 0, 200));
            g2d.fillRect(0, 0, getWidth(), getHeight());

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 50));
            g2d.drawString("GAME OVER", 250, 100);

            g2d.setFont(new Font("Arial", Font.PLAIN, 25));
            g2d.drawString("Tu Score: " + controller.getCurrentScore(), 300, 150);

            g2d.setFont(new Font("Arial", Font.BOLD, 35));
            g2d.setColor(new Color(255, 215, 0));
            g2d.drawString("🏆 TOP 3 MEJORES SCORES 🏆", 150, 220);

            List<Score> topScores = DatabaseManager.getInstance().getTopScores(3);
            int yPosition = 280;
            String[] medals = {"🥇", "🥈", "🥉"};
            Color[] colors = {
                new Color(255, 215, 0),
                new Color(192, 192, 192),
                new Color(205, 127, 50)
            };

            if (topScores.isEmpty()) {
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.PLAIN, 22));
                g2d.drawString("¡Sé el primero en jugar!", 260, 300);
            } else {
                for (int i = 0; i < topScores.size() && i < 3; i++) {
                    Score score = topScores.get(i);
                    g2d.setColor(colors[i]);
                    g2d.setFont(new Font("Arial", Font.BOLD, 28));
                    String podiumText = medals[i] + " " + score.getPlayerName() + ": " + score.getPoints() + " pts";
                    g2d.drawString(podiumText, 200, yPosition);
                    yPosition += 50;
                }
            }

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.PLAIN, 20));
            g2d.drawString("ESPACIO = Reiniciar  |  ENTER = Guardar  |  ESC = Menú", 100, 500);
        }
    }
}
