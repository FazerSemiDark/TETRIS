package com.oop.tetris;

import java.io.*;
import java.net.*;

public class Host {
    private volatile CellState[][] currentRivalGrid; // текущее состояние игрового поля противника
    private CellState[][] currentPlayerGrid; // текущее состояние игрового поля игрока

    private ObjectOutputStream out;

    public void CreateServer(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) { // создаём серверный сокет прослушивающий заданный порт
            System.out.println("Сервер запущен на порту " + port + ". Ожидание подключения...");
            Socket client = serverSocket.accept(); // ожидаем подключение клиента
            System.out.println("Клиент подключён: " + client.getInetAddress().getHostAddress());

            out = new ObjectOutputStream(new BufferedOutputStream(client.getOutputStream()));
            out.flush();

            // Чтение вынесено в общий класс
            GridReader.start(client, grid -> currentRivalGrid = grid);

        } catch (IOException e) {
            System.out.println("Ошибка сервера: " + e.getMessage());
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