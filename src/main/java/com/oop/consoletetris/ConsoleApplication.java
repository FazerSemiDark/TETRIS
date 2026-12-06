package com.oop.consoletetris;

import com.oop.tetris.Game;

import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class ConsoleApplication {
    static Game gameObj;
    static ConsoleRenderGrid RenderGridObj;
    static String input = "";
    private static final long MOVE_SPEED = 1;

    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        RenderGridObj = new ConsoleRenderGrid(); // создаём реализацию RenderGrid
        gameObj = new Game(20,10, RenderGridObj);
        Thread inputThread = new Thread(() -> { // поток ввода
            while (!gameObj.isGameOver()) {
                input = scan.next();
                switch(input){
                    case "a": // на клавишу a влево
                    case "ф": // на клавишу a влево
                        gameObj.figureLefter();
                        break;
                    case "d": // на клавишу d вправо
                    case "в": // на клавишу d вправо
                        gameObj.figureRighter();
                        break;
                    case "r": // на клавишу r вращение фигуры
                    case "к": // на клавишу r вращение фигуры
                        gameObj.figureRotation();
                        break;
                    case "s": // на клавишу s снижение фигуры вниз
                    case "ы": // на клавишу s снижение фигуры вниз
                        gameObj.figureDowner();
                        break;
                    case "f": // хард-дроп
                    case "а": // хард-дроп
                        gameObj.hardDrop();
                        break;
                    default:
                        continue;
                }
                RenderGridObj.render(); // отрисовка поля
            }
        });

        inputThread.start();
        while (!gameObj.isGameOver()) {
            RenderGridObj.render(); // отрисовка поля
            try {
                TimeUnit.SECONDS.sleep(MOVE_SPEED); // задержка отрисовки/скорость падения фигур
            }
            catch (InterruptedException e) {
                System.out.println("InterruptedException");
            }

            gameObj.figureDowner(); // падение фигуры
        }
    }
}
