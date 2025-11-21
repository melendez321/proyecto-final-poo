package com.flappybird.model;

public class Obstacle {
    private float x;
    private final float y;
    private final int width;
    private final int height;
    private final float speed;
    private boolean scored;
    
    public Obstacle(float x, float y, int height) {
        this.x = x;
        this.y = y;
        this.height = height;
        this.width = 50;
        this.speed = 5.0f;
        this.scored = false;
    }
    
    public void update() {
        x -= speed;
    }
    
    public boolean isOffScreen() {
        return x + width < 0;
    }
    
    public boolean hasPlayerPassed(float playerX) {
        return playerX > x + width && !scored;
    }
    
    public void markAsScored() {
        scored = true;
    }
    
    public float getX() { return x; }
    public float getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public float getSpeed() { return speed; }
    public boolean isScored() { return scored; }
}
