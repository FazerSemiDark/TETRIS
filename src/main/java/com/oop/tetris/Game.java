package com.oop.tetris;

import java.util.Random;

public class Game {
    private final int[] figureBasePoint = {3, -2}; // точка, от которой строим фигуру
    private final int[] lastFigureBasePoint = {3, -2}; // предыдущее состояние этой точки

    private Figure figure; // = getFigure();

    private int[][] figureCoords; // координаты точек фигуры
    private int[][] lastFigureCoords;// их предыдущее состояние

    //Глобальные координаты точек
    private int[] xCoords = new int[4];
    private int[] yCoords = new int[4];
    private int[] lastXCoords = new int[4];
    private int[] lastYCoords = new int[4];
    //служебный индекс для цикла отрисовки
    private int[] PointIndex={0};

    private final TetrisGrid TetrisGridObj;

    public Game(int rows, int columns, RenderGridAbstr render_grid) {//передаём размер поля и реализацию RenderGrid
        TetrisGridObj = new TetrisGrid(rows,columns,render_grid);
        createFigure();
    }


    private void createFigure() { // временно
        System.out.println("НОВАЯ ФИГУРА");
        Random random = new Random();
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

        figureCoords = figure.getIdxL();
        saveLastPosition();
        figureBasePoint[0] = 3; // рандомные число
        figureBasePoint[1] = -2; // не рандомн
    }
    public void render_field() {
        TetrisGridObj.makeField();
    }

    private void saveLastPosition() {
        lastFigureBasePoint[0] = figureBasePoint[0];
        lastFigureBasePoint[1] = figureBasePoint[1];
        lastFigureCoords = figure.getIdxL();
    }

    // вращает фигуру
    public void figureRotation() {
        saveLastPosition();
        figure.figureRotate();
        figureCoords = figure.getIdxL();
        InitGlobalCoords();
        clearLastPoints(lastXCoords,lastYCoords);
        if(HasCollision(xCoords,lastXCoords,yCoords,lastYCoords,PointIndex)) {
            if (yCoords[PointIndex[0]] < 0) {
                figureDraw(xCoords,yCoords,PointIndex[0]);
                PointIndex[0]=0;
                return;
            }
            else {
                if(xCoords[PointIndex[0]] < figure.getMatrixSize()/2){
                    figureBasePoint[0] += 1 + figure.getMatrixSize() - 3;
                    System.out.println(figure.getMatrixSize());
                }
                else {
                    figureBasePoint[0] -= 1 + figure.getMatrixSize() - 3;
                }
                InitGlobalCoords();
                if(HasCollision(xCoords,lastXCoords,yCoords,lastYCoords,PointIndex)){
                    PointIndex[0]=0;
                    figureBasePoint[0] = lastFigureBasePoint[0];
                    for(int i = 0;i<4;i++){
                        figureCoords[i][0] = lastFigureCoords[i][0];
                        figureCoords[i][1] = lastFigureCoords[i][1];
                    }
                    figure.setIdxL(figureCoords);
                    InitGlobalCoords();
                }
                figureDraw(xCoords,yCoords,4);

            }
        }
        else {
            figureDraw(xCoords,yCoords,4);
        }
    }

    public void figure_lefter() {
        saveLastPosition();
        figureBasePoint[0]--;
        InitGlobalCoords();
        clearLastPoints(lastXCoords,lastYCoords);
        if(HasCollision(xCoords,lastXCoords,yCoords,lastYCoords,PointIndex)) {
            figureBasePoint[0]++;
            InitGlobalCoords();
            if (yCoords[PointIndex[0]] < 0) {
                figureDraw(xCoords,yCoords,PointIndex[0]);
                PointIndex[0]=0;
                return;
            }
            else {
                figureDraw(xCoords,yCoords,4);
            }

        }
        else {
            figureDraw(xCoords,yCoords,4);
        }

    }

    public void figure_righter() {
        saveLastPosition();
        figureBasePoint[0]++;
        InitGlobalCoords();
        clearLastPoints(lastXCoords,lastYCoords);
        if(HasCollision(xCoords,lastXCoords,yCoords,lastYCoords,PointIndex)) {
            figureBasePoint[0]--;
            InitGlobalCoords();
            if (yCoords[PointIndex[0]] < 0) {
                figureDraw(xCoords,yCoords,PointIndex[0]);
                PointIndex[0]=0;
                return;
            }
            else {
                figureDraw(xCoords,yCoords,4);
            }

        }
        else {
            figureDraw(xCoords,yCoords,4);
        }

    }

    // создает эффект гравитации, фигура постепенно снижается вниз
    public int figure_downer() {
        saveLastPosition();
        figureBasePoint[1]++;
        InitGlobalCoords();
        clearLastPoints(lastXCoords,lastYCoords);
        if (HasCollision(xCoords,lastXCoords,yCoords,lastYCoords,PointIndex)){
            if (yCoords[PointIndex[0]] < 0){
                figureDraw(xCoords,yCoords,PointIndex[0]);
                PointIndex[0]=0;
                return 0;
            }
            else {
                figureDraw(lastXCoords,lastYCoords,4);
                lockFigure();
                return 5;
            }
        }
        else {
            figureDraw(xCoords,yCoords,4);
        }
        return 0;
    }
    private void figureDraw(int[] CurrentXCoords, int[] CurrentYCoords, int IterationMax){
        for( int i = 0;i<IterationMax;i++){
            TetrisGridObj.setFillCell(CurrentXCoords[i],CurrentYCoords[i],figure.colour);
        }
    }
    private void InitGlobalCoords() {
        for(int i = 0;i<4;i++){
            lastXCoords[i] = lastFigureCoords[i][1] + lastFigureBasePoint[0];
            lastYCoords[i] = lastFigureCoords[i][0] + lastFigureBasePoint[1];
            xCoords[i] = figureCoords[i][1] + figureBasePoint[0];
            yCoords[i] = figureCoords[i][0] + figureBasePoint[1];
        }
    }
    private void clearLastPoints(int[] lastXCoords, int[] lastYCoords) {
        for(int i = 0;i<4;i++) {
            if(lastYCoords[i] < 0 || lastXCoords[i] < 0 || lastXCoords[i] >= TetrisGridObj.cols) {
                break;
            }
            TetrisGridObj.setEmptyCell(lastXCoords[i], lastYCoords[i]);
        }
    }
    private boolean HasCollision(int[]xCoords, int[] lastXCoords, int[] yCoords, int[] lastYCoords,int[] PointIndex){
        for (int i = 0;i<4;i++){
            if(yCoords[i] < 0){
                PointIndex[0] = i;
                return true;
            }
            if (yCoords[i] >= TetrisGridObj.rows){
                return true;
            }
            if(xCoords[i] < 0 || xCoords[i] > TetrisGridObj.cols-1){
                return true;
            }
            if (TetrisGridObj.isFull(xCoords[i], yCoords[i])) {
                return true;
            }
        }
        return false;
    }

    private void lockFigure()
    {
        int x = 0;
        for (int j = 0; j < figure.getCountFillCells(); j++) {
            x = lastFigureCoords[j][0] + lastFigureBasePoint[1];
            while (TetrisGridObj.lineIsFull(x)) {
                TetrisGridObj.setEmptyLine(x);
                for (int i = x - 1; i != 0; i--) {
                    TetrisGridObj.replaceLine(i, i + 1);
                }
            }
        }
        createFigure();
    }
}
