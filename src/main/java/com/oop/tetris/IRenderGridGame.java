package com.oop.tetris;

public interface IRenderGridGame {
    void render();
    void setFillCell(int c, int r, CellState color);
    void setEmptyCell(int r, int c);
    void renderScores(int scores);
    void renderRivalScores(int scores);
    void renderCombs(boolean hasCombs,int Comb);
    String getIP();
    void wrongIP();
    int getPORT();

    void Restart();

    void RenderControlPage();

    void wrongPORT();
    void renderRivalGrid(CellState[][] rivalGrid);
    void renderPause(boolean isPause);
    void restart();
    void renderGameOver();
    void renderGameOverMp();
}

//public abstract class RenderGridAbstr {
//    protected abstract void render();
//    protected abstract void setFillCell(int c, int r, CellState color);
//    protected abstract void setEmptyCell(int r, int c);
//    protected abstract void renderScores(int scores);
//    protected abstract void renderCombs(boolean hasCombs,int Comb);
//    protected abstract void RenderMenu();
//    protected abstract void RenderMpMenu();
//    protected abstract void RenderMpConnection();
//    protected abstract void RenderMakeMp();
//    protected abstract String getIP();
//    protected abstract void wrongIP();
//    protected abstract int getPORT();
//    protected abstract void wrongPORT();
//    protected abstract void renderRivalGrid(CellState[][] rivalGrid);
//}
