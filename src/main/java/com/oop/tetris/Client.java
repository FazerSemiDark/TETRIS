package com.oop.tetris;

import java.io.*;
import java.net.*;

public class Client extends AbstractPeer {
    private final String host;
    private final int port;

    public Client(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public void start() {
        try {
            Socket server = new Socket();
            this.socket = server; // сохраняем заранее, чтобы stop() мог закрыть

            server.connect(new InetSocketAddress(host, port), 5000);
//            System.out.println("Подключение к " + host + ":" + port);

            if (cancelled) {
                closeQuietly(server);
                return;
            }

            server.setSoTimeout(5000);

            if (!Handshake.clientSide(server.getInputStream(), server.getOutputStream())) {
//                System.out.println("Рукопожатие не пройдено: несовместимый сервер. Разрыв.");
                closeQuietly(server);
                if (!cancelled) notifyError();
                return;
            }
//            System.out.println("Рукопожатие успешно.");
            server.setSoTimeout(0);

            if (cancelled) {
                closeQuietly(server);
                return;
            }

            initStreams();

            if (!cancelled) notifyReady();

        } catch (java.net.SocketTimeoutException e) {
            if (!cancelled) {
//                System.out.println("Рукопожатие не пройдено: сервер не отвечает.");
                notifyError();
            }
        } catch (IOException e) {
            if (!cancelled) {
//                System.out.println("Ошибка подключения: " + e.getMessage());
                notifyError();
            }
        } finally {
            if (cancelled) {
                closeQuietly(socket);
                socket = null;
            }
        }
    }
}