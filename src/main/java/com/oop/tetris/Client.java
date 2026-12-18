package com.oop.tetris;

import java.io.*;
import java.net.*;
import java.util.function.Consumer;

public class Client {
    private volatile CellState[][] currentRivalGrid;
    private CellState[][] currentPlayerGrid;

    private ObjectOutputStream out;

    private Consumer<CellState[][]> onRivalGrid;

    public void setOnRivalGrid(Consumer<CellState[][]> callback) {
        this.onRivalGrid = callback;
    }

    public void CreateClient(String host, int port) {
        try {
            Socket server = new Socket();
            server.connect(new InetSocketAddress(host, port), 5000);
            System.out.println("Подключено к " + host + ":" + port);

            out = new ObjectOutputStream(new BufferedOutputStream(server.getOutputStream()));
            out.flush();

            // Чтение вынесено в общий класс
            GridReader.start(server, grid -> {
                currentRivalGrid = grid;
                if (onRivalGrid != null) onRivalGrid.accept(grid); // вызываем при приходе, чтобы можно было отрисовать поле соперника независимо от хода игра игрока
            });

        } catch (IOException e) {
            System.out.println("Ошибка подключения: " + e.getMessage());
        }
    }

    public synchronized void sendGrid() {
        if (out == null || currentPlayerGrid == null) {
            return;
        }
        try {
            out.writeObject(currentPlayerGrid);
            out.flush();
        } catch (IOException e) {
            System.out.println("Ошибка отправки: " + e.getMessage());
        }
    }

    public CellState[][] getRivalGrid() {
        return currentRivalGrid;
    }

    public void setPlayerGrid(CellState[][] playerGrid) {
        // Копируем, чтобы отправить снимок, а не ссылку на живой массив
        this.currentPlayerGrid = copyGrid(playerGrid);
    }

    private static CellState[][] copyGrid(CellState[][] src) {
        if (src == null) return null;
        CellState[][] dst = new CellState[src.length][];
        for (int i = 0; i < src.length; i++) {
            dst[i] = src[i].clone();
        }
        return dst;
    }
}