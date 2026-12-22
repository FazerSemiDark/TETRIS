package com.oop.tetris;

import java.io.*;
import java.net.*;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class GridReader {
    public static void start(Socket socket,
                             Consumer<CellState[][]> onGrid,
                             IntConsumer onGameOver,
                             Runnable onRestart,
                             Runnable onExitMenu) {
        Thread reader = new Thread(() -> {
            try (ObjectInputStream in = new ObjectInputStream(
                    new BufferedInputStream(socket.getInputStream()))) {
                while (true) {
                    Object obj = in.readObject();
                    if (obj instanceof NetMessage) {
                        NetMessage msg = (NetMessage) obj;
                        switch (msg.type) {
                            case GRID:
                                onGrid.accept(msg.grid);
                                break;
                            case GAME_OVER:
                                if (onGameOver != null) onGameOver.accept(msg.score);
                                break;
                            case RESTART:
                                if (onRestart != null) onRestart.run();
                                break;
                            case EXIT_MENU:
                                if (onExitMenu != null) onExitMenu.run();
                                break;
                        }
                    } else if (obj instanceof CellState[][]) {
                        // обратная совместимость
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