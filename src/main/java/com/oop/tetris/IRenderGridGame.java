package com.oop.tetris;

public interface IRenderGridGame {
    void render();
    void setFillCell(int c, int r, CellState color);
    void setEmptyCell(int r, int c);
    void renderScores(int scores);
    void renderRivalScores(int scores);
    void renderCombs(boolean hasCombs, int Comb);
    void renderRivalGrid(CellState[][] rivalGrid);
    void renderPause(boolean isPause);
    void restart();
    void renderGameOver();
    void renderGameOverMp();

    // методы ввода сетевых параметров
    String getIP();
    int getPORT();
    void wrongIP();
    void wrongPORT();

    void renderGameOverMpFinal(int rivalScores);
}