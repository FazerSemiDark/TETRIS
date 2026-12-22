package com.oop.javafx;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class TetrisApplication extends Application {
    private GameController controller;
    private IRenderGridOutJavafx renderGridObj;

    @Override
    public void start(Stage stage) {
        renderGridObj = new RenderGrid(); // создаём реализацию RenderGrid
        controller = new GameController(stage, renderGridObj);

        stage.setScene(new Scene(renderGridObj.getRoot()));
        stage.show(); // вызов окна

        // Передаём фактическую ширину окна после показа
        controller.setBaseWidth(stage.getWidth());

        renderGridObj.renderMenu();

        // Взаимодействие с клавиатурой
        stage.addEventFilter(KeyEvent.KEY_PRESSED, e -> controller.onKeyPressed(e));
        stage.addEventFilter(KeyEvent.KEY_RELEASED, e -> controller.onKeyReleased(e));
    }
}