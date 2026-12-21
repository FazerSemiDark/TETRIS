package com.oop.consoletetris;

import com.oop.tetris.IRenderGridOut;

public interface IRenderGridOutConsole extends IRenderGridOut {
    boolean setMpData(String data);
    int getPageIdx();
}
