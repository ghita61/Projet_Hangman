package com.example.hangman.dao;

import com.example.hangman.database.connection.DatabaseConnection;
import com.example.hangman.model.Progress;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ProgressDAO {

    public Progress getProgressByDifficulty(String difficulty) {
        String sql = "SELECT * FROM progress WHERE difficulty = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, difficulty);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Progress(
                        rs.getInt("id"),
                        rs.getString("difficulty"),
                        rs.getInt("last_level")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateLastLevel(String difficulty, int newLevel) {
        String sql = "UPDATE progress SET last_level = ? WHERE difficulty = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, newLevel);
            stmt.setString(2, difficulty);
            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void markDifficultyCompleted(String difficulty) {
        String sql = "UPDATE progress SET completed = TRUE WHERE difficulty = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, difficulty);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static boolean isDifficultyCompleted(String difficulty) {
        String sql = "SELECT completed FROM progress WHERE difficulty = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, difficulty);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getBoolean("completed");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public void resetProgress(String difficulty) {
        String sql = "UPDATE progress SET last_level = 1, completed = FALSE WHERE difficulty = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, difficulty);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void markDifficultyUncompleted(String difficulty) {
        String sql = "UPDATE progress SET completed = FALSE WHERE difficulty = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, difficulty);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
