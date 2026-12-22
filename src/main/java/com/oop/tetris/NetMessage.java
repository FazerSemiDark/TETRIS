package com.oop.tetris;

import java.io.Serializable;

public class NetMessage implements Serializable {
    public enum Type { GRID, GAME_OVER, RESTART, EXIT_MENU }

    public final Type type;
    public final CellState[][] grid;
    public final int score; // только для GAME_OVER

    private NetMessage(Type type, CellState[][] grid, int score) {
        this.type = type;
        this.grid = grid;
        this.score = score;
    }

    public static NetMessage grid(CellState[][] grid) { return new NetMessage(Type.GRID, grid, 0); }
    public static NetMessage gameOver(int score)      { return new NetMessage(Type.GAME_OVER, null, score); }
    public static NetMessage restart()                { return new NetMessage(Type.RESTART, null, 0); }
    public static NetMessage exitMenu()               { return new NetMessage(Type.EXIT_MENU, null, 0); }
}