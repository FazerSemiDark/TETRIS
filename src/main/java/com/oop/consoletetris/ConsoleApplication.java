package com.oop.consoletetris;

import com.oop.tetris.Game;

import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class ConsoleApplication {
    static Game gameObj;
    static ConsoleRenderGrid RenderGridObj;
    static String input = "";
    private static final long MOVE_SPEED = 1;
    static boolean StopGameFlag = false;

    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        RenderGridObj = new ConsoleRenderGrid(); // создаём реализацию RenderGrid


        System.out.println("\u001B[1;31m"+"TETRIS"+"\u001B[0m");
        System.out.println();
        System.out.println("\u001B[1;33m"+"ВЫБЕРИТЕ РЕЖИМ ИГРЫ"+"\u001B[0m");
        System.out.println("\u001B[1;33m"+"A - Аркада    С - Соревновательный"+"\u001B[0m");
        input = scan.next();
        switch(input){
            case "a":
            case "ф":
                gameObj = new Game(20,10, RenderGridObj,false);
                break;
            case "c":
            case "с":
                gameObj = new Game(20,10, RenderGridObj,true);
                break;
        }
        Runnable inputRun = () -> { // поток ввода
            while (!gameObj.isGameOver()) {
                input = scan.next();
                if(gameObj.isGameOver()) break;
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
            System.out.println();
            //return;
        };

        Runnable GameRun = () -> {
            while (!gameObj.isGameOver()) {
                RenderGridObj.render(); // отрисовка поля
                try {
                    TimeUnit.SECONDS.sleep(MOVE_SPEED); // задержка отрисовки/скорость падения фигур
                } catch (InterruptedException e) {
                    System.out.println("InterruptedException");
                }

                gameObj.figureDowner(); // падение фигуры
            }
            RenderGridObj.render();
            System.out.println("Хотите начать заново?(y/n)");
        };

        Thread inputThread = new Thread(inputRun);
        Thread GameThread = new Thread(GameRun);
        inputThread.start();
        GameThread.start();
        while(true){
            if(!inputThread.isAlive()){
                System.out.println(input);
                if(input.equals("n")) break;
                else if(input.equals("y")){
                    RenderGridObj = new ConsoleRenderGrid();
                    gameObj = new Game(20,10, RenderGridObj,false);
                    inputThread = new Thread(inputRun);
                    GameThread = new Thread(GameRun);
                    inputThread.start();
                    GameThread.start();
                }
                else {
                    System.out.println("Хотите начать заново?(y/n)");
                    input = scan.next();
                }
            }
        }


    }

}
