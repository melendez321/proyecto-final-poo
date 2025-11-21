package com.flappybird.model;

public class GameConfig {
    private String playerName;
    private String difficulty;
    private boolean soundEnabled;
    private int volume;

    public GameConfig() {
        this.playerName = "Jugador";
        this.difficulty = "Medio";
        this.soundEnabled = true;
        this.volume = 80;
    }
    public GameConfig(String playerName, String difficulty, boolean soundEnabled, int volume) {
        this.playerName = playerName;
        this.difficulty = difficulty;
        this.soundEnabled = soundEnabled;
        this.volume = Math.max(0, Math.min(100, volume));
    }
    public String getPlayerName() { return playerName; }
    public String getDifficulty() { return difficulty; }
    public boolean isSoundEnabled() { return soundEnabled; }
    public int getVolume() { return volume; }
}
