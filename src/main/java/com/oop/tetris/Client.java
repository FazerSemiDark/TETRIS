package com.oop.tetris;

import java.io.*;
import java.net.*;
import java.util.function.Consumer;

public class Client {
    private volatile CellState[][] currentRivalGrid;
    private CellState[][] currentPlayerGrid;

    private ObjectOutputStream out;

    private Consumer<CellState[][]> onRivalGrid;
    private Runnable onReady;
    private Runnable onError;

    public void setOnReady(Runnable r) { this.onReady = r; }
    public void setOnError(Runnable r) { this.onError = r; }

    public void setOnRivalGrid(Consumer<CellState[][]> callback) {
        this.onRivalGrid = callback;
    }

    public void CreateClient(String host, int port) {
        try {
            Socket server = new Socket();
            server.connect(new InetSocketAddress(host, port), 5000);
            System.out.println("Подключение к " + host + ":" + port);


            server.setSoTimeout(5000);
            InetAddress LocalIp = InetAddress.getLocalHost();
            if(LocalIp.getHostAddress().equals(host)){
                System.out.println("Подключение к своему же IP");
                server.close();
                if(onError != null) onError.run();
                return;
            }
            if (!Handshake.clientSide(server.getInputStream(), server.getOutputStream())) {
                System.out.println("Рукопожатие не пройдено: несовместимый сервер. Разрыв.");
                server.close();
                if (onError != null) onError.run();   // <-- ошибка
                return;
            }
            System.out.println("Рукопожатие успешно.");
            server.setSoTimeout(0);

            out = new ObjectOutputStream(new BufferedOutputStream(server.getOutputStream()));
            out.flush();

            GridReader.start(server, grid -> {
                currentRivalGrid = grid;
                if (onRivalGrid != null) onRivalGrid.accept(grid);
            });

            if (onReady != null) onReady.run();

        } catch (java.net.SocketTimeoutException e) {
            System.out.println("Рукопожатие не пройдено: сервер не отвечает.");
            if (onError != null) onError.run();
        } catch (IOException e) {
            System.out.println("Ошибка подключения: " + e.getMessage());
            if (onError != null) onError.run();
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