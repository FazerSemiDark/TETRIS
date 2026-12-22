package com.oop.tetris;
import com.oop.consoletetris.ConsoleRenderGrid;
import com.oop.javafx.RenderGrid;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class TetrisTest {
    @Test
    void lineIsFullTest(){
        TetrisGrid tetrisGridObj = new TetrisGrid(20, 10,(IRenderGridGame ) new ConsoleRenderGrid());
        for(int i = 0;i<20;i+=2){
                for(int j = 0;j<10;j++){
                    tetrisGridObj.setFillCell(j,i,CellState.RED);
                }
        }
        for(int i = 0;i<20;i+=2){
            assertTrue(tetrisGridObj.lineIsFull(i));
        }
        for(int i = 1;i<20;i+=2){
            assertFalse(tetrisGridObj.lineIsFull(i));
        }
    }
    @Test
    void FigureRotationTest() {
        int x = 0;
        T t = new T();
        int[][][] rotations = new int[][][] {
                { {2,2}, {1,1}, {1,2}, {0,2} },
                { {1,1}, {0,0}, {0,1}, {0,2} },
                { {2,0}, {1,0}, {1,1}, {0,0} },
                { {2,0}, {2,1}, {2,2}, {1,1} }
        };
        figureRotationCycle(t,rotations);
        I i = new I();
        rotations = new int[][][] {
                { {3,1}, {2,1}, {1,1}, {0,1} },
                { {2,0}, {2,1}, {2,2}, {2,3} },
                { {3,2}, {2,2}, {1,2}, {0,2} },
                { {1,0}, {1,1}, {1,2}, {1,3} }
        };
        figureRotationCycle(i,rotations);
        J j = new J();
        rotations = new int[][][] {
                { {2,0}, {2,1}, {1,1}, {0,1} },
                { {2,2}, {1,0}, {1,1}, {1,2} },
                { {2,1}, {1,1}, {0,1}, {0,2} },
                { {1,0}, {1,1}, {1,2}, {0,0} }
        };
        figureRotationCycle(j,rotations);
        L l = new L();
        rotations = new int[][][] {
                { {2,1}, {1,1}, {0,0}, {0,1} },
                { {2,0}, {1,0}, {1,1}, {1,2} },
                { {2,1}, {2,2}, {1,1}, {0,1} },
                { {1,0}, {1,1}, {1,2}, {0,2} }
        };
        figureRotationCycle(l,rotations);
        S s = new S();
        rotations = new int[][][] {
                { {2,1}, {1,0}, {1,1}, {0,0} },
                { {2,0}, {2,1}, {1,1}, {1,2} },
                { {2,2}, {1,1}, {1,2}, {0,1} },
                { {1,0}, {1,1}, {0,1}, {0,2} }
        };
        figureRotationCycle(s,rotations);

        Z z = new Z();
        rotations = new int[][][] {
                { {2,0}, {1,0}, {1,1}, {0,1} },
                { {2,1}, {2,2}, {1,0}, {1,1} },
                { {2,1}, {1,1}, {1,2}, {0,2} },
                { {1,1}, {1,2}, {0,0}, {0,1} }
        };
        figureRotationCycle(z,rotations);


    }
    void figureRotationCycle(Figure f,int[][][] rotations){
        int x = 0;
        for(x = 0; x < 4; x++){
            f.figureRotate();
            assertArrayEquals(rotations[x],f.getIdxL());
            if(!Arrays.deepEquals(f.getIdxL(),rotations[x])) {
                System.out.println(Arrays.deepToString(f.getIdxL()));
                System.out.println();
                System.out.println(Arrays.deepToString(rotations[x]));
                break;
            }
        }
    }
    @Test
    void CollisionTest() {
        ConsoleRenderGrid RenderGridObj = new ConsoleRenderGrid();
        Game gameObj = new Game(20,10, RenderGridObj);
        makeFigureWalls(gameObj);

        makeFigureOnField(gameObj,0);
        gameObj.figureRotation();
        gameObj.figureLefter();
        RotationWithCollision(gameObj);
        MovingWithCollision(gameObj,true);
        MovingWithCollision(gameObj,false);

        for (int i = 1; i < 7; i++) {
            RenderGridObj = new ConsoleRenderGrid();
            gameObj = new Game(20,10, RenderGridObj);
            makeFigureWalls(gameObj);
            makeFigureOnField(gameObj,i);
            gameObj.figureRotation();
            RotationWithCollision(gameObj);
            MovingWithCollision(gameObj,false);
        }
        gameObj.figureLefter();
        MovingWithCollision(gameObj,true);

    }
    void makeFigureWalls(Game gameObj){
        for(int j = 0;j<10;j+=2) {
            makeFigureOnField(gameObj,5);
            gameObj.figureLefter();
            gameObj.figureLefter();
            moveFigure(gameObj,18-j);
        }
        for(int j = 0;j<10;j+=2) {
            makeFigureOnField(gameObj,5);
            gameObj.figureRighter();
            gameObj.figureRighter();
            moveFigure(gameObj,18-j);
        }
        gameObj.renderField();
    }
    void RotationWithCollision(Game gameObj){
        moveFigure(gameObj,16);
        gameObj.renderField();
        int[][] GlobalCoords = gameObj.getGlobalCoords();
        gameObj.figureRotation();
        gameObj.renderField();
        int[][] newGlobalCoords = gameObj.getGlobalCoords();
        assertTrue(Arrays.deepEquals(GlobalCoords,newGlobalCoords));
    }
    void MovingWithCollision(Game gameObj,boolean movidx){
        int[][] GlobalCoords = gameObj.getGlobalCoords();
        if(movidx){
            gameObj.figureLefter();
        }
        else {
            gameObj.figureRighter();
        }
        gameObj.renderField();
        int[][] newGlobalCoords = gameObj.getGlobalCoords();
        assertTrue(Arrays.deepEquals(GlobalCoords,newGlobalCoords));
    }
    boolean moveFigure(Game gameObj,int dist){
        int i = 0;
        for (i = 0; i < dist; i++) {
            if(gameObj.figureDowner()) break;
        }
        if(i==0) return false;
        return true;
    }
    void makeFigureOnField(Game gameObj,int num){
        gameObj.createFigure(num);
        gameObj.figureDowner();
        gameObj.figureDowner();
    }

    @Test
    void endgameTest(){
        ConsoleRenderGrid RenderGridObj = new ConsoleRenderGrid();
        Game gameObj = new Game(20,10, RenderGridObj);
        for(int i = 0;i<2;i++){
            System.out.println(moveFigure(gameObj,20));
            gameObj.renderField();
        }
        for(int i = 2;i<15;i++){
            if(!moveFigure(gameObj,20)){
                gameObj.renderField();
                assertTrue(gameObj.isGameOver());
                break;
            }
            else if(i==14){
                System.out.println("Проверка не прошла");
                assertTrue(false);
            }
            gameObj.renderField();
        }

    }

}
