package com.oop.tetris;

import java.io.*;
import java.net.*;
import java.util.function.Consumer;

public class GridReader {
    public static void start(Socket socket, Consumer<CellState[][]> onGrid) {
        Thread reader = new Thread(() -> {
            try (ObjectInputStream in = new ObjectInputStream(
                    new BufferedInputStream(socket.getInputStream()))) {
                while (true) {
                    Object obj = in.readObject();
                    if (obj instanceof CellState[][]) {
                        onGrid.accept((CellState[][]) obj);
                    }
                }
            } catch (EOFException e) {
                System.out.println("\nСоединение закрыто.");
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("\nОшибка чтения: " + e.getMessage());
            }
        });
        reader.setDaemon(true);
        reader.start();
    }
}