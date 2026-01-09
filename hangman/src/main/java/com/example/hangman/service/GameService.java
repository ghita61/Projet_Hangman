package com.example.hangman.service;


import com.example.hangman.model.Progress;
import com.example.hangman.model.Word;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class GameService {

    private final WordService wordService = new WordService();
    private final CoinsService coinsService = new CoinsService();
    private final ProgressService progressService = new ProgressService();

    private Word currentWord;
    private String currentDifficulty;
    private Progress progress;
    private int level = 1;
    private int attemptsLeft;
    private final int MAX_ATTEMPTS = 6;

    private Map<String, Set<Integer>> usedWordIdsByDifficulty = new HashMap<>();


    public Word startGame(String difficulty) {
        difficulty = difficulty.toLowerCase();
        currentDifficulty = difficulty;

        progress = progressService.getProgressByDifficulty(difficulty);
        if (progress == null) {
            progress = new Progress(difficulty, 1);
        }

        usedWordIdsByDifficulty.putIfAbsent(difficulty, new HashSet<>());
        Set<Integer> usedWordIds = usedWordIdsByDifficulty.get(difficulty);

        int totalWords = wordService.countWordsByDifficulty(difficulty);
        if (usedWordIds.size() >= totalWords) {
            progressService.markDifficultyCompleted(difficulty);
            return null;
        }


        Word word;
        do {
            word = wordService.getRandomWordByDifficulty(difficulty);
        } while (usedWordIds.contains(word.getId()));

        currentWord = word;
        usedWordIds.add(word.getId());
        attemptsLeft = MAX_ATTEMPTS;

        return currentWord;
    }


    public boolean isDifficultyFinished(String difficulty) {
        difficulty = difficulty.toLowerCase();
        return progressService.isDifficultyCompleted(difficulty);
    }

    public boolean hasMoreWordsInDifficulty(String difficulty) {
        difficulty = difficulty.toLowerCase();
        usedWordIdsByDifficulty.putIfAbsent(difficulty, new HashSet<>());
        Set<Integer> usedWordIds = usedWordIdsByDifficulty.get(difficulty);

        int totalWords = wordService.countWordsByDifficulty(difficulty);
        return usedWordIds.size() < totalWords;
    }

    public void resetDifficultyProgress(String difficulty) {
        difficulty = difficulty.toLowerCase();
        progressService.resetProgress(difficulty);
        usedWordIdsByDifficulty.put(difficulty, new HashSet<>());
    }

    public boolean guessLetter(char letter) {
        if (currentWord == null) return false;

        boolean correct = currentWord.revealLetter(letter);
        if (!correct) {
            attemptsLeft--;
        }
        return correct;
    }

    public boolean isWordCompleted() {
        if (currentWord == null) return false;
        return currentWord.isCompleted();
    }

    public void levelCompleted() {
        int nextLevel = progress.getLastLevel() + 1;
        progress.setLastLevel(nextLevel);
        progressService.updateLastLevel(currentDifficulty, nextLevel);
    }

    public int getCurrentLevel() {
        return progress.getLastLevel();
    }
    public void nextLevel() {
        level++;
    }

    public Word getCurrentWord() {
        return currentWord;
    }
    public void checkAndMarkDifficultyCompleted(String difficulty) {
        int totalWords = wordService.countWordsByDifficulty(difficulty);
        Set<Integer> usedWordIds = usedWordIdsByDifficulty.getOrDefault(difficulty, new HashSet<>());
        if (usedWordIds.size() >= totalWords) {
            progressService.markDifficultyCompleted(difficulty);
        }
    }

    public boolean useHint(Word word) {
        int hintCost = 5;

        if (!coinsService.hasEnoughCoins(hintCost)) {
            return false;
        }

        coinsService.updateCoins(-hintCost);
        word.revealRandomHiddenLetter();
        return true;
    }


    public int getCoins() {
        return coinsService.getCoins();
    }

    public void rewardPlayer() {
        coinsService.updateCoins(10);
    }

    public boolean isGameOver() {
        return attemptsLeft <= 0;
    }

    public int getAttemptsLeft() {
        return attemptsLeft;
    }
}
