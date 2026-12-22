package com.oop.tetris;

import java.util.Arrays;
import java.util.Comparator;

public abstract class Figure {
    private final int matrixSize;
    private final CellState colour; // Colour
    private final boolean canRotate;
    private final int[][] indexRotateMatrix; // список перехода из одной координаты в другую при вращении
    private final int[][] indexList; // координаты точек в фигуре

    protected Figure(CellState color, int[][] indList, int[][] indLMatrix, boolean canRot) {
        this.colour = color;
        this.indexList = deepCopy(indList);
        this.indexRotateMatrix = indLMatrix;
        this.matrixSize = (int) Math.sqrt(indexRotateMatrix.length);
        this.canRotate = canRot;
    }

    private static int[][] deepCopy(int[][] src) {
        int[][] dst = new int[src.length][];
        for (int i = 0; i < src.length; i++) dst[i] = src[i].clone();
        return dst;
    }

    public CellState getColour() { return colour; }

    public int getCountFillCells() {
        return indexList.length;
    }

    public int getMatrixSize() {
        return matrixSize;
    }

    // возвращает координаты точек фигуры ввиде вложенного массива
    public int[][] getIdxL() {
        return deepCopy(indexList);
    }

    public void setIdxL(int[][] NewIndexList) {
        for (int i = 0; i < indexList.length; i++) {
            System.arraycopy(NewIndexList[i], 0, indexList[i], 0, 2);
        }
    }

    // вращение фигуры
    public void figureRotate() {
        if (!canRotate) {
            return;
        }

        for (int i = 0; i < indexList.length; i++) { // меняем координаты
            int[] idx = indexList[i];
            indexList[i] = indexRotateMatrix[idx[0] * matrixSize + idx[1]];
        }
        // сортируем массив
        Arrays.sort(indexList, Comparator.<int[]>comparingInt(p -> p[0]).reversed()
                .thenComparingInt(p -> p[1]));
    }
}