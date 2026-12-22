package com.oop.javafx;

import com.oop.tetris.CellState;
import com.oop.tetris.IRenderGridGame;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

public class RenderGrid implements IRenderGridOutJavafx, IRenderGridGame {
    private static final double STATUS_PANEL_Y = 475;
    private static final double STATUS_PANEL_HEIGHT = 65;
    private static final double STATUS_PANEL_WIDTH = 510;
    private static final double RIGHT_PANEL_OFFSET = 52;
    private static final double RIGHT_PANEL_WIDTH = 120;
    private static final double RIGHT_PANEL_TOP_Y = 100;
    private static final double RIGHT_PANEL_SECOND_Y = 200;
    private static final double BASE_CANVAS_WIDTH = 210; // дополнительная ширина к полю

    private final Canvas canvas;
    private final GraphicsContext gc;
    private final StackPane root;

    private TextField IP;
    private TextField PORT;
    private int shift;

    private final int ROWS;
    private int COLS;
    private final int CELL;

    private final Color BACKGROUND_COLOR = new Color(0, 0, 0, 1);
    private final Color GRID_COLOR = new Color(0.5, 0.5, 0.5, 1);

    private Runnable onRestart;

    private int menuPage = 0;
    private int menuCursorIdx = 0;

    private boolean connecting = false;
    private boolean connectionFailed = false;

    //TitleParam[0] - размер шрифта, [1] - x координата,[2] - y координата, [3] - макс ширина
    //Меню
    private double ArcadaTitleParam[] = new double[] {60, 15, 300, 500};
    private double MpTitleParam[] = new double[] {60, 10, 350, 500};
    private double ControlTitleParam[] = new double[] {60, 15, 400, 500};
    private double ExitTitleParam[] = new double[] {60, 15, 600, 500};

    //Соревновательный режим
    private double ConnectTitleParam[] = new double[] {100, 50, 200, 400};
    private double CreateServTitleParam[] = new double[] {100, 50, 400, 400};

    //Подключиться
    private double IpConnTitleParam[] = new double[] {100, 10, 90, 500};
    private double PortConnTitleParam[] = new double[] {100, 10, 270, 500};
    private double ConnTitleParam[] = new double[] {100, 10, 450, 500};

    private double IndentIpInputField[] = new double[] {120, 0, 0, 0}; // отступы для полей ввода
    private double IndentPortInputFieldCon[] = new double[] {290, 0, 0, 0}; // отступы для полей ввода

    //Создать Сервер
    private double PortCrTitleParam[] = new double[] {100, 10, 150, 500};
    private double CrTitleParam[] = new double[] {80, 10, 400, 500};

    private double IndentPortInputFieldCr[] = new double[] {210, 0, 0, 0}; // отступы для полей ввода

    public void setOnRestart(Runnable onRestart) {
        this.onRestart = onRestart;
    }

    public void restart() {
        onRestart.run();
    }

    public RenderGrid() {
        this(20, 10, 30);
    }

    // Конструктор принимает количество строк, столбцов и размер клетки + создаёт canvas нужного размера
    public RenderGrid(int rows, int cols, int cell) {
        this.ROWS = rows;
        this.COLS = cols;
        this.CELL = cell;
        this.shift = (COLS + 7) * CELL;
        this.canvas = new Canvas(COLS * CELL + BASE_CANVAS_WIDTH, ROWS * CELL);
        this.gc = canvas.getGraphicsContext2D();
        this.root = new StackPane(canvas);
        this.IP = createInputField();
        this.PORT = createInputField();
        PORT.setDisable(true);
    }

