package com.example.hangman.model;
import java.util.Random;

public class Word {
    private int id;
    private String value;
    private char[] hiddenWord;
    private String category;
    private String difficulty;

    public Word(int id, String value, String category, String difficulty) {
        this.id = id;
        this.value = value;
        this.category = category;
        this.difficulty = difficulty;

        this.hiddenWord = new char[value.length()];
        for (int i = 0; i < hiddenWord.length; i++) {
            hiddenWord[i] = '_';
        }
    }
    public int getId() {
        return id;
    }

    public String getValue() {
        return value;
    }

    public char[] getHiddenWord() {
        return hiddenWord;
    }

    public String getCategory() {
        return category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public boolean revealLetter(char letter) {
        boolean found = false;
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) == letter) {
                hiddenWord[i] = letter;
                found = true;
            }
        }
        return found;
    }

    public boolean isCompleted() {
        for (char c : hiddenWord) {
            if (c == '_') return false;
        }
        return true;
    }
    public char revealRandomHiddenLetter() {
        Random random = new Random();

        while (true) {
            int index = random.nextInt(value.length());
            if (hiddenWord[index] == '_') {
                hiddenWord[index] = value.charAt(index);
                return hiddenWord[index];
            }
        }
    }
}
