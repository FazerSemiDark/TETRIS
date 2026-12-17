package com.oop.tetris;

import java.io.*;
import java.net.*;

public class Client {
    private volatile CellState[][] currentRivalGrid;
    private CellState[][] currentPlayerGrid;

    private ObjectOutputStream out;

    public void CreateClient(String host, int port) {
        try {
            Socket server = new Socket();
            server.connect(new InetSocketAddress(host, port), 5000);
            System.out.println("Подключено к " + host + ":" + port);

            out = new ObjectOutputStream(new BufferedOutputStream(server.getOutputStream()));
            out.flush();

            // Чтение вынесено в общий класс
            GridReader.start(server, grid -> currentRivalGrid = grid);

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
        currentPlayerGrid = playerGrid;
    }
}