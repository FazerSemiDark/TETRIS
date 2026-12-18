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

import java.util.Optional;

public class RenderGrid extends RenderGridAbstr {
    private final Canvas canvas;
    private final GraphicsContext gc;

    private final int ROWS;
    private  int COLS;
    private final int CELL;

    private final Color BACKGROUND_COLOR = new Color(0, 0, 0, 1);
    private final Color GRID_COLOR = new Color(0.5, 0.5, 0.5, 1);

    private Runnable onRestart;

    private int menuPage = 0;
    private int menuCursorIdx = 0;

    private boolean mpOn = false;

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

    public void resizeWindow() {
        canvas.setWidth((COLS+1)*CELL*2 + 210);
    }

    public Canvas getCanvas() {
        return canvas;
    }

    @Override
    public void setMultiplayer(boolean mp) {
        mpOn = mp;
    }

    // Отрисовка игрового меню
    protected void renderMenu() {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        // Буква T
        gc.setFill(Color.RED);
        gc.fillRect(45, 50, 25, 105);
        gc.fillRect(18, 50, 80, 25);
        // Буква E
        gc.setFill(Color.ORANGE);
        gc.fillRect(125, 50, 25, 80);
        gc.fillRect(125, 50, 50, 25);
        gc.fillRect(125, 90, 50, 25);
        gc.fillRect(125, 130, 50, 25);
        // Буква T
        gc.setFill(Color.YELLOW);
        gc.fillRect(234, 50, 25, 105);
        gc.fillRect(206, 50, 80, 25);
        // Буква R
        gc.setFill(Color.GREEN);
        gc.fillRect(315, 50, 25, 105);
        gc.fillRect(315, 50, 50, 25);
        gc.fillRect(364, 50, 25, 55);
        gc.fillRect(315, 80, 50, 25);
        // Буква I
        gc.setFill(Color.BLUE);
        gc.fillRect(406, 50, 25, 105);
        // Буква S
        gc.setFill(Color.PURPLE);
        gc.fillRect(468,50,50,25);
        gc.save();
        gc.translate(468, 50);
        gc.rotate(55);
        gc.fillRect(0, 0, 100, 25);
        gc.restore();
        gc.fillRect(453,130,70,25);
        // Кнопка АРКАДА
        gc.setFill(Color.CRIMSON);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC,100));
        gc.fillText("АРКАДА",50,300,500);
        // Кнопка СОРЕВНОВАТЕЛЬНЫЙ
        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC,100));
        gc.fillText("СОРЕВНОВАТЕЛЬНЫЙ",10,450,500);
        // Кнопка ВЫЙТИ
        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC,100));
        gc.fillText("ВЫЙТИ",60,600,500);
    }

    protected void changeTheCursor(){
        switch(menuPage){
            case 0:
                changeTheCursorOnMenu();
                break;
            case 1:
                changeTheCursorOnSeedsSelect();
                break;

        }
    }

    protected void changeThePage(){
        menuPage++;
        menuCursorIdx=0;
    }

    protected int getThePageIdx() {
        return menuPage;
    }

    private void changeTheCursorOnMenu() {
        switch(menuCursorIdx) {
            case 0:
                gc.setFill(BACKGROUND_COLOR);
                gc.fillRect(0, 210, 510, 150);

                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, 100));
                gc.fillText("АРКАДА", 50, 300, 500);

                gc.setFill(BACKGROUND_COLOR);
                gc.fillRect(0, 310, 510, 150);

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC,100));
                gc.fillText("СОРЕВНОВАТЕЛЬНЫЙ",10,450,500);
                break;
            case 1:
                gc.setFill(BACKGROUND_COLOR);
                gc.fillRect(0, 310, 510, 150);

                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC,100));
                gc.fillText("СОРЕВНОВАТЕЛЬНЫЙ",10,450,500);

                gc.setFill(BACKGROUND_COLOR);
                gc.fillRect(0, 510, 510, 150);

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC,100));
                gc.fillText("ВЫЙТИ",60,600,500);
                break;
            case 2:
                gc.setFill(BACKGROUND_COLOR);
                gc.fillRect(0, 510, 510, 150);

                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC,100));
                gc.fillText("ВЫЙТИ",60,600,500);

                gc.setFill(BACKGROUND_COLOR);
                gc.fillRect(0, 210, 510, 150);

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, 100));
                gc.fillText("АРКАДА", 50, 300, 500);
                break;

        }
        if(menuCursorIdx == 2) menuCursorIdx=-1;
        menuCursorIdx++;
    }
    private void changeTheCursorOnSeedsSelect(){
        switch(menuCursorIdx){
            case 0:
                gc.setFill(BACKGROUND_COLOR);
                gc.fillRect(0, 100, 510, 150);

                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, 80));
                gc.fillText("НАЧАТЬ", 90, 200, 500);

                gc.setFill(BACKGROUND_COLOR);
                gc.fillRect(0, 300, 510, 150);

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC,100));
                gc.fillText("ВЫЙТИ",60,400,500);

                menuCursorIdx++;
                break;
            case 1:
                menuCursorIdx=0;
                gc.setFill(BACKGROUND_COLOR);
                gc.fillRect(0, 100, 510, 150);

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, 80));
                gc.fillText("НАЧАТЬ", 90, 200, 500);

                gc.setFill(BACKGROUND_COLOR);
                gc.fillRect(0, 300, 510, 150);

                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC,100));
                gc.fillText("ВЫЙТИ",60,400,500);
                break;
        }
    }

    protected int getMenuCursor() {
        return menuCursorIdx;
    }
    protected void renderSeedsChange() {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.setFill(Color.CRIMSON);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, 80));
        gc.fillText("НАЧАТЬ", 90, 200, 500);

        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC,100));
        gc.fillText("ВЫЙТИ",60,400,500);
    }

    protected void renderSeedMenu() {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }
    // Заливка фона
    @Override
    protected void render() {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
//        if(mpOn) {
//            gc.restore();
//            gc.save();
//            gc.translate((COLS+2) * CELL, 0);
//            drawGrid(true); // рисуем сетку
//        }
        drawGrid(false); // рисуем сетку
        renderScores();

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
//        System.out.println(gc.getFont());
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_LIGHT, FontPosture.ITALIC,32));
        gc.fillText("СЧЁТ: ",COLS * CELL+52,100,100);
        gc.fillText(strScores,(COLS * CELL+90)-13*strScores.length()/2,150,500);
    }
    @Override
    protected void renderCombs(boolean hasCombs,int comb){
        if (hasCombs) {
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
    private void drawGrid(boolean isShifted) {
        gc.setStroke(GRID_COLOR);
        gc.setLineWidth(1);
        int shift = 0;
        if (isShifted) {
            shift = (COLS+2)*CELL;
        }
        for (int x = 0; x < COLS; x++) {
            for (int y = 0; y < ROWS; y++) {
                gc.strokeRect(x * CELL + 0.5 - shift, y * CELL + 0.5, CELL, CELL);
            }
        }
    }

    @Override
    protected void renderRivalGrid(CellState[][] rivalGrid) {
        if (rivalGrid == null) return;

        int shift = (COLS + 2) * CELL;

        // 1. Сначала очищаем область соперника
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(shift, 0, COLS * CELL, ROWS * CELL);

        // 2. Рисуем сетку (линии)
        gc.setStroke(GRID_COLOR);
        gc.setLineWidth(1);
        for (int x = 0; x < COLS; x++) {
            for (int y = 0; y < ROWS; y++) {
                gc.strokeRect(x * CELL + 0.5 + shift, y * CELL + 0.5, CELL, CELL);
            }
        }

        // 3. Закрашиваем клетки
        for (int x = 0; x < COLS; x++) {
            for (int y = 0; y < ROWS; y++) {
                setFillCellShifted(x, y, rivalGrid[x][y], shift);
            }
        }
    }

    private void setFillCellShifted(int c, int r, CellState color, int shift) {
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
        gc.fillRect(c * CELL + 1.5 + shift, r * CELL + 1.5, CELL - 2, CELL - 2);
    }

    // Метод для закраски определённой клетки на определённых координатах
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

        gc.fillRect(c * CELL + 1.5, r * CELL + 1.5, CELL - 2, CELL - 2);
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