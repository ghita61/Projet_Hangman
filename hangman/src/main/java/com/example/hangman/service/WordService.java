package com.example.hangman.service;

import com.example.hangman.dao.WordDAO;
import com.example.hangman.model.Word;

public class WordService {

    private final WordDAO wordDAO = new WordDAO();

    public Word getRandomWordByDifficulty(String difficulty) {
        return wordDAO.getRandomWordByDifficulty(difficulty);
    }

    public int countWordsByDifficulty(String difficulty) {
        return wordDAO.countWordsByDifficulty(difficulty);
    }
}
