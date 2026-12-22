package com.oop.tetris;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

abstract class AbstractPeer implements NetworkPeer {
    protected Socket socket;
    protected ObjectOutputStream out;
    protected volatile boolean cancelled = false;

    private volatile CellState[][] currentRivalGrid;
    private CellState[][] currentPlayerGrid;

    private Consumer<CellState[][]> onRivalGrid;
    private Runnable onReady;
    private Runnable onError;
    private IntConsumer onRivalGameOver;
    private Runnable onRivalRestart;
    private Runnable onRivalExit;

    @Override public void setOnRivalGrid(Consumer<CellState[][]> cb) { this.onRivalGrid = cb; }
    @Override public void setOnReady(Runnable r) { this.onReady = r; }
    @Override public void setOnError(Runnable r) { this.onError = r; }
    @Override public void setOnRivalGameOver(IntConsumer r) { this.onRivalGameOver = r; }
    @Override public void setOnRivalRestart(Runnable r) { this.onRivalRestart = r; }
    @Override public void setOnRivalExit(Runnable r) { this.onRivalExit = r; }

    protected void notifyError() { if (onError != null) onError.run(); }
    protected void notifyReady() { if (onReady != null) onReady.run(); }

    protected void initStreams() throws IOException {
        out = new ObjectOutputStream(new BufferedOutputStream(socket.getOutputStream()));
        out.flush();

        GridReader.start(
                socket,
                grid -> {
                    currentRivalGrid = grid;
                    if (onRivalGrid != null) onRivalGrid.accept(grid);
                },
                score -> { if (onRivalGameOver != null) onRivalGameOver.accept(score); },
                () -> { if (onRivalRestart != null) onRivalRestart.run(); },
                () -> { if (onRivalExit != null) onRivalExit.run(); }
        );
    }

    @Override
    public synchronized void sendGrid() {
        if (out == null || currentPlayerGrid == null) return;
        sendObject(NetMessage.grid(currentPlayerGrid));
    }

    @Override public synchronized void sendGameOver(int score) { sendObject(NetMessage.gameOver(score)); }
    @Override public synchronized void sendRestart() { sendObject(NetMessage.restart()); }
    @Override public synchronized void sendExitMenu() { sendObject(NetMessage.exitMenu()); }

    private void sendObject(Object obj) {
        if (out == null) return;
        try {
            out.writeObject(obj);
            out.flush();
        } catch (IOException e) {
            System.out.println("Ошибка отправки: " + e.getMessage());
        }
    }

    @Override
    public void setPlayerGrid(CellState[][] playerGrid) {
        // Копируем, чтобы отправить снимок, а не ссылку на живой массив
        this.currentPlayerGrid = copyGrid(playerGrid);
    }

    @Override
    public void stop() {
        cancelled = true;
        closeQuietly(socket);
        socket = null;
    }

    protected static void closeQuietly(Closeable c) {
        if (c == null) return;
        try { c.close(); } catch (IOException ignored) {}
    }

    private static CellState[][] copyGrid(CellState[][] src) {
        if (src == null) return null;
        CellState[][] dst = new CellState[src.length][];
        for (int i = 0; i < src.length; i++) dst[i] = src[i].clone();
        return dst;
    }
}