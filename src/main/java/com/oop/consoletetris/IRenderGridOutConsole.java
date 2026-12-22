package com.oop.consoletetris;

import com.oop.tetris.IRenderGridOut;

public interface IRenderGridOutConsole extends IRenderGridOut {
    boolean setMpData(String data);
    void RenderMenu();
    void RenderMpMenu();
    void RenderMpConnection();
    void RenderMakeMp();
    void renderScores(int scores);
    void renderCombs(boolean hasCombs, int comb);
    int getPageIdx();
    String getIP();
    int getPORT();
    void wrongIP();
    void wrongPORT();
}