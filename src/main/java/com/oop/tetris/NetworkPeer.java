package com.oop.tetris;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

public interface NetworkPeer {
    void setOnRivalGrid(Consumer<CellState[][]> callback);
    void setOnReady(Runnable r);
    void setOnError(Runnable r);
    void setOnRivalGameOver(IntConsumer r);
    void setOnRivalRestart(Runnable r);
    void setOnRivalExit(Runnable r);

    void setPlayerGrid(CellState[][] playerGrid);
    void sendGrid();
    void sendGameOver(int score); // передаём счёт
    void sendRestart();
    void sendExitMenu();

    void start();
    void stop();
}