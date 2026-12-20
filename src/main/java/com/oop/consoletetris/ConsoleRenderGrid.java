package com.oop.consoletetris;

import com.oop.tetris.CellState;
import com.oop.tetris.RenderGridAbstr;

import java.util.Arrays;

public class ConsoleRenderGrid extends RenderGridAbstr {
    private final int ROWS;
    private final int COLS;

    private final CellState[][] colourMatrix;// матрица цветов клеток
    private final CellState[][] colourMatrixMp;

    private int score=0;
    private int combination=0;
    private boolean hasCombination = false;

    private boolean multiplayerOn;
    private int PageIdx = 0;
    private int InputIpOrPort=0;
    private String IP;
    private int PORT;


    public ConsoleRenderGrid() {
        this(20,10);
    }

    public ConsoleRenderGrid(int rows, int cols) {
        this.ROWS = rows;
        this.COLS = cols;
        this.colourMatrix = new CellState[ROWS][COLS];
        for (CellState[] row : colourMatrix) {
            Arrays.fill(row, CellState.EMPTY);
        }

        this.colourMatrixMp = new CellState[ROWS][COLS];
        for (CellState[] row : colourMatrixMp) {
            Arrays.fill(row, CellState.EMPTY);
        }
    }


    @Override
    protected void renderRivalGrid(CellState[][] rivalGrid) {
        for(int i = 0 ;i < ROWS;i++){
            for(int j = 0;j<COLS;j++){
                colourMatrixMp[i][j] = rivalGrid[i][j];
            }
        }
    }

    @Override
    protected int getPORT() {return PORT;};
    protected void setPORT(String data){
        try {
            PORT = Integer.parseInt(data.trim());
        } catch (NumberFormatException e) {
            PORT = -1;
        }
    }
    @Override
    protected String getIP(){return IP;};
    protected boolean setIP(String data){
        IP = data;
        if(InputIpOrPort==1){
            return false;
        }
        return true;
    }
    protected boolean setMpData(String data){
        if(InputIpOrPort==2){
            setPORT(data);
            return true;
        }
        else {
            return setIP(data);
        }
    }



    @Override
    protected void render() {// отрисовка поля
        System.out.print("ОЧКИ: ");
        System.out.println(score);
        if(hasCombination){
            System.out.print("КОМБО ");
            System.out.print(combination);
            System.out.println("X ");
        }
        if(multiplayerOn) renderFieldMp();
        else renderField();

    }


    @Override
    protected void RenderMenu() {
        System.out.println("\u001B[1;31m"+"TETRIS"+"\u001B[0m");
        System.out.println();
        System.out.println("\u001B[1;33m"+"ВЫБЕРИТЕ РЕЖИМ ИГРЫ"+"\u001B[0m");
        System.out.println("\u001B[1;33m"+"A - Аркада    С - Соревновательный"+"\u001B[0m");
        ChangeThePage();
    };
    @Override
    protected void RenderMpMenu() {
        System.out.println("\u001B[1;33m"+"П - Подключиться    С - Создать"+"\u001B[0m");
        ChangeThePage();
    };
    @Override
    protected void RenderMpConnection() {
        switch(InputIpOrPort){
            case 0:
                System.out.println("\u001B[1;33m" + "НАПИШИТЕ IP ХОСТА" + "\u001B[0m");
                InputIpOrPort++;
                ChangeThePage();
                break;
            case 1:
                System.out.println("\u001B[1;33m" + "НАПИШИТЕ ПОРТ" + "\u001B[0m");
                InputIpOrPort++;
                break;
            case 2:
                System.out.println("\u001B[1;33m" + "НАПИШИТЕ IP ХОСТА" + "\u001B[0m");
                InputIpOrPort=0;
                break;
        }

    };

    @Override
    protected void wrongPORT(){
        System.out.println("\u001B[1;31m" + "НЕВЕРНЫЙ ПОРТ" + "\u001B[0m");
        if(InputIpOrPort == 2){
            InputIpOrPort = 0;
        }
        else InputIpOrPort = 1;

    };
    @Override
    protected  void wrongIP(){
        System.out.println("\u001B[1;31m" + "НЕВЕРНЫЙ IP" + "\u001B[0m");
        InputIpOrPort=2;
    };
    @Override
    protected void RenderMakeMp() {
        System.out.println("\u001B[1;33m" + "НАПИШИТЕ ПОРТ" + "\u001B[0m");
        InputIpOrPort=2;
        ChangeThePage(4);
    };
    private void ChangeThePage(){
        PageIdx++;
    }
    private void ChangeThePage(int x){
        PageIdx = x;
    }
    public int getPageIdx(){
        return PageIdx;
    }

