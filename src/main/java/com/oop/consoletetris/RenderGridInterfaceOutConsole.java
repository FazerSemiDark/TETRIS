package com.oop.consoletetris;

import com.oop.tetris.RenderGridInterfaceOut;

public interface RenderGridInterfaceOutConsole extends RenderGridInterfaceOut {
    boolean setMpData(String data);
    int getPageIdx();
}
