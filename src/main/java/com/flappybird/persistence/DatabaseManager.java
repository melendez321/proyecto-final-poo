package com.flappybird.persistence;

import com.flappybird.model.Score;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static DatabaseManager instance;
    private Connection connection;
    private static final String DB_URL = "jdbc:sqlite:flappybird.db";
    
    private DatabaseManager() {
        initializeDatabase();
    }
    
    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    private void initializeDatabase() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            String createTableSQL = "CREATE TABLE IF NOT EXISTS scores (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "player_name TEXT NOT NULL, " +
                    "points INTEGER NOT NULL, " +
                    "difficulty TEXT NOT NULL, " +
                    "date_played TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
            Statement stmt = connection.createStatement();
            stmt.execute(createTableSQL);
            System.out.println("Base de datos inicializada correctamente");
        } catch (SQLException e) {
            System.err.println("Error al inicializar la base de datos: " + e.getMessage());
        }
    }
    
    public void saveScore(Score score) {
        String sql = "INSERT INTO scores (player_name, points, difficulty) VALUES (?, ?, ?)";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, score.getPlayerName());
            pstmt.setInt(2, score.getPoints());
            pstmt.setString(3, score.getDifficulty());
            pstmt.executeUpdate();
            System.out.println("Score guardado: " + score.getPoints() + " puntos");
        } catch (SQLException e) {
            System.err.println("Error al guardar score: " + e.getMessage());
        }
    }
    
    public List<Score> getTopScores(int limit) {
        List<Score> topScores = new ArrayList<>();
        String sql = "SELECT * FROM scores ORDER BY points DESC LIMIT ?";
        
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String playerName = rs.getString("player_name");
                int points = rs.getInt("points");
                String difficulty = rs.getString("difficulty");
                String dateStr = rs.getString("date_played");
                LocalDateTime date = LocalDateTime.parse(dateStr.replace(" ", "T"));
                
                topScores.add(new Score(id, playerName, points, difficulty, date));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener top scores: " + e.getMessage());
        }
        
        return topScores;
    }
    
    public List<Score> getAllScores() {
        List<Score> scores = new ArrayList<>();
        String sql = "SELECT * FROM scores ORDER BY points DESC";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String playerName = rs.getString("player_name");
                int points = rs.getInt("points");
                String difficulty = rs.getString("difficulty");
                String dateStr = rs.getString("date_played");
                LocalDateTime date = LocalDateTime.parse(dateStr.replace(" ", "T"));
                
                scores.add(new Score(id, playerName, points, difficulty, date));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener scores: " + e.getMessage());
        }
        
        return scores;
    }
    
    public void clearAllScores() {
        String sql = "DELETE FROM scores";
        try {
            Statement stmt = connection.createStatement();
            stmt.execute(sql);
            System.out.println("Todos los scores han sido eliminados");
        } catch (SQLException e) {
            System.err.println("Error al limpiar scores: " + e.getMessage());
        }
    }
}