    private void renderField(){
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                switch (colourMatrix[i][j]) { // определяет цвет клетки и рисует её
                    case RED:
                        System.out.print("\u001B[1;41m"+"\u001B[1;31m"+1+"\u001B[0m");
                        break;
                    case ORANGE:
                        System.out.print("\u001B[1;47m"+"\u001B[1;37m"+1+"\u001B[0m");
                        break;
                    case YELLOW:
                        System.out.print("\u001B[1;43m"+"\u001B[1;33m"+1+"\u001B[0m");
                        break;
                    case GREEN:
                        System.out.print("\u001B[1;42m"+"\u001B[1;32m"+1+"\u001B[0m");
                        break;
                    case LIGHT_BLUE:
                        System.out.print("\u001B[1;46m"+"\u001B[1;36m"+1+"\u001B[0m");
                        break;
                    case BLUE:
                        System.out.print("\u001B[1;44m"+"\u001B[1;34m"+1+"\u001B[0m");
                        break;
                    case VIOLET:
                        System.out.print("\u001B[1;45m"+"\u001B[1;35m"+1+"\u001B[0m");
                        break;
                    default:
                        System.out.print(0);
                        break;
                }
                System.out.print(' ');
            }
            System.out.println();
        }
        System.out.println();
        System.out.println();
    }

    private void renderFieldMp() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                printOnlineMatrixCell(i,j);
                System.out.print(' ');
            }
            System.out.print("  ");
            for(int j = 0;j<COLS;j++) {
                printLocalMatrixCell(i,j);
                System.out.print(' ');
            }
            System.out.println();
        }
        System.out.println();
        System.out.println();
    }

    private void printOnlineMatrixCell(int i,int j) {
        switch (colourMatrixMp[i][j]) {
            case RED:
                System.out.print("\u001B[1;41m"+"\u001B[1;31m"+1+"\u001B[0m");
                break;
            case ORANGE:
                System.out.print("\u001B[1;47m"+"\u001B[1;37m"+1+"\u001B[0m");
                break;
            case YELLOW:
                System.out.print("\u001B[1;43m"+"\u001B[1;33m"+1+"\u001B[0m");
                break;
            case GREEN:
                System.out.print("\u001B[1;42m"+"\u001B[1;32m"+1+"\u001B[0m");
                break;
            case LIGHT_BLUE:
                System.out.print("\u001B[1;46m"+"\u001B[1;36m"+1+"\u001B[0m");
                break;
            case BLUE:
                System.out.print("\u001B[1;44m"+"\u001B[1;34m"+1+"\u001B[0m");
                break;
            case VIOLET:
                System.out.print("\u001B[1;45m"+"\u001B[1;35m"+1+"\u001B[0m");
                break;
            default:
                System.out.print(0);
                break;
        }
    }

    private void printLocalMatrixCell(int i,int j){
        switch (colourMatrix[i][j]) { // определяет цвет клетки и рисует её
            case RED:
                System.out.print("\u001B[1;41m"+"\u001B[1;31m"+1+"\u001B[0m");
                break;
            case ORANGE:
                System.out.print("\u001B[1;47m"+"\u001B[1;37m"+1+"\u001B[0m");
                break;
            case YELLOW:
                System.out.print("\u001B[1;43m"+"\u001B[1;33m"+1+"\u001B[0m");
                break;
            case GREEN:
                System.out.print("\u001B[1;42m"+"\u001B[1;32m"+1+"\u001B[0m");
                break;
            case LIGHT_BLUE:
                System.out.print("\u001B[1;46m"+"\u001B[1;36m"+1+"\u001B[0m");
                break;
            case BLUE:
                System.out.print("\u001B[1;44m"+"\u001B[1;34m"+1+"\u001B[0m");
                break;
            case VIOLET:
                System.out.print("\u001B[1;45m"+"\u001B[1;35m"+1+"\u001B[0m");
                break;
            default:
                System.out.print(0);
                break;
        }
    }

    @Override
    protected void setFillCell(int c, int r, CellState color) {//помечает клетку как цветную
        colourMatrix[r][c] = color;
    }
    @Override
    protected void setEmptyCell(int r, int c) { // очищает клетку
        colourMatrix[c][r] = CellState.EMPTY;
    }
    @Override
    protected void renderScores(int scores){
        score = scores;
    };
    @Override
    protected void renderCombs(boolean hasCombs,int Comb){
        hasCombination = hasCombs;
        combination = Comb;
    };
}
