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
                if(xCoords[PointIndex[0]] < figure.getCountFillCells()/2){
                    figureBasePoint[0]++;
                }
                else {
                    figureBasePoint[0]--;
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
    // обновляет отображение фигуры
//    private int field_update() {
//        // координаты точек в поле
//        int[] xCoords = new int[4];
//        int[] yCoords = new int[4];
//        int[] lastXCoords = new int[4];
//        int[] lastYCoords = new int[4];
//        int res = 0;
//        // очищает предыдущие точки
//        int i = 0;
//
////        for (int j = 0; j < 4; j++) {
////            System.out.println((figureCoords[j][0] + figureBasePoint[1]) + ", " + (figureCoords[j][1] + figureBasePoint[0]));
////        }
////        System.out.println();
//
//        for (i = 0; i < 4; i++) { // сначала проверяем все точки
//            lastXCoords[i] = lastFigureCoords[i][1] + lastFigureBasePoint[0];
//            lastYCoords[i] = lastFigureCoords[i][0] + lastFigureBasePoint[1];
//            if(lastYCoords[i] < 0 || lastXCoords[i] < 0 || lastXCoords[i] >= TetrisGridObj.cols) {
//                break;
//            }
//            else if (lastYCoords[i] >= TetrisGridObj.rows - 1) { // если фигура дошла до конца, то запускаем новую
//                System.out.println("НАЧАЛО");
//                res = 5;
//                lockFigure();
//                break;
//            }
//            //TetrisCellObj.setEmpty(lastXCoords,lastYCoords);
//        }
//        for (int j = 0; j < i; j++) { // потом очищаем
//            TetrisGridObj.setEmptyCell(lastXCoords[j], lastYCoords[j]);
//        }
//        // рисует новые
//        for (i = 0; i < 4; i++) { // сначала проверяем все точки
//            xCoords[i] = figureCoords[i][1] + figureBasePoint[0]; // координаты по x
//            yCoords[i] = figureCoords[i][0] + figureBasePoint[1]; // коордлинаты по y
//
//            if (yCoords[i] < 0) break;
//            else if (xCoords[i] < 0) {// если фигура вышла за границу слева, то двигаем её вправо, возвращая 1
//                System.out.println("БЛЯЯЯЯЯф");
//                res = 1;
//                return res;
//            }
//            else if(xCoords[i] >= TetrisGridObj.cols) { // если фигура вышла за границу справа, то двигаем её влево, возвращая -1
//                res = -1;
//                return res;
//            }
//            if (TetrisGridObj.isFull(xCoords[i], yCoords[i])) {
//                //если здесь уже есть точка
//
//                if (xCoords[i] < lastXCoords[i]) { // то двигаем её вправо
//                    figureBasePoint[0] += 1 + figure.getCountFillCells() - 3;
//                    i = -1;
//                    break;
//                }
//                else if (xCoords[i] > lastXCoords[i]) { // то двигаем её влево
//                    figureBasePoint[0] -= 1 + figure.getCountFillCells() - 3;
//                    i = -1;
//                    break;
//                }
//                if (yCoords[i] - 1 == lastYCoords[i]) { // то запускаем новую фигуру
//                    i = -2;
//                    break;
//                }
//                break;
//            }
//        }
//        if (i == -1) {
//            for (int j = 0; j < 4; j++) { // двигает фигуру вправо/влево, если она заехала на другую
//                xCoords[j] = figureBasePoint[0] + figureCoords[j][1];
//                yCoords[j] = figureBasePoint[1] + figureCoords[j][0];
//                TetrisGridObj.setFillCell(xCoords[j], yCoords[j], figure.colour);
//                System.out.println("ЗАЕХАЛО НА ФИГУРУ");
//            }
//            return res;
//        }
//        else if (i == -2) {
//            for (int j = 0; j < 4; j++) { // запуск новой фигуры, если эта фигура столкнулась с уже имеющимися
//                TetrisGridObj.setFillCell(lastXCoords[j], lastYCoords[j], figure.colour);
//                System.out.println("НАЧАЛО2");
//                res = 5;
//            }
//            lockFigure();
//        }
//        else {
//            for (int j = 0; j < i; j++) { // рисуем точки
//                TetrisGridObj.setFillCell(xCoords[j], yCoords[j], figure.colour);
//            }
//        }
//        return res;
//    }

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