package com.oop.javafx;

import com.oop.tetris.*;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

public class GameController {
    private static final Duration INITIAL_SPEED = Duration.millis(1000);
    private static final double BASE_WIDTH = 826; // исходная ширина окна

    private final Stage stage;
    private final IRenderGridOutJavafx renderGridObj;

    private Duration moveSpeed = INITIAL_SPEED;
    private Timeline figureGravitationCycle;
    private int currentGameLevel;
    private Game gameObj;

    // Текущий сетевой узел (для пересоздания Game при рестарте)
    private NetworkPeer currentPeer;
    private boolean currentIsHost;

    boolean MenuControl = true;
    boolean IsPause = false;
    boolean mpOn = false;

    public GameController(Stage stage, IRenderGridOutJavafx renderGridObj) {
        this.stage = stage;
        this.renderGridObj = renderGridObj;
    }

    public void onKeyPressed(KeyEvent event) {
        long time = System.nanoTime();
        if (!(MenuControl || IsPause)) {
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
            } else if (!IsPause) {
                gameObj.figureDowner();
            }
        }
        if (event.getCode() == KeyCode.ENTER) {
            if (gameObj.isBothGameOver() && mpOn) {
                // Рестарт у обоих
                gameObj.requestRestart();
            } else if (gameObj.isGameOver() && !mpOn) {
                gameObj.restart();
            } else if (IsPause) {
                IsPause = false;
                gameObj.renderPause(IsPause);
                figureGravitationCycle.play();
            }
        }
        if (event.getCode() == KeyCode.ESCAPE) {
            if (mpOn) {
                if (gameObj.isBothGameOver()) {
                    // Выход в меню у обоих
                    gameObj.requestExitToMenu();
                }
            } else {
                // одиночный режим — как раньше
                if (IsPause) { /* ... */ }
                else if (gameObj.isGameOver()) { /* ... */ }
                else { /* ... */ }
            }
        }
    }

    public void onKeyReleased(KeyEvent event) {
        if (event.getCode() == KeyCode.SPACE && MenuControl) {
            int cursorIdx = renderGridObj.getMenuCursor();
            int pageIdx = renderGridObj.getThePageIdx();
            switch (pageIdx) {
                case 0: // первое окно
                    switch (cursorIdx) {
                        case 0: // первая позиция курсора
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
                case 2: // меню подключения к серверу
                    if (cursorIdx == 2) {
                        System.out.println("Выбран клиент");
                        startMpGame(false);
                    } else if (cursorIdx == 3) {
                        // Отмена подключения
                        if (gameObj != null) {
                            gameObj.stopMultiplayer();
                        }
                        renderGridObj.resetConnectionState();
                        renderGridObj.DeletePORTtField();
                        renderGridObj.DeleteIPtField();
                        renderGridObj.DownThePage(0);
                        renderGridObj.renderMpMenu();
                    }
                    break;

                case 3: // меню создания сервера
                    if (cursorIdx == 1) {
                        System.out.println("Выбран хост");
                        startMpGame(true);
                    } else if (cursorIdx == 2) {
                        // Отмена сервера
                        if (gameObj != null) {
                            gameObj.stopMultiplayer();
                        }
                        renderGridObj.resetConnectionState();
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
        if (gameObj != null) gameObj.stopMultiplayer();

        int port = renderGridObj.getPORT();
        if (!NetworkValidator.isValidPort(port)) {
            renderGridObj.wrongPORT();
            return;
        }
        renderGridObj.showWaitingConnecting(port);
        renderGridObj.DeletePORTtField();

        Host host = new Host(port);
        currentPeer = host;
        currentIsHost = true;
        attachPeerToNewGame(host);
    }

    private void startClientMpGame() {
        if (gameObj != null) gameObj.stopMultiplayer();

        String ip = renderGridObj.getIP();
        int port = renderGridObj.getPORT();
        if (!NetworkValidator.isValidIp(ip)) { renderGridObj.wrongIP(); return; }
        if (!NetworkValidator.isValidPort(port)) { renderGridObj.wrongPORT(); return; }

        renderGridObj.showConnecting(ip, port);

        Client client = new Client(ip, port);
        currentPeer = client;
        currentIsHost = false;
        attachPeerToNewGame(client);
    }

    private void attachPeerToNewGame(NetworkPeer peer) {
        gameObj = new Game(20, 10, (IRenderGridGame) renderGridObj, peer);

        gameObj.setOnMultiplayerReady(() -> Platform.runLater(() -> {
            resizeWindow();
            renderGridObj.resetConnectionState();
            renderGridObj.DeleteIPtField();
            renderGridObj.DeletePORTtField();
            renderGridObj.setOnRestart(this::restartMpGame);
            currentGameLevel = 1;
            moveSpeed = INITIAL_SPEED;
            MenuControl = false;
            gameObj.renderField();
            renderGridObj.drawRivalGrid();
            setupGravity();
        }));

        gameObj.setOnMultiplayerError(() -> Platform.runLater(() -> {
            renderGridObj.showConnectionError("", 0, "Не удалось подключиться");
        }));

        gameObj.setOnMultiplayerExit(() -> Platform.runLater(() -> {
            // Возврат в главное меню
            mpOn = false;
            currentPeer = null;
            if (figureGravitationCycle != null) figureGravitationCycle.stop();
            restoreWindowSize();
            renderGridObj.DeleteIPtField();
            renderGridObj.DeletePORTtField();
            renderGridObj.DownThePage(0);
            renderGridObj.renderMenu();
            MenuControl = true;
        }));

        gameObj.startMultiplayer();
    }

    private void restartMpGame() {
        if (currentPeer == null) return;
        if (figureGravitationCycle != null) figureGravitationCycle.stop();
        attachPeerToNewGame(currentPeer);
    }

    private void resizeWindow() {
        if (stage.getWidth() == 826) return;
        double oldX = stage.getX();
        stage.setWidth(stage.getWidth() + 300);
        stage.setX(oldX);
        renderGridObj.resizeCanvas();
    }

    private void restoreWindowSize() {
        double oldX = stage.getX();
        stage.setWidth(BASE_WIDTH);
        stage.setX(oldX);
        // Canvas вернуть к исходному размеру
        renderGridObj.resizeCanvas(); // если resizeCanvas умеет и уменьшать — иначе добавить метод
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
}