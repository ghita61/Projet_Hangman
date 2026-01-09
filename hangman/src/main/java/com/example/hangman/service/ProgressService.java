package com.example.hangman.service;

import com.example.hangman.dao.ProgressDAO;
import com.example.hangman.model.Progress;

public class ProgressService {

    private final ProgressDAO progressDAO = new ProgressDAO();

    public Progress getProgressByDifficulty(String difficulty) {
        return progressDAO.getProgressByDifficulty(difficulty);
    }

    public void updateLastLevel(String difficulty, int level) {
        progressDAO.updateLastLevel(difficulty, level);
    }

    public boolean isDifficultyCompleted(String difficulty) {
        return progressDAO.isDifficultyCompleted(difficulty);
    }

    public void markDifficultyCompleted(String difficulty) {
        progressDAO.markDifficultyCompleted(difficulty);
    }

    public void resetProgress(String difficulty) {
        progressDAO.resetProgress(difficulty);
        progressDAO.markDifficultyUncompleted(difficulty);
    }
}
