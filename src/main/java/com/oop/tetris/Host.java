package com.oop.tetris;

import java.io.*;
import java.net.*;

public class Host extends AbstractPeer {
    private final int port;

    // Ссылка на ServerSocket, чтобы stop() мог его закрыть и прервать accept()
    private volatile ServerSocket serverSocket;

    public Host(int port) { this.port = port; }

    @Override
    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Сервер запущен на порту " + port + ". Ожидание подключения...");

            Socket client;
            try {
                client = serverSocket.accept();
            } catch (SocketException e) {
                // accept() прерван из-за stop() — это нормальная отмена
                System.out.println("Ожидание подключения отменено.");
                return;
            }

            if (cancelled) {
                closeQuietly(client);
                return;
            }

            System.out.println("Клиент подключён: " + client.getInetAddress().getHostAddress());

            closeQuietly(serverSocket);
            serverSocket = null;
            client.setSoTimeout(5000);

            if (!Handshake.serverSide(client.getInputStream(), client.getOutputStream())) {
                System.out.println("Рукопожатие не пройдено. Разрыв.");
                closeQuietly(client);
                if (!cancelled) notifyError();
                return;
            }
            System.out.println("Рукопожатие успешно.");
            client.setSoTimeout(0);

            if (cancelled) {
                closeQuietly(client);
                return;
            }

            this.socket = client;
            initStreams();

            // Сообщаем игре, что можно стартовать
            if (!cancelled) notifyReady();

        } catch (java.net.SocketTimeoutException e) {
            System.out.println("Рукопожатие не пройдено: клиент не отвечает.");
            if (!cancelled) notifyError();
        } catch (IOException e) {
            if (!cancelled) {
                System.out.println("Ошибка сервера: " + e.getMessage());
                notifyError();
            }
        } finally {
            closeQuietly(serverSocket);
            serverSocket = null;
        }
    }

    // Закрывает ServerSocket, чтобы прервать accept()
    @Override
    public void stop() {
        super.stop();
        closeQuietly(serverSocket);
        serverSocket = null;
    }
}