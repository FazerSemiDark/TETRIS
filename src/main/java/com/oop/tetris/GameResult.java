package com.oop.tetris;

/** Результат завершённой игры. */
public final class GameResult {
    private final int score;
    private final int level;
    private final boolean multiplayer;
    private final Integer rivalScore; // null в одиночной игре

    public GameResult(int score, int level, boolean multiplayer, Integer rivalScore) {
        this.score = score;
        this.level = level;
        this.multiplayer = multiplayer;
        this.rivalScore = rivalScore;
    }

    public int getScore() { return score; }
    public int getLevel() { return level; }
    public boolean isMultiplayer() { return multiplayer; }
    public Integer getRivalScore() { return rivalScore; }
}