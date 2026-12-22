package com.oop.javafx;

import com.oop.tetris.Game;
import com.oop.tetris.IRenderGridGame;
import javafx.animation.KeyFrame;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.Timeline;

public class TetrisApplication extends Application {
    private static final Duration INITIAL_SPEED = Duration.millis(1000);

    private Duration moveSpeed = INITIAL_SPEED;
    private Timeline figureGravitationCycle;
    private int currentGameLevel;
    Game gameObj;
    IRenderGridOutJavafx renderGridObj;

    boolean MenuControl = true;
    boolean IsPause = false;
    boolean mpOn = false;

    @Override
    public void start(Stage stage) {
        renderGridObj = new RenderGrid(); // создаём реализацию RenderGrid

        stage.setScene(new Scene(renderGridObj.getRoot()));
        stage.show(); // вызов окна

        renderGridObj.renderMenu();

        // Взаимодействие с клавиатурой
        stage.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
//                System.out.println(event.getCode());
                long time = System.nanoTime();
                if(!(MenuControl || IsPause)) {
                    if (event.getCode() == KeyCode.R) { // поворачивает фигуру на R
                        gameObj.figureRotation();
                    }
                    if (event.getCode() == KeyCode.LEFT) {
                         gameObj.figureLefter(); // двигает фигуру влево на клавишу LEFT
                    }
                    if (event.getCode() == KeyCode.RIGHT) { // двигает фигуру вправо на клавишу RIGHT
                        gameObj.figureRighter();
                    }
                    if (event.getCode() == KeyCode.SPACE) { // хард дроп
                        gameObj.hardDrop();
                    }
                }
                if (event.getCode() == KeyCode.DOWN) { // снижает фигуру на DOWN
                    if (MenuControl) {
                        renderGridObj.changeTheCursor();
                    } else if(!IsPause) {
                        gameObj.figureDowner();
                    }
                }
                if (event.getCode() == KeyCode.ENTER) {
                    if(gameObj.isGameOver()){
                        gameObj.restart();
                    }
                    else if(IsPause){
                        IsPause=false;
                        gameObj.renderPause(IsPause);
                        figureGravitationCycle.play();
                    }
                }
                if(event.getCode() == KeyCode.ESCAPE) {
                    if(!mpOn) {
                        if (IsPause) {
                            IsPause = false;
                            gameObj.renderPause(IsPause);
                            MenuControl = true;
                            renderGridObj.renderMenu();
                        } else if (gameObj.isGameOver()) {
                            MenuControl = true;
                            renderGridObj.renderMenu();
                        } else {
                            IsPause = true;
                            gameObj.renderPause(IsPause);
                            figureGravitationCycle.stop();
                        }
                    }
                }
            }
        });

        stage.addEventFilter(KeyEvent.KEY_RELEASED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                if (event.getCode() == KeyCode.SPACE && MenuControl) {
                    int cursorIdx = renderGridObj.getMenuCursor();
                    int pageIdx = renderGridObj.getThePageIdx();
                    switch (pageIdx) {
                        case 0://первое окно
                            switch (cursorIdx) {
                                case 0://первая позиция курсора
                                    MenuControl = false;
                                    startNewGame();
                                    break;
                                case 1:
                                    renderGridObj.renderMpMenu();
                                    break;
                                case 2:
                                     renderGridObj.renderControlPage();
                                     break;
                                case 3:
                                    Platform.exit();
                                    break;
                            }
                            break;
                        case 1:
                            switch (cursorIdx) {
                                case 0: // первая позиция курсора
                                    renderGridObj.renderMpConnection();
                                    break;
                                case 1:
                                    renderGridObj.renderMakeMp();
                                    break;
                                case 2:
                                    renderGridObj.DownThePage();
                                    renderGridObj.renderMenu();
                                    break;
                            }
                            break;
                        case 2:
                            if (cursorIdx == 2) {
                                System.out.println("Выбран клиент");
                                startMpGame(false);
                                //gameObj.Connection();
                            }
                            else if(cursorIdx == 3){
                                renderGridObj.DeletePORTtField();
                                renderGridObj.DeleteIPtField();
                                renderGridObj.DownThePage(0);
                                renderGridObj.renderMpMenu();
                            }
                            break;
                        case 3:
                            if (cursorIdx == 1) {
                                System.out.println("Выбран хост");
                                startMpGame(true);
                                //gameObj.MakeServer();
                            }
                            else if(cursorIdx == 2){
                                renderGridObj.DeletePORTtField();
                                renderGridObj.DownThePage(0);
                                renderGridObj.renderMpMenu();
                            }
                            break;
                        case 4:
                            renderGridObj.DownThePage(0);
                            renderGridObj.renderMenu();
                            break;


                    }

                }
            }

            // Новая игра
            private void startNewGame() {
                // Сброс уровня и скорости к начальным
                mpOn = false;
                renderGridObj.setOnRestart(this::startNewGame);

                currentGameLevel = 1;
                moveSpeed = INITIAL_SPEED;
                gameObj = new Game(20, 10, (IRenderGridGame) renderGridObj);
                gameObj.renderField(); // перерисовать пустое поле
                setupGravity();
            }

            private void startMpGame(boolean isHost) {
                mpOn = true;
                if (isHost) {
                    startHostMpGame();
                } else {
                    startClientMpGame();
                }
            }

            private void startHostMpGame() {
                renderGridObj.showWaitingConnecting(renderGridObj.getPORT());
                renderGridObj.DeletePORTtField();

                gameObj = new Game(20, 10, (IRenderGridGame) renderGridObj, true);

                gameObj.setOnMultiplayerReady(() -> Platform.runLater(() -> {
                    resizeWindow();
                    renderGridObj.setOnRestart(this::startHostMpGame);
                    currentGameLevel = 1;
                    moveSpeed = INITIAL_SPEED;
                    MenuControl = false;
                    gameObj.renderField();
                    renderGridObj.drawRivalGrid();
                    renderGridObj.drawRivalAbsentBanner();
                    setupGravity();
                }));

                if (!gameObj.startMultiplayer()) {
                    renderGridObj.showConnectionError("0.0.0.0", 0, "Неверный порт");
                }
                else {
                    gameObj = new Game(20, 10,(IRenderGridGame) renderGridObj);
                }
            }

            private void startClientMpGame() {
                String ip = renderGridObj.getIP();
                int port = renderGridObj.getPORT();

                // Показываем статус прямо на экране ввода
                renderGridObj.showConnecting(ip, port);

                // Game создаём, но поля НЕ рисуем и MenuControl НЕ трогаем
                gameObj = new Game(20, 10, (IRenderGridGame) renderGridObj, false);

                gameObj.setOnMultiplayerReady(() -> Platform.runLater(() -> {
                    // Успех: вот теперь убираем поля ввода и начинаем игру
                    resizeWindow();
                    renderGridObj.resetConnectionState();
                    renderGridObj.DeleteIPtField();
                    renderGridObj.DeletePORTtField();
                    renderGridObj.setOnRestart(this::startClientMpGame);
                    currentGameLevel = 1;
                    moveSpeed = INITIAL_SPEED;
                    MenuControl = false;
                    gameObj.renderField();
                    renderGridObj.drawRivalGrid();
                    setupGravity();
                }));

                gameObj.setOnMultiplayerError(() -> Platform.runLater(() -> {
                    // Ошибка: поля остаются, статус меняется на ошибку
                    renderGridObj.showConnectionError(ip, port, "Не удалось подключиться");
                }));

                if (!gameObj.startMultiplayer()) {
                    renderGridObj.showConnectionError(ip, port, "Неверный IP или порт");
                }
            }


            private void resizeWindow() {
                double oldX = stage.getX();
                double newWidth = stage.getWidth() + 300;
                stage.setWidth(newWidth);
                stage.setX(oldX); // фиксируем левый край
                renderGridObj.resizeCanvas();
            }

            // Цикл имитирующий гравитацию (снижение фигур)
            private void setupGravity() {
                if (figureGravitationCycle != null) {
                    figureGravitationCycle.stop();
                }

                figureGravitationCycle = new Timeline(new KeyFrame(moveSpeed, e -> {
                    gameObj.figureDowner();
                    if (gameObj.getLevel() != currentGameLevel) { // если уровень игры изменился,
                        currentGameLevel = gameObj.getLevel(); // тогда меняем значение currentGameLevel и меняем скорость
                        changeMoveSpeed(currentGameLevel); // меняем скорость
                    }
                    if (gameObj.isGameOver()) { // если игрок проиграл - останавливаем цикл, вызываем окно поражения
                        figureGravitationCycle.stop(); // фигуры больше не будут падать
                        Platform.runLater(() -> gameObj.gameOver()); // вызов игра поражения
                    }
                }));
                figureGravitationCycle.setCycleCount(Timeline.INDEFINITE);
                figureGravitationCycle.play();
            }

            // Меняет скорость игры в зависимости от уровня
            public void changeMoveSpeed(int level) {
                moveSpeed = Duration.millis(Math.round((Math.pow((0.8 - (level - 1) * 0.007), (level - 1))) * 1000));
                System.out.println("Current game speed: " + moveSpeed);
                setupGravity();
            }

        });
    }
}
