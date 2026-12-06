package com.oop.javafx;

import com.oop.tetris.Game;
import javafx.animation.KeyFrame;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.Timeline;

public class TetrisApplication extends Application {
    private static final Duration MOVE_SPEED = Duration.seconds(1);
    private Timeline figureGravitationCycle;
    Game gameObj;
    RenderGrid renderGridObj;

    @Override
    public void start(Stage stage) {
        renderGridObj = new RenderGrid(); // создаём реализацию RenderGrid
        gameObj = new Game(20,10, renderGridObj);
        StackPane root = new StackPane(renderGridObj.getCanvas());// тут оно как-то его создаёт, я хз
        stage.setScene(new Scene(root));
        stage.show(); // вызов окна
        gameObj.renderField(); // отрисовка поля

        setupGravity();

        // Взаимодействие с клавиатурой
        stage.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                long time = System.nanoTime();
//                System.out.println(event.getCode());
                if (event.getCode() == KeyCode.R) { // поворачивает фигуру на R
                    gameObj.figureRotation();
                    long time2 = System.nanoTime();
                    System.out.println(time2-time);
                    System.out.println();
                }
                if (event.getCode() == KeyCode.LEFT) { // двигает фигуру влево на клавишу LEFT
                    gameObj.figureLefter();
                }
                if (event.getCode() == KeyCode.RIGHT) { // двигает фигуру вправо на клавишу RIGHT
                    gameObj.figureRighter();
                }
                if (event.getCode() == KeyCode.SPACE) { // хард дроп
                    gameObj.hardDrop();
                }
            }
        });

        stage.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
//                System.out.println(event.getCode());
                if (event.getCode() == KeyCode.DOWN) { // снижает фигуру на DOWN
                    gameObj.figureDowner();
                }
            }
        });

    }

    // цикл имитирующий гравитацию (снижение фигур)
    private void setupGravity() {
        figureGravitationCycle = new Timeline(new KeyFrame(MOVE_SPEED, e -> {
            gameObj.figureDowner();
            if (gameObj.isGameOver()) {
                figureGravitationCycle.stop();
            }
        }));
        figureGravitationCycle.setCycleCount(Timeline.INDEFINITE);
        figureGravitationCycle.play();
    }

}
