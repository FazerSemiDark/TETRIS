package com.oop.tetris;

public interface INetworkStatus {
    void showWaitingConnecting(int port);
    void showConnecting(String ip, int port);
    void showConnectionError(String ip, int port, String reason);
    void resetConnectionState();
}