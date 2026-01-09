package com.example.hangman.dao;

import com.example.hangman.database.connection.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CoinsDAO {

    public int getCoins() {
        String sql = "SELECT amount FROM coins LIMIT 1";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("amount");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void updateCoins(int amount) {
        String sql = "UPDATE coins SET amount = amount + ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, amount);
            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public boolean hasEnoughCoins(int cost) {
        return getCoins() >= cost;
    }
}
