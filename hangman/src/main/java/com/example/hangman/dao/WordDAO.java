package com.example.hangman.dao;

import com.example.hangman.model.Word;
import com.example.hangman.database.connection.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class WordDAO {

    private static final String SQL_SELECT_COUNT = "SELECT COUNT(*) AS total FROM words WHERE difficulty = ?";
    private static final String SQL_SELECT_RANDOMIZE = "SELECT * FROM words WHERE difficulty = ? ORDER BY RAND() LIMIT 1";

    public Word getRandomWordByDifficulty(String difficulty) {


        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_RANDOMIZE)) {

            stmt.setString(1, difficulty);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Word(
                        rs.getInt("id"),
                        rs.getString("word"),
                        rs.getString("category"),
                        rs.getString("difficulty")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static int countWordsByDifficulty(String difficulty) {

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_COUNT)) {

            stmt.setString(1, difficulty);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

}
