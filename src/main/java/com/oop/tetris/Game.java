package com.oop.tetris;

import java.util.Random;

public class Game {
    private boolean gameOver;

    private final int[] figureBasePoint = {3, -2}; // точка, от которой строим фигуру
    private final int[] lastFigureBasePoint = {3, -2}; // предыдущее состояние этой точки

    private Figure figure; // = getFigure();
    private int countFillCells; // количество клеток в фигуре

    private int[][] figureCoords; // координаты точек фигуры
    private int[][] lastFigureCoords;// их предыдущее состояние

    // Глобальные координаты точек
    private final int[] xCoords = new int[4];
    private final int[] yCoords = new int[4];
    private final int[] lastXCoords;
    private final int[] lastYCoords = new int[4];

    // Служебный индекс для цикла отрисовки
    private final int[] pointIndex = {0};

    private final TetrisGrid TetrisGridObj;

    public Game(int rows, int columns, RenderGridAbstr render_grid) { // передаём размер поля и реализацию RenderGrid
        TetrisGridObj = new TetrisGrid(rows,columns,render_grid);
        createFigure();
        lastXCoords = new int[4];
        gameOver = false;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    // Создаёт новую фигуру
    private void createFigure() {
        System.out.println("НОВАЯ ФИГУРА");
        Random random = new Random();

//        // Для проверок
//        int number = random.nextInt(2);
//        switch (number) {
//            case 0: figure = new O();
//            break;
//            case 1: figure = new I();
//            break;
//        }

        int number = random.nextInt(7);
        switch (number) {
            case 0: figure = new T();
                break;
            case 1: figure = new S();
                break;
            case 2: figure = new Z();
                break;
            case 3: figure = new J();
                break;
            case 4: figure = new L();
                break;
            case 5: figure = new O();
                break;
            case 6: figure = new I();
                break;
        }

        countFillCells = figure.getCountFillCells(); // Узнаём из скольки клеток состоит полученная фигура
        figureCoords = figure.getIdxL();
        saveLastPosition();
        figureBasePoint[0] = 3;
        figureBasePoint[1] = -2;
    }

    // Отрисовывает игровое поле
    public void renderField() {
        TetrisGridObj.makeField();
    }

    private void saveLastPosition() {
        lastFigureBasePoint[0] = figureBasePoint[0];
        lastFigureBasePoint[1] = figureBasePoint[1];
        lastFigureCoords = figure.getIdxL();
    }

    // Вращает фигуру
    public void figureRotation() {
        saveLastPosition();
        figure.figureRotate();
        figureCoords = figure.getIdxL();
        initGlobalCoords();
        clearLastPoints(lastXCoords,lastYCoords);
        if (hasCollision()) {
            if (yCoords[pointIndex[0]] < 0) {
                figureDraw(xCoords,yCoords, pointIndex[0]);
                pointIndex[0] = 0;
            }
            else {
                if(xCoords[pointIndex[0]] < figure.getMatrixSize()/2){
                    figureBasePoint[0] += 1 + figure.getMatrixSize() - 3;
                    System.out.println(figure.getMatrixSize());
                }
                else {
                    figureBasePoint[0] -= 1 + figure.getMatrixSize() - 3;
                }
                initGlobalCoords();
                if(hasCollision()){
                    pointIndex[0]=0;
                    figureBasePoint[0] = lastFigureBasePoint[0];
                    for(int i = 0; i < countFillCells; i++){
                        figureCoords[i][0] = lastFigureCoords[i][0];
                        figureCoords[i][1] = lastFigureCoords[i][1];
                    }
                    figure.setIdxL(figureCoords);
                    initGlobalCoords();
                }
                figureDraw(xCoords, yCoords, countFillCells);
            }
        }
        else {
            figureDraw(xCoords, yCoords, countFillCells);
        }
    }

    public void figureLefter() {
        saveLastPosition();
        figureBasePoint[0]--;
        initGlobalCoords();
        clearLastPoints(lastXCoords,lastYCoords);
        if (hasCollision()) {
            figureBasePoint[0]++;
            initGlobalCoords();
            if (yCoords[pointIndex[0]] < 0) {
                figureDraw(xCoords, yCoords, pointIndex[0]);
                pointIndex[0] = 0;
            }
            else {
                figureDraw(xCoords, yCoords, countFillCells);
            }
        }
        else {
            figureDraw(xCoords, yCoords, countFillCells);
        }
    }

    public void figureRighter() {
        saveLastPosition();
        figureBasePoint[0]++;
        initGlobalCoords();
        clearLastPoints(lastXCoords,lastYCoords);
        if (hasCollision()) {
            figureBasePoint[0]--;
            initGlobalCoords();
            if (yCoords[pointIndex[0]] < 0) {
                figureDraw(xCoords, yCoords, pointIndex[0]);
                pointIndex[0] = 0;
            }
            else {
                figureDraw(xCoords, yCoords, countFillCells);
            }
        }
        else {
            figureDraw(xCoords, yCoords, countFillCells);
        }

    }

    // Создает эффект гравитации, фигура постепенно снижается вниз
    public boolean figureDowner() {
        if (gameOver) {
            return true;
        }
        saveLastPosition();
        figureBasePoint[1]++;
        initGlobalCoords();
        clearLastPoints(lastXCoords,lastYCoords);
        if (hasCollision()) {
            if (yCoords[pointIndex[0]] < 0) {
                figureDraw(xCoords, yCoords, pointIndex[0]);
                pointIndex[0] = 0;
                return false;
            }
            else {
                figureBasePoint[1]--;
                initGlobalCoords();
                figureDraw(xCoords, yCoords, countFillCells);
                clearLines();
                return true;
            }
        }
        else {
            figureDraw(xCoords, yCoords, countFillCells);
        }
        return false;
    }

    // Отрисовывает фигуру на игровом поле
    private void figureDraw(int[] currentXCoords, int[] currentYCoords, int iterationMax) {
        for (int i = 0; i < iterationMax; i++) {
            if (yCoords[i] >= 0) {
                TetrisGridObj.setFillCell(currentXCoords[i], currentYCoords[i], figure.colour);
            }
        }
    }

    private void initGlobalCoords() {
        for (int i = 0; i < countFillCells; i++) {
            lastXCoords[i] = lastFigureCoords[i][1] + lastFigureBasePoint[0];
            lastYCoords[i] = lastFigureCoords[i][0] + lastFigureBasePoint[1];
            xCoords[i] = figureCoords[i][1] + figureBasePoint[0];
            yCoords[i] = figureCoords[i][0] + figureBasePoint[1];
        }
    }

    private void clearLastPoints(int[] lastXCoords, int[] lastYCoords) {
        for (int i = 0; i < countFillCells; i++) {
            if (lastYCoords[i] < 0 || lastXCoords[i] < 0 || lastXCoords[i] >= TetrisGridObj.cols) {
                break;
            }
            TetrisGridObj.setEmptyCell(lastXCoords[i], lastYCoords[i]);
        }
    }

    private boolean hasCollision() {
        for (int i = 0; i < 4; i++) {
            if (yCoords[i] < 0) {
                pointIndex[0] = i;
                return true;
            }
            if (yCoords[i] >= TetrisGridObj.rows) {
                return true;
            }
            if (xCoords[i] < 0 || xCoords[i] > TetrisGridObj.cols-1) {
                return true;
            }
            if (TetrisGridObj.isFull(xCoords[i], yCoords[i])) {
                return true;
            }
        }
        return false;
    }

    public void hardDrop() {
        if (gameOver) return;
        while (!figureDowner()) {
            // figureDowner сам двигает и фиксирует
        }
    }

    private void clearLines() {
        for (int i = 0; i < countFillCells; i++) {
            if (yCoords[i] < 0) {
                gameOver = true;
                System.out.println("GAME OVER");
                return;
            }
        }

        int y;

        for (int j = 0; j < countFillCells; j++) {
            y = lastYCoords[j];
            while (TetrisGridObj.lineIsFull(y)) {
                TetrisGridObj.setEmptyLine(y);
                for (int i = y - 1; i >= 0; i--) {
                    TetrisGridObj.replaceLine(i, i + 1);
                }
            }
        }
        createFigure();
    }
}
