package com.oop.javafx;

import com.oop.tetris.Game;
import com.oop.tetris.RenderGridInterfaceGame;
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
    RenderGridInterfaceOutJavafx renderGridObj;

    boolean MenuControl = true;
    boolean IsPause = false;

    @Override
    public void start(Stage stage) {
        renderGridObj = new RenderGrid(); // создаём реализацию RenderGrid

        stage.setScene(new Scene(renderGridObj.getRoot()));
        stage.show(); // вызов окна

        renderGridObj.RenderMenu();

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
                    if(IsPause){
                        IsPause=false;
                        gameObj.renderPause(IsPause);
                        figureGravitationCycle.play();
                    }
                }
                if(event.getCode() == KeyCode.ESCAPE) {
                    if(IsPause){
                        IsPause=false;
                        gameObj.renderPause(IsPause);
                        MenuControl=true;
                        renderGridObj.RenderMenu();
                    }
                    else{
                        IsPause = true;
                        gameObj.renderPause(IsPause);
                        figureGravitationCycle.stop();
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
                                    renderGridObj.RenderMpMenu();
                                    break;
                                case 2:
                                     renderGridObj.RenderControlPage();
                                     break;
                                case 3:
                                    Platform.exit();
                                    break;
                            }
                            break;
                        case 1:
                            switch (cursorIdx) {
                                case 0: // первая позиция курсора
                                    renderGridObj.RenderMpConnection();
                                    break;
                                case 1:
                                    renderGridObj.RenderMakeMp();
                                    break;
                                case 2:
                                    renderGridObj.DownThePage();
                                    renderGridObj.RenderMenu();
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
                                renderGridObj.RenderMpMenu();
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
                                renderGridObj.RenderMpMenu();
                            }
                            break;
                        case 4:
                            renderGridObj.DownThePage(0);
                            renderGridObj.RenderMenu();
                            break;


                    }

                }
            }

            // Новая игра
            private void startNewGame() {
                // Сброс уровня и скорости к начальным
                renderGridObj.setOnRestart(this::startNewGame);

                currentGameLevel = 1;
                moveSpeed = INITIAL_SPEED;
                gameObj = new Game(20, 10, (RenderGridInterfaceGame) renderGridObj);
                gameObj.renderField(); // перерисовать пустое поле
                setupGravity();
            }

            private void startMpGame(boolean isHost) {
                if (isHost) {
                    startHostMpGame();
                } else {
                    startClientMpGame();
                }
            }

            private void startHostMpGame() {
                resizeWindow();
                renderGridObj.setOnRestart(this::startHostMpGame);
                currentGameLevel = 1;
                moveSpeed = INITIAL_SPEED;

                gameObj = new Game(20, 10,(RenderGridInterfaceGame) renderGridObj, true);
                if (!gameObj.isGameOver()) {
                    MenuControl = false;
                    renderGridObj.DeletePORTtField();// убираем поле для ввода порта
                    gameObj.renderField();  // заполняем окно чёрным фоном и рисуем поле игрока
                    renderGridObj.drawRivalGrid(); // рисуем сетку соперника;
                    renderGridObj.drawRivalAbsentBanner();
                    gameObj.setOnMultiplayerReady(() -> Platform.runLater(() -> {
                        renderGridObj.drawRivalGrid(); // при подключении поле перерисовывается и плашка об отсутствии оппонента пропадает
                        setupGravity(); // фигуры начинают падать
                    }));
                }
            }

            private void startClientMpGame() {
                resizeWindow();
                renderGridObj.setOnRestart(this::startClientMpGame);
                currentGameLevel = 1;
                moveSpeed = INITIAL_SPEED;

                gameObj = new Game(20, 10,(RenderGridInterfaceGame) renderGridObj, false);
                if (!gameObj.isGameOver()) {
                    MenuControl = false;
                    renderGridObj.DeletePORTtField(); // убираем поле для ввода порта
                    renderGridObj.DeleteIPtField(); // убираем поле для ввода айпи
                    gameObj.renderField();  // заполняем окно чёрным фоном и рисуем поле игрока
                    renderGridObj.drawRivalGrid(); // рисуем сетку соперника;
                    gameObj.setOnMultiplayerReady(() -> Platform.runLater(this::setupGravity)); // фигуры начинают падать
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
                        Platform.runLater(() -> renderGridObj.defeatAlert()); // вызов игра поражения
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
