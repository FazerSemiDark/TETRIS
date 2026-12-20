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
    private static boolean MenuCycle = true;

    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        RenderGridObj = new ConsoleRenderGrid(); // создаём реализацию RenderGrid


       while(MenuCycle){
        switch(RenderGridObj.getPageIdx()){
            case 0:
                RenderGridObj.RenderMenu();
                break;
            case 1:
                switch(input){
                    case "a":
                    case "ф":
                    case "A":
                    case "Ф":
                        gameObj=new Game(20,10,RenderGridObj);
                        MenuCycle=false;
                        break;
                    case "c":
                    case "с":
                    case "C":
                    case "С":
                        RenderGridObj.RenderMpMenu();

                        break;
                }
                break;
            case 2:
                switch(input){
                    case "g":
                    case "п":
                    case "G":
                    case "П":
                        RenderGridObj.RenderMpConnection();
                        break;
                    case "c":
                    case "с":
                    case "C":
                    case "С":
                        RenderGridObj.RenderMakeMp();
                        break;
                }
                break;
            case 3:
                System.out.println("sfzsdfas");
                if(RenderGridObj.setMpData(input)) {

                    gameObj = new Game(20, 10, RenderGridObj, false);
                    if (gameObj.isGameOver()) RenderGridObj.RenderMpConnection();
                    else {
                        MenuCycle = false;
                    }
                    break;
                }
                else {
                    RenderGridObj.RenderMpConnection();
                }
                break;
            case 4:
                RenderGridObj.setMpData(input);
                gameObj = new Game(20, 10, RenderGridObj, true);
                if(gameObj.isGameOver()) RenderGridObj.RenderMakeMp();
                else {
                    MenuCycle = false;
                }
                break;



        }
           if(MenuCycle) input = scan.next();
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
                    gameObj = new Game(20,10, RenderGridObj);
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
