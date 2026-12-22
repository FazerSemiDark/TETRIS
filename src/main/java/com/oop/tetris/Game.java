package com.oop.tetris;

import javafx.application.Platform;

import java.util.Arrays;
import java.util.Random;

public class Game {
    private boolean gameOver = false; // проиграл или игрок
    private int level = 1; // текущий уровень игры
    private int countFullLines = 0; // счётчик очищенных линий игроком, когда достигает 10, обнуляется, но level + 1

    private int TotalScores = 0;
    private double ScoresMod = 1;
    private boolean hasCleared = false;
    private double ClearLinesBonusMod = 1;

    private final int[] figureBasePoint = {3, -2}; // точка, от которой строим фигуру
    private final int[] lastFigureBasePoint = {3, -2}; // предыдущее состояние этой точки

    private Figure figure; // = getFigure();
    private int countFillCells; // количество клеток в фигуре

    private int[][] figureCoords; // координаты точек фигуры
    private int[][] lastFigureCoords; // их предыдущее состояние

    // Глобальные координаты точек
    private final int[] xCoords = new int[4];
    private final int[] yCoords = new int[4];
    private final int[] lastXCoords = new int[4];
    private final int[] lastYCoords = new int[4];

    // Служебный индекс для цикла отрисовки
    private final int[] pointIndex = {0};

    private final TetrisGrid tetrisGridObj;

    // Сетевой узел вынесен в отдельный объект (хост или клиент)
    private NetworkPeer peer;
    private boolean mpOn;

    private boolean mpErrorAlreadyFired = false;
    private Runnable onMultiplayerReady;
    private Runnable onMultiplayerError;
    private Runnable onMultiplayerExit;
    private Runnable onRivalRestartAction;

    // Состояние мультиплеерного окончания
    private boolean waitingForRival = false;      // я проиграл, жду соперника
    private boolean rivalGameOver = false;        // соперник проиграл
    private boolean bothGameOver = false;         // оба проиграли — можно показать кнопки
    private int rivalScores = 0;                  // счёт соперника (для отображения)

    public boolean isWaitingForRival() { return waitingForRival; }
    public boolean isBothGameOver() { return bothGameOver; }
    public int getTotalScores() { return TotalScores; }
    public int getRivalScores() { return rivalScores; }
    public boolean isMultiplayer() { return mpOn; }

    public void setOnMultiplayerReady(Runnable r) { this.onMultiplayerReady = r; }

    public void setOnMultiplayerError(Runnable r) {
        if (mpErrorAlreadyFired) {
            r.run();
        } else {
            this.onMultiplayerError = r;
        }
    }

    public void setOnMultiplayerExit(Runnable r) { this.onMultiplayerExit = r; }

    public void setOnRivalRestartAction(Runnable r) { this.onRivalRestartAction = r; }

    // передаём размер поля и реализацию RenderGrid
    public Game(int rows, int columns, IRenderGridGame render_grid) {
        tetrisGridObj = new TetrisGrid(rows, columns, render_grid);
        createFigure();
    }

    // передаём размер поля, реализацию RenderGrid и готовый сетевой узел (хост или клиент)
    public Game(int rows, int columns, IRenderGridGame render_grid, NetworkPeer peer) {
        tetrisGridObj = new TetrisGrid(rows, columns, render_grid);
        this.peer = peer;
        this.mpOn = true;
        wirePeer();
        createFigure();
    }

    // Подключаем колбэки сетевого узла к рендеру и приложению
    private void wirePeer() {
        peer.setOnRivalGrid(grid ->
                Platform.runLater(() -> tetrisGridObj.getRenderGrid().renderRivalGrid(grid)));

        peer.setOnReady(() -> {
            if (onMultiplayerReady != null) onMultiplayerReady.run();
        });

        peer.setOnError(() -> {
            mpErrorAlreadyFired = true;
            if (onMultiplayerError != null) onMultiplayerError.run();
        });

        peer.setOnRivalGameOver(score -> Platform.runLater(() -> onRivalGameOver(score)));
        peer.setOnRivalRestart(() -> Platform.runLater(this::onRivalRestart));
        peer.setOnRivalExit(() -> Platform.runLater(this::onRivalExit));
    }

    // Соперник проиграл
    private void onRivalGameOver(int score) {
        rivalGameOver = true;
        rivalScores = score;
        if (waitingForRival) {
            bothGameOver = true;
            tetrisGridObj.gameOverMpFinal(rivalScores);
        }
    }

    // Соперник запросил рестарт
    private void onRivalRestart() {
        resetAfterGameOver();
        if (onRivalRestartAction != null) onRivalRestartAction.run();
    }

