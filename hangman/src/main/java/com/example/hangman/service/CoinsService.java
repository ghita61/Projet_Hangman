package com.example.hangman.service;

import com.example.hangman.dao.CoinsDAO;

public class CoinsService {

    private final CoinsDAO coinsDAO = new CoinsDAO();

    public int getCoins() {
        return coinsDAO.getCoins();
    }

    public void updateCoins(int amount) {
        coinsDAO.updateCoins(amount);
    }

    public boolean hasEnoughCoins(int cost) {
        return coinsDAO.hasEnoughCoins(cost);
    }
}
