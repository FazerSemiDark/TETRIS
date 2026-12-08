package com.oop.javafx;

import com.oop.tetris.CellState;
import com.oop.tetris.RenderGridAbstr;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

import java.awt.*;
import java.math.BigInteger;
import java.util.Optional;

public class RenderGrid extends RenderGridAbstr {
    private final Canvas canvas;
    private final GraphicsContext gc;

    private final int ROWS;
    private final int COLS;
    private final int CELL;

    private final Color BACKGROUND_COLOR = new Color(0, 0, 0, 1);
    private final Color GRID_COLOR = new Color(0.5, 0.5, 0.5, 1);

    private Runnable onRestart;

    public void setOnRestart(Runnable onRestart) {
        this.onRestart = onRestart;
    }

    public RenderGrid(){
        this(20,10,30);
    }

    // Конструктор принимает количество строк, столбцов и размер клетки + создаёт canvas нужного размера
    public RenderGrid(int rows, int cols, int cell) {
        this.ROWS = rows;
        this.COLS = cols;
        this.CELL = cell;
        this.canvas = new Canvas(COLS * CELL + 210, ROWS * CELL);
        this.gc = canvas.getGraphicsContext2D();
    }

    public Canvas getCanvas() {
        return canvas;
    }

    // Заливка фона
    @Override
    protected void render() {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        renderScores();
        drawGrid(); // рисуем сетку
    }
    protected void renderScores() {
        renderScores(0);//1 000 000 000
    }
    @Override
    protected void renderScores(int scores){
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(COLS * CELL+52, 100, 120, 50);
        String strScores = Integer.toString(scores);
        gc.setFill(Color.ANTIQUEWHITE);
        System.out.println(gc.getFont());
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_LIGHT, FontPosture.ITALIC,32));
        gc.fillText("СЧЁТ: ",COLS * CELL+52,100,100);
        gc.fillText(strScores,(COLS * CELL+90)-13*strScores.length()/2,150,500);
    }
    @Override
    protected void renderCombs(boolean hasCombs,int comb){
        if(hasCombs){
            gc.setFill(BACKGROUND_COLOR);
            gc.fillRect(COLS * CELL+52, 200, 120, 50);
            String strComb = "КОМБО X" + Integer.toString(comb);
            gc.setFill(Color.BLANCHEDALMOND);
            //System.out.println(gc.getFont());
            gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_LIGHT, FontPosture.ITALIC,32));
            gc.fillText(strComb,COLS * CELL+52,250,100);
        }
        else {
            gc.setFill(BACKGROUND_COLOR);
            gc.fillRect(COLS * CELL+52, 200, 120, 50);
        }
    };
    // Метод для рисования сетки между клетками
    private void drawGrid() {
        gc.setStroke(GRID_COLOR);
        gc.setLineWidth(1);

        for (int x = 0; x < COLS; x++) {
            for (int y = 0; y < ROWS; y++) {
                gc.strokeRect(x * CELL + 0.5, y * CELL + 0.5, CELL, CELL);
            }
        }
    }

    // Метод для закраски определённой клетки на определённых координатах (пока только зелёным)
    @Override
    protected void setFillCell(int c, int r, CellState color) {
        switch (color) {
            case RED:
                gc.setFill(Color.RED);
                break;
            case ORANGE:
                gc.setFill(Color.ORANGE);
                break;
            case YELLOW:
                gc.setFill(Color.YELLOW);
                break;
            case GREEN:
                gc.setFill(Color.GREEN);
                break;
            case LIGHT_BLUE:
                gc.setFill(Color.LIGHTBLUE);
                break;
            case BLUE:
                gc.setFill(Color.BLUE);
                break;
            case VIOLET:
                gc.setFill(Color.VIOLET);
                break;
            default:
                gc.setFill(BACKGROUND_COLOR);
                break;
        }

        gc.fillRect(c * CELL, r * CELL, CELL, CELL);
    }

    // Метод убирает определённой клетки на определённых координатах
    @Override
    protected void setEmptyCell(int c, int r) {
        double x = c * CELL, y = r * CELL;
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(x, y, CELL, CELL);
        gc.setLineWidth(1);
        gc.strokeRect(x + 0.5 , y + 0.5, CELL, CELL);
    }

    public void defeatAlert() {
        Alert gameOverAlert = new Alert(Alert.AlertType.INFORMATION);
        gameOverAlert.setTitle("GAME OVER");
        gameOverAlert.setHeaderText("You are defeat!");
        gameOverAlert.setContentText("Score: ");

        ButtonType restartButton = new ButtonType("Restart");
        ButtonType exitButton = new ButtonType("Exit");
        gameOverAlert.getButtonTypes().setAll(restartButton, exitButton);

        Optional<ButtonType> result = gameOverAlert.showAndWait();
        if (result.isPresent() && result.get() == restartButton) {
            if (onRestart != null) onRestart.run();
        }
        else {
            Platform.exit();
        }
    }
}