package com.flappybird.model;

public class Player {
    private float x;
    private float y;
    private float velocityY;
    private static final float GRAVITY = 0.4f;  // Antes: 0.6f (reducido para caída más lenta)
    private static final float JUMP_STRENGTH = -8f;  // Antes: -12f (reducido para salto más suave)
    
    public Player() {
        this.x = 100;
        this.y = 300;
        this.velocityY = 0;
    }
    
    public void update() {
        velocityY += GRAVITY;
        y += velocityY;
        if (velocityY > 8) {  // Antes: 10 (velocidad máxima de caída reducida)
            velocityY = 8;
        }
    }
    
    public void jump() {
        velocityY = JUMP_STRENGTH;
    }
    
    public float getX() {
        return x;
    }
    
    public float getY() {
        return y;
    }
    
    public int getWidth() {
        return 20;
    }
    
    public int getHeight() {
        return 20;
    }
}
