    package com.oop.tetris;

    import java.util.Arrays;

    public class TetrisGrid {
        public RenderGridAbstr renderGrid;

        public int rows;
        public int cols;

        private final CellState[][] grid;

        // Задаём количество строк и столбцов
        public TetrisGrid(int rws, int clmns, RenderGridAbstr rendGr) { // задаём размер поля и реализацию RenderGrid
            this.rows = rws;
            this.cols = clmns;
            this.renderGrid = rendGr;

            this.grid = new CellState[cols][rows];
            for (CellState[] row : grid) {
                Arrays.fill(row, CellState.EMPTY);
            }
        }

        protected void setMp(){
            renderGrid.SetMultiplayer(true);
        }
        protected String getIp(){
            return renderGrid.getIP();
        }
        protected int getPort(){
            return  renderGrid.getPORT();
        }
        protected void wrongIp(){
            renderGrid.wrongIP();
        }
        protected void wrongPort(){
            renderGrid.wrongPORT();
        }

        protected void makeField(){
            renderGrid.render();
        }

        // Заполняем ячейку и просим RenderCell отрисовать её
        public void setFillCell(int x, int y, CellState color) {
            //System.out.println(color);
            grid[x][y] = color;
            renderGrid.setFillCell(x, y, color);
        }

        // Убирает ячейку и убирает визуальную отрисовку
        public void setEmptyCell(int x, int y) {
            grid[x][y] = CellState.EMPTY;
            renderGrid.setEmptyCell(x, y);
        }
        public void setScores(int scores){
            renderGrid.renderScores(scores);
        }
        public void setCombs(boolean hasCombs,int comb) {
            renderGrid.renderCombs(hasCombs,comb);
        }
        // Проверяем заполнена ли ячейка
        public boolean isFull(int x, int y) {
            return !grid[x][y].isEmpty();
        }

        // Проверяем заполнена ли линия
        public boolean lineIsFull(int y) {
            for (int x = 0; x < cols; x++) {
                if (!isFull(x, y)) {
//                    System.out.println(x + ", " + y);
//                    System.out.println("line is not full");
                    return false;
                }
            }
            System.out.println("line is full");
            return true;
        }

        // Стираем линию
        public void setEmptyLine(int y) {
            for (int x = 0; x < cols; x++) {
                setEmptyCell(x, y);
            }
        }

        // Переставляем строки местами
        public void replaceLine(int y, int newY) {
            setEmptyLine(newY);
            for (int x = 0; x < cols; x++) {
                if (!grid[x][y].isEmpty()) {
                    setFillCell(x, newY, grid[x][y]);
                }
            }
            setEmptyLine(y);
        }
    }
