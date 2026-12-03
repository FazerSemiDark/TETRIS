package com.oop.tetris;

public class Z extends Figure {
    public Z() {
        super(CellState.RED, // Colour
                new int[][] {{1,1}, {1,2}, {0,0}, {0,1}}, // Index List
                new int[][] { // Index Rotate Matrix
                {2,0}, {1,0}, {0,0},
                {2,1}, {1,1}, {0,1},
                {2,2}, {1,2}, {0,2}},
                true // canRotate
        );
    }
}

