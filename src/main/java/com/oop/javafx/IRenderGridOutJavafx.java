package com.oop.javafx;

import com.oop.tetris.IRenderGridOut;
import javafx.scene.layout.StackPane;

public interface IRenderGridOutJavafx extends IRenderGridOut {
    void resizeCanvas();
    StackPane getRoot();
    void changeTheCursor();
    void DownThePage();
    void DownThePage(int page);
    int getThePageIdx();
    int getMenuCursor();
    void DeleteIPtField();
    void DeletePORTtField();
    void renderGameOver();
    void setOnRestart(Runnable onRestart);
    void showWaitingConnecting(int port);
    int getPORT();
    void drawRivalGrid();
    void drawRivalAbsentBanner();
    void showConnectionError(String ip, int port, String reason);
    String getIP();
    void showConnecting(String ip, int port);
    void resetConnectionState();
}