    // Создаёт текстовое поле с единым стилем для ввода IP/порта
    private TextField createInputField() {
        TextField field = new TextField();
        field.setPrefWidth(400);
        field.setMaxWidth(500);
        field.setMinWidth(200);
        field.setPrefHeight(20);
        field.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, 30));
        field.setStyle("-fx-prompt-text-fill: red; -fx-alignment: center; -fx-background-color: black; -fx-border-color: yellow; -fx-text-fill: orange;");
        return field;
    }

    public void resizeCanvas() {
        canvas.setWidth(COLS * CELL + BASE_CANVAS_WIDTH + 300);
    }

    public void resetCanvasSize() {
        canvas.setWidth(COLS * CELL + BASE_CANVAS_WIDTH);
    }

    public StackPane getRoot() { return root; }

    public String getIP() {
        String ip = IP.getText();
        return ip;
    }

    public int getPORT() {
        String text = PORT.getText();
        try {
            int port = Integer.parseInt(text.trim());
            return port;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public void wrongIP() {
        IP.clear();
        IP.setPromptText("Неверный IP адрес");
    }

    public void wrongPORT() {
        PORT.clear();
        PORT.setPromptText("Неверный ПОРТ");
    }

    // Отрисовка игрового меню
    @Override
    public void renderMenu() {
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
        gc.fillRect(468, 50, 50, 25);
        gc.save();
        gc.translate(468, 50);
        gc.rotate(55);
        gc.fillRect(0, 0, 100, 25);
        gc.restore();
        gc.fillRect(453, 130, 70, 25);
        // Кнопка АРКАДА
        gc.setFill(Color.CRIMSON);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ArcadaTitleParam[0]));
        gc.fillText("АРКАДА", ArcadaTitleParam[1], ArcadaTitleParam[2], ArcadaTitleParam[3]);
        // Кнопка СОРЕВНОВАТЕЛЬНЫЙ
        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, MpTitleParam[0]));
        gc.fillText("СОРЕВНОВАТЕЛЬНЫЙ", MpTitleParam[1], MpTitleParam[2], MpTitleParam[3]);
        // Кнопка ВЫЙТИ
        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ExitTitleParam[0]));
        gc.fillText("ВЫЙТИ", ExitTitleParam[1], ExitTitleParam[2], ExitTitleParam[3]);
        //Кнопка Управление
        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ControlTitleParam[0]));
        gc.fillText("УПРАВЛЕНИЕ", ControlTitleParam[1], ControlTitleParam[2], ControlTitleParam[3]);
    }

    private void changeTheCursorOnMenu() {
        switch (menuCursorIdx) {
            case 0:
                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ArcadaTitleParam[0]));
                gc.fillText("АРКАДА", ArcadaTitleParam[1], ArcadaTitleParam[2], ArcadaTitleParam[3]);

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, MpTitleParam[0]));
                gc.fillText("СОРЕВНОВАТЕЛЬНЫЙ", MpTitleParam[1], MpTitleParam[2], MpTitleParam[3]);
                break;
            case 1:

                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, MpTitleParam[0]));
                gc.fillText("СОРЕВНОВАТЕЛЬНЫЙ", MpTitleParam[1], MpTitleParam[2], MpTitleParam[3]);

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ControlTitleParam[0]));
                gc.fillText("УПРАВЛЕНИЕ", ControlTitleParam[1], ControlTitleParam[2], ControlTitleParam[3]);
                break;
            case 2:
                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ControlTitleParam[0]));
                gc.fillText("УПРАВЛЕНИЕ", ControlTitleParam[1], ControlTitleParam[2], ControlTitleParam[3]);

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ExitTitleParam[0]));
                gc.fillText("ВЫЙТИ", ExitTitleParam[1], ExitTitleParam[2], ExitTitleParam[3]);
                break;
            case 3:
                menuCursorIdx = -1;

                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ExitTitleParam[0]));
                gc.fillText("ВЫЙТИ", ExitTitleParam[1], ExitTitleParam[2], ExitTitleParam[3]);

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ArcadaTitleParam[0]));
                gc.fillText("АРКАДА", ArcadaTitleParam[1], ArcadaTitleParam[2], ArcadaTitleParam[3]);
                break;

        }
        menuCursorIdx++;
    }

    public void changeTheCursor() {
        switch (menuPage) {
            case 0:
                changeTheCursorOnMenu();
                break;
            case 1:
                changeTheCursorOnMpSelect();
                break;
            case 2:
                changeTheCursorOnMpConnection();
                break;
            case 3:
                changeTheCursorOnMakeMp();
                break;
            case 4:
                break;

        }
    }

    protected void UpThePage() {
        menuPage++;
        menuCursorIdx = 0;
    }

    protected void UpThePage(int page) {
        menuPage = page;
        menuCursorIdx = 0;
    }

    public void DownThePage() {
        menuPage--;
        menuCursorIdx = 0;
    }

    public void DownThePage(int page) {
        menuPage = page;
        menuCursorIdx = 0;
    }

    public int getThePageIdx() {
        return menuPage;
    }

    public int getMenuCursor() {
        return menuCursorIdx;
    }

    public void renderControlPage() {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, 50));
        gc.fillText("LEFT - ПЕРЕМЕЩЕНИЕ  ВПРАВО", 10, 100, 500);
        gc.fillText("RIGHT - ПЕРЕМЕЩЕНИЕ  ВЛЕВО", 10, 200, 500);
        gc.fillText("DOWN - УСКОРЕНИЕ ПАДЕНИЯ", 10, 300, 500);
        gc.fillText("R - вращение     SPACE - hard drop", 10, 400, 500);
        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ExitTitleParam[0]));
        gc.fillText("НАЗАД", ExitTitleParam[1], ExitTitleParam[2], ExitTitleParam[3]);

        UpThePage(4);
    }

    @Override
    public void renderMpMenu() {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.setFill(Color.CRIMSON);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ConnectTitleParam[0]));
        gc.fillText("ПОДКЛЮЧИТЬСЯ", ConnectTitleParam[1], ConnectTitleParam[2], ConnectTitleParam[3]);

        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, CreateServTitleParam[0]));
        gc.fillText("СОЗДАТЬ СЕРВЕР", CreateServTitleParam[1], CreateServTitleParam[2], CreateServTitleParam[3]);

        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ExitTitleParam[0]));
        gc.fillText("НАЗАД", ExitTitleParam[1], ExitTitleParam[2], ExitTitleParam[3]);

        UpThePage();
    }

    private void changeTheCursorOnMpSelect() {
        switch (menuCursorIdx) {
            case 0:

                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ConnectTitleParam[0]));
                gc.fillText("ПОДКЛЮЧИТЬСЯ", ConnectTitleParam[1], ConnectTitleParam[2], ConnectTitleParam[3]);

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, CreateServTitleParam[0]));
                gc.fillText("СОЗДАТЬ СЕРВЕР", CreateServTitleParam[1], CreateServTitleParam[2], CreateServTitleParam[3]);

                break;
            case 1:
                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ExitTitleParam[0]));
                gc.fillText("НАЗАД", ExitTitleParam[1], ExitTitleParam[2], ExitTitleParam[3]);

                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, CreateServTitleParam[0]));
                gc.fillText("СОЗДАТЬ СЕРВЕР", CreateServTitleParam[1], CreateServTitleParam[2], CreateServTitleParam[3]);
                break;
            case 2:
                menuCursorIdx = -1;

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ConnectTitleParam[0]));
                gc.fillText("ПОДКЛЮЧИТЬСЯ", ConnectTitleParam[1], ConnectTitleParam[2], ConnectTitleParam[3]);

                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ExitTitleParam[0]));
                gc.fillText("НАЗАД", ExitTitleParam[1], ExitTitleParam[2], ExitTitleParam[3]);
                break;

        }
        menuCursorIdx++;
    }

    @Override
    public void renderMpConnection() {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, IpConnTitleParam[0]));
        gc.fillText("НАПИШИТЕ IP", IpConnTitleParam[1], IpConnTitleParam[2], IpConnTitleParam[3]);

        IP.setPromptText("255.255.255.255");
        IP.requestFocus();
        root.setAlignment(IP, Pos.TOP_CENTER);
        root.setMargin(IP, new Insets(IndentIpInputField[0], IndentIpInputField[1], IndentIpInputField[2], IndentIpInputField[3]));
        root.getChildren().add(IP);

        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, PortConnTitleParam[0]));
        gc.fillText("НАПИШИТЕ PORT", PortConnTitleParam[1], PortConnTitleParam[2], PortConnTitleParam[3]);

        PORT.setPromptText("67");
        PORT.requestFocus();
        root.setAlignment(PORT, Pos.TOP_CENTER);
        root.setMargin(PORT, new Insets(IndentPortInputFieldCon[0], IndentPortInputFieldCon[1],
                IndentPortInputFieldCon[2], IndentPortInputFieldCon[3]));
        root.getChildren().add(PORT);

        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ConnTitleParam[0]));
        gc.fillText("ПОДКЛЮЧИТЬСЯ", ConnTitleParam[1], ConnTitleParam[2], ConnTitleParam[3]);

        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ExitTitleParam[0]));
        gc.fillText("НАЗАД", ExitTitleParam[1], ExitTitleParam[2], ExitTitleParam[3]);

        UpThePage();
    }

    private void changeTheCursorOnMpConnection() {
        switch (menuCursorIdx) {
            case 0:
                IP.setStyle("-fx-prompt-text-fill: yellow; -fx-alignment: center; -fx-background-color: black; -fx-border-color: yellow; -fx-text-fill: orange;");
                IP.setDisable(true);

                PORT.setStyle("-fx-prompt-text-fill: red; -fx-alignment: center; -fx-background-color: black; -fx-border-color: yellow; -fx-text-fill: orange;");
                PORT.setDisable(false);

                break;
            case 1:
                PORT.setStyle("-fx-prompt-text-fill: yellow; -fx-alignment: center; -fx-background-color: black; -fx-border-color: yellow; -fx-text-fill: orange;");
                PORT.setDisable(true);

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ConnTitleParam[0]));
                gc.fillText("ПОДКЛЮЧИТЬСЯ", ConnTitleParam[1], ConnTitleParam[2], ConnTitleParam[3]);
                break;

            case 2:
                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ConnTitleParam[0]));
                gc.fillText("ПОДКЛЮЧИТЬСЯ", ConnTitleParam[1], ConnTitleParam[2], ConnTitleParam[3]);

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ExitTitleParam[0]));
                gc.fillText("НАЗАД", ExitTitleParam[1], ExitTitleParam[2], ExitTitleParam[3]);
                break;
            case 3:
                menuCursorIdx = -1;
                IP.setStyle("-fx-prompt-text-fill: red; -fx-alignment: center; -fx-background-color: black; -fx-border-color: yellow; -fx-text-fill: orange;");
                IP.setDisable(false);

                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ExitTitleParam[0]));
                gc.fillText("НАЗАД", ExitTitleParam[1], ExitTitleParam[2], ExitTitleParam[3]);
                break;
        }
        menuCursorIdx++;
    }

    @Override
    public void renderMakeMp() {
        PORT.setPromptText("67");
        PORT.requestFocus();
        PORT.setDisable(false);
        root.setAlignment(PORT, Pos.TOP_CENTER);
        root.setMargin(PORT, new Insets(IndentPortInputFieldCr[0], IndentPortInputFieldCr[1],
                IndentPortInputFieldCr[2], IndentPortInputFieldCr[3]));
        root.getChildren().add(PORT);

        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, PortCrTitleParam[0]));
        gc.fillText("НАПИШИТЕ ПОРТ", PortCrTitleParam[1], PortCrTitleParam[2], PortCrTitleParam[3]);

        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, CrTitleParam[0]));
        gc.fillText("СОЗДАТЬ", CrTitleParam[1], CrTitleParam[2], CrTitleParam[3]);

        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ExitTitleParam[0]));
        gc.fillText("НАЗАД", ExitTitleParam[1], ExitTitleParam[2], ExitTitleParam[3]);

        UpThePage(3);
    }

    private void changeTheCursorOnMakeMp() {
        switch (menuCursorIdx) {
            case 0:
                PORT.setStyle("-fx-prompt-text-fill: yellow; -fx-alignment: center; -fx-background-color: black; -fx-border-color: yellow; -fx-text-fill: orange;");
                PORT.setDisable(true);

                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, CrTitleParam[0]));
                gc.fillText("СОЗДАТЬ", CrTitleParam[1], CrTitleParam[2], CrTitleParam[3]);

                break;
            case 1:
                gc.setFill(Color.CRIMSON);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ExitTitleParam[0]));
                gc.fillText("НАЗАД", ExitTitleParam[1], ExitTitleParam[2], ExitTitleParam[3]);

                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, CrTitleParam[0]));
                gc.fillText("СОЗДАТЬ", CrTitleParam[1], CrTitleParam[2], CrTitleParam[3]);
                break;
            case 2:
                menuCursorIdx = -1;
                PORT.setStyle("-fx-prompt-text-fill: red; -fx-alignment: center; -fx-background-color: black; -fx-border-color: yellow; -fx-text-fill: orange;");
                PORT.setDisable(false);

                gc.setFill(Color.BLANCHEDALMOND);
                gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, ExitTitleParam[0]));
                gc.fillText("НАЗАД", ExitTitleParam[1], ExitTitleParam[2], ExitTitleParam[3]);
                break;
        }
        menuCursorIdx++;
    }

    public void DeleteIPtField() {
        root.getChildren().remove(IP);
    }

    public void DeletePORTtField() {
        root.getChildren().remove(PORT);
    }

    // Заливка фона
    @Override
    public void render() {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        drawGrid(false); // рисуем сетку
        renderScores();
    }

    protected void renderScores() {
        renderScores(0); //1 000 000 000
    }

    public void renderScores(int scores) {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(COLS * CELL + RIGHT_PANEL_OFFSET, RIGHT_PANEL_TOP_Y, RIGHT_PANEL_WIDTH, 50);
        String strScores = Integer.toString(scores);
        gc.setFill(Color.ANTIQUEWHITE);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_LIGHT, FontPosture.ITALIC, 32));
        gc.fillText("СЧЁТ: ", COLS * CELL + RIGHT_PANEL_OFFSET, RIGHT_PANEL_TOP_Y, 100);
        gc.fillText(strScores, (COLS * CELL + 90) - 13 * strScores.length() / 2, 150, 500);
    }

    public void renderRivalScores(int scores) {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(COLS * CELL + RIGHT_PANEL_OFFSET, RIGHT_PANEL_SECOND_Y, RIGHT_PANEL_WIDTH, 50);
        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_LIGHT, FontPosture.ITALIC, 32));
        gc.fillText(Integer.toString(scores), COLS * CELL + RIGHT_PANEL_OFFSET, 250, 100);
    }

    public void renderPause(boolean isPause) {
        if (isPause) {
            gc.setFill(BACKGROUND_COLOR);
            gc.setFill(Color.ANTIQUEWHITE);
            gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, 32));
            gc.fillText("ПАУЗА: продолжить - ENTER", COLS * CELL + 10, 400, 200);
            gc.fillText("в меню - ESC", COLS * CELL + 10, 450, 200);
        } else {
            gc.setFill(BACKGROUND_COLOR);
            gc.fillRect(COLS * CELL + 10, 350, 200, 200);
        }
    }

    public void renderCombs(boolean hasCombs, int comb) {
        if (hasCombs) {
            gc.setFill(BACKGROUND_COLOR);
            gc.fillRect(COLS * CELL + RIGHT_PANEL_OFFSET, RIGHT_PANEL_SECOND_Y, RIGHT_PANEL_WIDTH, 50);
            String strComb = "КОМБО X" + Integer.toString(comb);
            gc.setFill(Color.BLANCHEDALMOND);
            //System.out.println(gc.getFont());
            gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_LIGHT, FontPosture.ITALIC, 32));
            gc.fillText(strComb, COLS * CELL + RIGHT_PANEL_OFFSET, 250, 100);
        } else {
            gc.setFill(BACKGROUND_COLOR);
            gc.fillRect(COLS * CELL + RIGHT_PANEL_OFFSET, RIGHT_PANEL_SECOND_Y, RIGHT_PANEL_WIDTH, 50);
        }
    }

    // Метод для рисования сетки между клетками
    private void drawGrid(boolean isShifted) {
        gc.setStroke(GRID_COLOR);
        gc.setLineWidth(1);
        int shift = 0;
        if (isShifted) {
            shift = (COLS + 2) * CELL;
        }
        for (int x = 0; x < COLS; x++) {
            for (int y = 0; y < ROWS; y++) {
                gc.strokeRect(x * CELL + 0.5 - shift, y * CELL + 0.5, CELL, CELL);
            }
        }
    }

    public void renderRivalGrid(CellState[][] rivalGrid) {
        if (rivalGrid == null) return;

        drawRivalGrid();

        // Закрашиваем клетки
        for (int x = 0; x < COLS; x++) {
            for (int y = 0; y < ROWS; y++) {
                setFillCellShifted(x, y, rivalGrid[x][y], shift);
            }
        }
    }

    public void drawRivalGrid() {
        // Сначала очищаем область соперника
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(shift, 0, COLS * CELL, ROWS * CELL);

        // Рисуем сетку
        gc.setStroke(GRID_COLOR);
        gc.setLineWidth(1);
        for (int x = 0; x < COLS; x++) {
            for (int y = 0; y < ROWS; y++) {
                gc.strokeRect(x * CELL + 0.5 + shift, y * CELL + 0.5, CELL, CELL);
            }
        }
    }

    public void drawRivalAbsentBanner() {
        double x = shift;
        double y = 0;
        double w = COLS * CELL;
        double h = ROWS * CELL;

        gc.setFill(new Color(0, 0, 0, 0.65));
        gc.fillRect(x, y, w, h);

        gc.setFill(Color.BLANCHEDALMOND);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, 26));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText("ИГРОК\nОТСУТСТВУЕТ", x + w / 2, y + h / 2, w - 20);
        gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT);
    }

    protected boolean isConnecting() {
        return connecting;
    }

    protected boolean isConnectionFailed() {
        return connectionFailed;
    }

    public void resetConnectionState() {
        connecting = false;
        connectionFailed = false;
    }

    public void showWaitingConnecting(int port) {
        drawStatusMessage(Color.YELLOW, "СЕРВЕР СОЗДАН НА ПОРТУ\n" + port);
    }

    public void showConnecting(String ip, int port) {
        connecting = true;
        connectionFailed = false;

        drawStatusMessage(Color.YELLOW, "ИДЁТ ПОДКЛЮЧЕНИЕ\n" + ip + ":" + port);
    }

    public void showConnectionError(String ip, int port, String reason) {
        connecting = false;
        connectionFailed = true;

        drawStatusMessage(Color.CRIMSON, "ОШИБКА ПОДКЛЮЧЕНИЯ\n" + reason);
    }

    private void drawStatusMessage(Color color, String text) {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, STATUS_PANEL_Y, STATUS_PANEL_WIDTH, STATUS_PANEL_HEIGHT);

        gc.setFill(color);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, 28));
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.fillText(text, 255, 500, 480);
        gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT);
    }

    // Преобразует CellState в цвет — устраняет дублирование switch в setFillCell и setFillCellShifted
    private Color toColor(CellState color) {
        switch (color) {
            case RED:
                return Color.RED;
            case ORANGE:
                return Color.ORANGE;
            case YELLOW:
                return Color.YELLOW;
            case GREEN:
                return Color.GREEN;
            case LIGHT_BLUE:
                return Color.LIGHTBLUE;
            case BLUE:
                return Color.BLUE;
            case VIOLET:
                return Color.VIOLET;
            default:
                return BACKGROUND_COLOR;
        }
    }

    private void setFillCellShifted(int c, int r, CellState color, int shift) {
        gc.setFill(toColor(color));
        gc.fillRect(c * CELL + 1.5 + shift, r * CELL + 1.5, CELL - 2, CELL - 2);
    }

    // Метод для закраски определённой клетки на определённых координатах
    @Override
    public void setFillCell(int c, int r, CellState color) {
        gc.setFill(toColor(color));
        gc.fillRect(c * CELL + 1.5, r * CELL + 1.5, CELL - 2, CELL - 2);
    }

    // Метод убирает определённой клетки на определённых координатах
    @Override
    public void setEmptyCell(int c, int r) {
        double x = c * CELL, y = r * CELL;
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(x, y, CELL, CELL);
        gc.setLineWidth(1);
        gc.strokeRect(x + 0.5, y + 0.5, CELL, CELL);
    }

    public void renderGameOver() {
        gc.setFill(Color.CRIMSON);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_LIGHT, FontPosture.ITALIC, 32));
        gc.fillText("ИГРА ОКОНЧЕНА", COLS * CELL + 10, 50, 200);
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(COLS * CELL + 10, 350, 200, 200);
        gc.setFill(Color.CRIMSON);
        gc.fillText("ENTER - ЗАНОВО", COLS * CELL + 10, 400, 200);
        gc.fillText("ESC - МЕНЮ", COLS * CELL + 10, 450, 200);
    }

    public void renderGameOverMp() {
        gc.setFill(Color.CRIMSON);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_LIGHT, FontPosture.ITALIC, 32));
        gc.fillText("ИГРА ОКОНЧЕНА", COLS * CELL + 10, 50, 200);

        gc.fillText("ОЖИДАНИЕ ДРУГОГО ИГРОКА", COLS * CELL + 10, 400, 200);
    }

    @Override
    public void renderGameOverMpFinal(int rivalScores) {
        // Стираем старый экран ожидания
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        drawGrid(false);

        gc.setFill(Color.CRIMSON);
        gc.setFont(Font.font("Book Antiqua", FontWeight.EXTRA_LIGHT, FontPosture.ITALIC, 32));
        gc.fillText("ИГРА ОКОНЧЕНА", COLS * CELL + 10, 50, 200);

        // Очки соперника
        gc.setFill(Color.BLANCHEDALMOND);
        gc.fillText("СОПЕРНИК: " + rivalScores, COLS * CELL + 10, 100, 200);

        gc.setFill(Color.CRIMSON);
        gc.fillText("ENTER - ЗАНОВО", COLS * CELL + 10, 400, 200);
        gc.fillText("ESC - МЕНЮ", COLS * CELL + 10, 450, 200);
    }
}