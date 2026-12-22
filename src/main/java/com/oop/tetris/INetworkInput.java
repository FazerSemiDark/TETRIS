package com.oop.tetris;

public interface INetworkInput {
    String getIP();
    int getPORT();
    void wrongIP();
    void wrongPORT();
    void DeleteIPtField();
    void DeletePORTtField();
}