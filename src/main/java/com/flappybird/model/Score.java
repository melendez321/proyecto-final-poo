package com.flappybird.model;

import java.time.LocalDateTime;

public class Score implements Comparable<Score> {
    private int id;
    private String playerName;
    private int points;
    private String difficulty;
    private LocalDateTime datePlayed;
    
    public Score(String playerName, int points, String difficulty) {
        this.playerName = playerName;
        this.points = points;
        this.difficulty = difficulty;
        this.datePlayed = LocalDateTime.now();
    }
    
    public Score(int id, String playerName, int points, String difficulty, LocalDateTime datePlayed) {
        this.id = id;
        this.playerName = playerName;
        this.points = points;
        this.difficulty = difficulty;
        this.datePlayed = datePlayed;
    }
    
    @Override
    public int compareTo(Score other) {
        return Integer.compare(other.points, this.points);
    }
    
    public int getId() { return id; }
    public String getPlayerName() { return playerName; }
    public int getPoints() { return points; }
    public String getDifficulty() { return difficulty; }
    public LocalDateTime getDatePlayed() { return datePlayed; }
}