    // Соперник вышел в меню
    private void onRivalExit() {
        if (onMultiplayerExit != null) onMultiplayerExit.run();
    }

    public boolean startMultiplayer() {
        if (peer == null) {
            gameOver = true;
            return false;
        }
        new Thread(peer::start).start();
        return true;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public int getLevel() {
        return level;
    }

    // Создаёт новую фигуру
    protected void createFigure() {
        Random random = new Random();
        createFigure(random.nextInt(7));
    }

    // Создать определенную фигуру
    protected void createFigure(int num) {
        switch (num) {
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

    protected int[][] getGlobalCoords() {
        int[][] GlobalCoords = new int[2][4];
        GlobalCoords[0] = Arrays.copyOf(xCoords, 4);
        GlobalCoords[1] = Arrays.copyOf(yCoords, 4);
        return GlobalCoords;
    }

    // Отрисовывает игровое поле
    public void renderField() {
        tetrisGridObj.makeField();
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
        clearLastPoints(lastXCoords, lastYCoords);
        if (hasCollision()) {
            if (yCoords[pointIndex[0]] < 0) {
                figureDraw(xCoords, yCoords, pointIndex[0]);
                pointIndex[0] = 0;
            } else {
                if (xCoords[pointIndex[0]] < figure.getMatrixSize() / 2) {
                    figureBasePoint[0] += 1 + figure.getMatrixSize() - 3;
                } else {
                    figureBasePoint[0] -= 1 + figure.getMatrixSize() - 3;
                }
                initGlobalCoords();
                if (hasCollision()) {
                    pointIndex[0] = 0;
                    figureBasePoint[0] = lastFigureBasePoint[0];
                    for (int i = 0; i < countFillCells; i++) {
                        figureCoords[i][0] = lastFigureCoords[i][0];
                        figureCoords[i][1] = lastFigureCoords[i][1];
                    }
                    figure.setIdxL(figureCoords);
                    initGlobalCoords();
                }
                figureDraw(xCoords, yCoords, countFillCells);
            }
        } else {
            figureDraw(xCoords, yCoords, countFillCells);
        }
    }

    public void figureLefter() {
        saveLastPosition();
        figureBasePoint[0]--;
        initGlobalCoords();
        clearLastPoints(lastXCoords, lastYCoords);
        if (hasCollision()) {
            figureBasePoint[0]++;
            initGlobalCoords();
            if (yCoords[pointIndex[0]] < 0) {
                figureDraw(xCoords, yCoords, pointIndex[0]);
                pointIndex[0] = 0;
            } else {
                figureDraw(xCoords, yCoords, countFillCells);
            }
        } else {
            figureDraw(xCoords, yCoords, countFillCells);
        }
    }

    public void figureRighter() {
        saveLastPosition();
        figureBasePoint[0]++;
        initGlobalCoords();
        clearLastPoints(lastXCoords, lastYCoords);
        if (hasCollision()) {
            figureBasePoint[0]--;
            initGlobalCoords();
            if (yCoords[pointIndex[0]] < 0) {
                figureDraw(xCoords, yCoords, pointIndex[0]);
                pointIndex[0] = 0;
            } else {
                figureDraw(xCoords, yCoords, countFillCells);
            }
        } else {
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
        clearLastPoints(lastXCoords, lastYCoords);
        if (hasCollision()) {
            if (yCoords[pointIndex[0]] < 0) {
                figureDraw(xCoords, yCoords, pointIndex[0]);
                pointIndex[0] = 0;
                return false;
            } else {
                figureBasePoint[1]--;
                initGlobalCoords();
                figureDraw(xCoords, yCoords, countFillCells);
                clearLines();
                createFigure();
                return true;
            }
        } else {
            figureDraw(xCoords, yCoords, countFillCells);
        }
        return false;
    }

    // Отрисовывает фигуру на игровом поле
    private void figureDraw(int[] currentXCoords, int[] currentYCoords, int iterationMax) {
        for (int i = 0; i < iterationMax; i++) {
            if (yCoords[i] >= 0) {
                tetrisGridObj.setFillCell(currentXCoords[i], currentYCoords[i], figure.getColour());
            }
        }
        setPlayerGrid();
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
            if (lastYCoords[i] < 0 || lastXCoords[i] < 0 || lastXCoords[i] >= tetrisGridObj.getCols()) {
                break;
            }
            tetrisGridObj.setEmptyCell(lastXCoords[i], lastYCoords[i]);
        }
    }

    private boolean hasCollision() {
        for (int i = 0; i < 4; i++) {
            if (yCoords[i] < 0) {
                pointIndex[0] = i;
                return true;
            }
            if (yCoords[i] >= tetrisGridObj.getRows()) {
                pointIndex[0] = i;
                return true;
            }
            if (xCoords[i] < 0 || xCoords[i] > tetrisGridObj.getCols() - 1) {
                pointIndex[0] = i;
                return true;
            }
            if (tetrisGridObj.isFull(xCoords[i], yCoords[i])) {
                pointIndex[0] = i;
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
        double score = 0;
        // Проверяем не вышла ли какая-нибудь точка фигуры за пределы игрового поля
        for (int i = 0; i < countFillCells; i++) {
            if (yCoords[i] < 0) {
                gameOver = true;
                return;
            }
        }

        int y;
        boolean lastHasCleared = hasCleared; // была ли очистка линии на предыдущей фигуре
        hasCleared = false;
        // Проверяем нет ли полных линий в тех точках, в которых зафиксировалась фигура
        for (int j = 0; j < countFillCells; j++) {
            y = lastYCoords[j];
            while (tetrisGridObj.lineIsFull(y)) { // пока есть полные линии в точках, где зафиксировалась фигура
                tetrisGridObj.setEmptyLine(y); // очищаем линии
                for (int i = y - 1; i >= 0; i--) { // после очистки сдвигаем все линии, что были выше вниз на одну
                    tetrisGridObj.replaceLine(i, i + 1);
                }

                countFullLines++;
                hasCleared = true;
                score = score * 2 + 100; // добавляем очки за стирание линий
                if (countFullLines >= 10) { // проверяем достаточно ли игрок очистил линий для повышения уровня
                    level++;
                    ScoresMod *= 1.5; // увеличиваем приход очков при повышении уровня
                    countFullLines = 0;
                }
            }
        }
        if (hasCleared == lastHasCleared && hasCleared) {
            ClearLinesBonusMod *= 1.5;
            tetrisGridObj.setCombs(true, (int) (ClearLinesBonusMod) + 1);
            score *= ClearLinesBonusMod;
        } else {
            ClearLinesBonusMod = 1;
            tetrisGridObj.setCombs(false, (int) (ClearLinesBonusMod));
        }
        // добавляем к общему колличеству очки за очистку линий и проёденное фигурой расстояние
        TotalScores += (int) (score * ScoresMod) + (int) ((int) (yCoords[3] / 2.5) * ScoresMod);
        tetrisGridObj.setScores(TotalScores); // отображаем очки
    }

    // Обновляем состояние сетки в классе Client или Host при каждом изменении для последующей отправки её к хосту или клиенту
    private void setPlayerGrid() {
        if (!mpOn || peer == null) return;
        peer.setPlayerGrid(tetrisGridObj.snapshot());
        peer.sendGrid(); // отправляем своё поле
    }

    public void renderPause(boolean IsPause) {
        tetrisGridObj.renderPause(IsPause);
    }

    public void restart() {
        tetrisGridObj.restart();
    }

    public void gameOver() {
        if (mpOn) {
            if (bothGameOver) return; // уже показали финал

            if (!waitingForRival) {
                // Я только что проиграл
                waitingForRival = true;
                tetrisGridObj.gameOverMp(); // экран «ожидание другого игрока»
                if (peer != null) peer.sendGameOver(TotalScores); // сообщаем сопернику

                if (rivalGameOver) {
                    // Соперник уже проиграл раньше — сразу финал
                    bothGameOver = true;
                    tetrisGridObj.gameOverMpFinal(rivalScores);
                }
            }
        } else {
            tetrisGridObj.gameOver();
        }
    }

    // Останавливает сетевой узел (если он есть). Вызывается при отмене из меню
    public void stopMultiplayer() {
        if (peer != null) {
            peer.stop();
            peer = null;
        }
        mpOn = false;
    }

    // Вызывается из UI при нажатии «Рестарт» после окончания мультиплеера
    public void requestRestart() {
        if (!mpOn) {
            restart();
            return;
        }
        if (peer != null) peer.sendRestart();   // отправляем сопернику
        resetAfterGameOver();
        if (onRivalRestartAction != null) onRivalRestartAction.run(); // приложение пересоздаст Game с тем же peer
    }

    // Вызывается из UI при нажатии «В меню» после окончания мультиплеера
    public void requestExitToMenu() {
        if (peer != null) {
            peer.sendExitMenu();
            peer.stop();
            peer = null;
        }
        mpOn = false;
        waitingForRival = false;
        rivalGameOver = false;
        bothGameOver = false;
        if (onMultiplayerExit != null) onMultiplayerExit.run();
    }

    private void resetAfterGameOver() {
        waitingForRival = false;
        rivalGameOver = false;
        bothGameOver = false;
    }
}