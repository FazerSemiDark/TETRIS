package com.oop.tetris;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class GameSeeds extends Game{
    private int seedIndex;
    private int figureSeedIdx = 0;
    private int[] seedFigures ;

    public GameSeeds(int rows, int columns, RenderGridAbstr render_grid,int seedIdx) {
        super(rows, columns, render_grid, false);
        seedIndex = seedIdx;
        seedFigures = new int[21];
        SetSeed();
        createFigure();
    }

    private void SetSeed(){
        try (BufferedReader reader = new BufferedReader(new FileReader("src/main/java/seeds.txt"))) {
            String line;
            int curLine=0;
            while((line = reader.readLine()) != null) {
                if(curLine == seedIndex - 1) {
                    for(int i = 0;i<21;i++){
                        seedFigures[i] = line.charAt(i) - '0';
                    }
                    break;
                }
                curLine++;
            }
        }
        catch(IOException e) {
            throw new RuntimeException("Ошибка чтения файла",e);
        }
    }

    @Override
    protected void createFigure(){
        if(seedFigures==null){
            super.createFigure();
        }
        else {
            if (figureSeedIdx == 21) figureSeedIdx = 0;
            int figureNum = seedFigures[figureSeedIdx++];
            createFigure(figureNum);
        }
    }

}
