package com.example.hangman.model;


public class Progress {
    private int id;
    private String difficulty;
    private int lastLevel;
    private boolean completed;

    public Progress(int id, String difficulty, int lastLevel) {
        this.id = id;
        this.difficulty = difficulty;
        this.lastLevel = lastLevel;
    }

    public Progress(String difficulty, int lastLevel) {
        this.difficulty = difficulty;
        this.lastLevel = lastLevel;
    }

    public int getId() {
        return id;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public int getLastLevel() {
        return lastLevel;
    }

    public void setLastLevel(int lastLevel) {
        this.lastLevel = lastLevel;
    }

    public boolean isCompleted() { return completed;}

    public void setCompleted(boolean completed) { this.completed = completed; }
}
