package com.oop.tetris;

public class T extends Figure {

    public T() {
        super(CellState.VIOLET, // Colour
                new int[][] {{2,0},{2,1},{2,2},{1,1}},// indexList
                //{2,0},{2,1},{2,2},{1,1}
                new int[][] { // indexRotateMatrix
                {2,0}, {1,0}, {0,0},
                {2,1}, {1,1}, {0,1},
                {2,2}, {1,2}, {0,2}},
                true // canRotate
        );
    }
}
