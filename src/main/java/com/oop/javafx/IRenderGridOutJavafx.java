package com.oop.javafx;

import com.oop.tetris.*;

public interface IRenderGridOutJavafx extends IRenderGridOut, INetworkInput, INetworkStatus {
    void resizeCanvas();
    javafx.scene.layout.StackPane getRoot();
    void changeTheCursor();
    void DownThePage();
    void DownThePage(int page);
    int getThePageIdx();
    int getMenuCursor();
    void setOnRestart(Runnable onRestart);
    void drawRivalGrid();
    void drawRivalAbsentBanner();
    void resetCanvasSize();
}