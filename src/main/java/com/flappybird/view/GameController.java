package com.flappybird.controller;

import com.flappybird.model.GameConfig;
import com.flappybird.model.Obstacle;
import com.flappybird.model.Player;
import com.flappybird.model.Score;
import com.flappybird.persistence.DatabaseManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameController {
    private static final int GAME_WIDTH = 800;
    private static final int GAME_HEIGHT = 600;
    private static final int GAP_SIZE = 150;

    private Player player;
    private List<Obstacle> obstacles;
    private GameConfig gameConfig;
    private int currentScore;
    private boolean gameOver;

    public GameController(GameConfig gameConfig) {
        this.gameConfig = gameConfig;
        this.obstacles = new ArrayList<>();
        this.currentScore = 0;
        this.gameOver = false;
        initializeGame();
    }

    private void initializeGame() {
        player = new Player();
        obstacles.clear();
        currentScore = 0;
        gameOver = false;
        for (int i = 0; i < 3; i++) {
            addNewObstacle(GAME_WIDTH + i * 300);
        }
    }

    private void addNewObstacle(float xPosition) {
        Random rand = new Random();
        int gapY = rand.nextInt(GAME_HEIGHT - GAP_SIZE - 100) + 50;
        obstacles.add(new Obstacle(xPosition, 0, gapY)); // Arriba
        obstacles.add(new Obstacle(xPosition, gapY + GAP_SIZE, GAME_HEIGHT - (gapY + GAP_SIZE))); // Abajo
    }

    public void update() {
        if (gameOver) return;

        player.update();

        if (player.getY() <= 0 || player.getY() >= GAME_HEIGHT - 20) {
            endGame();
            return;
        }

        for (Obstacle obstacle : obstacles) {
            obstacle.update();
            if (obstacle.hasPlayerPassed(player.getX())) {
                obstacle.markAsScored();
                currentScore++;
            }
            if (player.getX() + 20 > obstacle.getX() &&
                player.getX() < obstacle.getX() + obstacle.getWidth()) {
                if (player.getY() < obstacle.getY() + obstacle.getHeight() &&
                    player.getY() + 20 > obstacle.getY()) {
                    endGame();
                    return;
                }
            }
        }

        obstacles.removeIf(Obstacle::isOffScreen);
        if (obstacles.size() < 6) {
            addNewObstacle(GAME_WIDTH + 200);
        }
    }

    public void playerJump() {
        if (!gameOver) {
            player.jump();
        }
    }

    private void endGame() {
        gameOver = true;
        Score score = new Score(gameConfig.getPlayerName(), currentScore, gameConfig.getDifficulty());
        DatabaseManager.getInstance().saveScore(score);
    }

    public void restartGame() {
        initializeGame();
    }

    public Player getPlayer() {
        return player;
    }

    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    public int getCurrentScore() {
        return currentScore;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public int getGameWidth() {
        return GAME_WIDTH;
    }

    public int getGameHeight() {
        return GAME_HEIGHT;
    }

    // Agrega este método para acceso desde otros paneles
    public GameConfig getGameConfig() {
        return this.gameConfig;
    }
}
