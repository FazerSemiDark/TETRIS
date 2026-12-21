package com.oop.javafx;

import com.oop.tetris.RenderGridInterfaceOut;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;

public interface RenderGridInterfaceOutJavafx extends RenderGridInterfaceOut {
    void resizeCanvas();
    StackPane getRoot();
    void changeTheCursor();
    void DownThePage();
    void DownThePage(int page);
    int getThePageIdx();
    int getMenuCursor();
    void DeleteIPtField();
    void DeletePORTtField();
    void defeatAlert();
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
