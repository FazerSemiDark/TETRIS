package com.oop.consoletetris;

import com.oop.tetris.Game;
import com.oop.tetris.IRenderGridGame;

import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class ConsoleApplication {
    static Game gameObj;
    static IRenderGridOutConsole RenderGridObj;
    static String input = "";
    private static final long MOVE_SPEED = 1;
    static boolean StopGameFlag = false;
    private static boolean MenuCycle = true;

    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        RenderGridObj = new ConsoleRenderGrid();

        while (MenuCycle) {
            switch (RenderGridObj.getPageIdx()) {
                case 0:
                    RenderGridObj.RenderMenu();
                    break;
                case 1:
                    switch (input) {
                        case "a": case "ф": case "A": case "Ф":
                            gameObj = new Game(20, 10, (IRenderGridGame) RenderGridObj);
                            MenuCycle = false;
                            break;
                        case "c": case "с": case "C": case "С":
                            RenderGridObj.RenderMpMenu();
                            break;
                    }
                    break;
                case 2:
                    switch (input) {
                        case "g": case "п": case "G": case "П":
                            RenderGridObj.RenderMpConnection();
                            break;
                        case "c": case "с": case "C": case "С":
                            RenderGridObj.RenderMakeMp();
                            break;
                    }
                    break;
                case 3:
                    System.out.println("sfzsdfas");
                    if (RenderGridObj.setMpData(input)) {
                        gameObj = new Game(20, 10, (IRenderGridGame) RenderGridObj, false);
                        if (gameObj.isGameOver()) RenderGridObj.RenderMpConnection();
                        else {
                            MenuCycle = false;
                        }
                        break;
                    } else {
                        RenderGridObj.RenderMpConnection();
                    }
                    break;
                case 4:
                    RenderGridObj.setMpData(input);
                    gameObj = new Game(20, 10, (IRenderGridGame) RenderGridObj, true);
                    if (gameObj.isGameOver()) RenderGridObj.RenderMakeMp();
                    else {
                        MenuCycle = false;
                    }
                    break;
            }
            if (MenuCycle) input = scan.next();
        }

        Runnable inputRun = () -> {
            while (!gameObj.isGameOver()) {
                input = scan.next();
                if (gameObj.isGameOver()) break;
                switch (input) {
                    case "a": case "ф":
                        gameObj.figureLefter();
                        break;
                    case "d": case "в":
                        gameObj.figureRighter();
                        break;
                    case "r": case "к":
                        gameObj.figureRotation();
                        break;
                    case "s": case "ы":
                        gameObj.figureDowner();
                        break;
                    case "f": case "а":
                        gameObj.hardDrop();
                        break;
                    default:
                        continue;
                }
                gameObj.renderField();
            }
            System.out.println();
        };

        Runnable GameRun = () -> {
            while (!gameObj.isGameOver()) {
                gameObj.renderField();
                try {
                    TimeUnit.SECONDS.sleep(MOVE_SPEED);
                } catch (InterruptedException e) {
                    System.out.println("InterruptedException");
                }
                gameObj.figureDowner();
            }
            gameObj.renderField();
            System.out.println("Хотите начать заново?(y/n)");
        };

        Thread inputThread = new Thread(inputRun);
        Thread GameThread = new Thread(GameRun);
        inputThread.start();
        GameThread.start();
        while (true) {
            if (!inputThread.isAlive()) {
                System.out.println(input);
                if (input.equals("n")) break;
                else if (input.equals("y")) {
                    RenderGridObj = new ConsoleRenderGrid();
                    gameObj = new Game(20, 10, (IRenderGridGame) RenderGridObj);
                    inputThread = new Thread(inputRun);
                    GameThread = new Thread(GameRun);
                    inputThread.start();
                    GameThread.start();
                } else {
                    System.out.println("Хотите начать заново?(y/n)");
                    input = scan.next();
                }
            }
        }
    }
}