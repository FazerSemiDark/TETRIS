package com.oop.tetris;

public abstract class RenderGridAbstr {
    protected abstract void render();
    protected abstract void setFillCell(int c, int r, CellState color);
    protected abstract void setEmptyCell(int r, int c);
    protected abstract void renderScores(int scores);
    protected abstract void renderCombs(boolean hasCombs,int Comb);
    protected abstract void RenderMenu();
    protected abstract void RenderMpMenu();
    protected abstract void RenderMpConnection();
    protected abstract void RenderMakeMp();
    protected abstract String getIP();
    protected abstract int getPORT();
    protected abstract void wrongIP();
    protected abstract void wrongPORT();
    protected abstract void setMultiplayer(boolean mp);
    protected abstract void renderRivalGrid(CellState[][] rivalGrid);
}
