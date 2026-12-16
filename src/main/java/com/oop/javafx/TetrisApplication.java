package com.oop.javafx;

import com.oop.tetris.Game;
import javafx.animation.KeyFrame;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.Timeline;

public class TetrisApplication extends Application {
    private static final Duration INITIAL_SPEED = Duration.millis(1000);

    private Duration moveSpeed = INITIAL_SPEED;
    private Timeline figureGravitationCycle;
    private int currentGameLevel;
    Game gameObj;
    RenderGrid renderGridObj;

    boolean MenuControl = true;
    @Override
    public void start(Stage stage) {
        System.out.println("Тут задаётся начальная скорость");
        renderGridObj = new RenderGrid(); // создаём реализацию RenderGrid
        //renderGridObj.setOnRestart(this::startNewGame);



//        startNewGame();

        StackPane root = new StackPane(renderGridObj.getCanvas());// тут оно как-то его создаёт, я хз
        stage.setScene(new Scene(root));
        stage.show(); // вызов окна


        renderGridObj.renderMenu();

        //startNewGame();
        //gameObj.renderField(); // отрисовка поля
        //setupGravity();

        // Взаимодействие с клавиатурой
        stage.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                System.out.println(event.getCode());
                long time = System.nanoTime();

                if (event.getCode() == KeyCode.R) {// поворачивает фигуру на R
                    gameObj.figureRotation();

                }
                if (event.getCode() == KeyCode.LEFT) {
                    if(!MenuControl) gameObj.figureLefter();// двигает фигуру влево на клавишу LEFT
                }
                if (event.getCode() == KeyCode.RIGHT) { // двигает фигуру вправо на клавишу RIGHT
                    if(!MenuControl) gameObj.figureRighter();
                }
                if (event.getCode() == KeyCode.SPACE) { // хард дроп
                    if(!MenuControl) gameObj.hardDrop();
                }
                if (event.getCode() == KeyCode.DOWN) {// снижает фигуру на DOWN
                    if(MenuControl){
                        renderGridObj.changeTheCursor();
                    }
                    else {
                        gameObj.figureDowner();
                    }
                }
            }
        });
        stage.addEventFilter(KeyEvent.KEY_RELEASED, new EventHandler<KeyEvent>() {
                    @Override
                    public void handle(KeyEvent event) {
                        if (event.getCode() == KeyCode.SPACE && MenuControl) {

                            MenuControl = false;
                            int cursorIdx = renderGridObj.GetMenuCursor();
                            switch(cursorIdx){
                                case 0://первая позиция курсора
                                    switch (renderGridObj.getThePageIdx()) {
                                        case 0://если на первом окне
                                            startNewGame();
                                            break;
                                        case 1:
                                            renderGridObj.ResizeWindow();
                                            stage.setWidth(renderGridObj.getCanvas().getWidth());
                                            startSeedsGame();
                                            break;
                                    }
                                    //setupGravity();
                                    break;
                                case 1://вторая позиция курсора
                                    renderGridObj.changeThePage();
                                    MenuControl = true;
                                    switch (renderGridObj.getThePageIdx()) {
                                        case 1:
                                            renderGridObj.RenderSeedsChange();
                                            break;

                                    }
//                                    startSeedsGame();
//                                    gameObj.renderField();
                                    //setupGravity();
                                    break;
                            }
                        }
                    }

        });
    }

    // Новая игра
    private void startNewGame() {
        // Сброс уровня и скорости к начальным
        renderGridObj.setOnRestart(this::startNewGame);

        currentGameLevel = 1;
        moveSpeed = INITIAL_SPEED;

        gameObj = new Game(20, 10, renderGridObj,false);
        gameObj.renderField(); // перерисовать пустое поле
        setupGravity();
    }
    private void startSeedsGame() {
        renderGridObj.setOnRestart(this::startSeedsGame);

        currentGameLevel = 1;
        moveSpeed = INITIAL_SPEED;

        MenuControl = false;
        gameObj = new Game(20, 10, renderGridObj,true);
        gameObj.renderField();
        setupGravity();
    }

    // Цикл имитирующий гравитацию (снижение фигур)
    private void setupGravity() {
        if (figureGravitationCycle != null) {
            figureGravitationCycle.stop();
        }

        figureGravitationCycle = new Timeline(new KeyFrame(moveSpeed, e -> {
            gameObj.figureDowner();
            if (gameObj.getLevel() != currentGameLevel) {
                currentGameLevel = gameObj.getLevel();
                changeMoveSpeed(currentGameLevel);
            }
            if (gameObj.isGameOver()) { // если игрок проиграл - останавливаем цикл, вызываем окно поражения
                figureGravitationCycle.stop();
                Platform.runLater(() -> renderGridObj.defeatAlert());
            }
        }));
        figureGravitationCycle.setCycleCount(Timeline.INDEFINITE);
        figureGravitationCycle.play();
    }

    public void changeMoveSpeed(int level) {
        moveSpeed = Duration.millis(Math.round((Math.pow((0.8 - (level - 1) * 0.007), (level - 1))) * 1000));
        System.out.println("Current game speed: " + moveSpeed);
        setupGravity();
    }

}
