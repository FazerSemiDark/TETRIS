package com.oop.tetris;

import java.io.*;

public final class Handshake {
    // Одинаково у всех совместимых копий программы
    private static final String MAGIC = "TETRIS-OOP-COPY-A7F3";

    public static boolean serverSide(InputStream in, OutputStream out) throws IOException {
        DataOutputStream dout = new DataOutputStream(out);
        DataInputStream  din  = new DataInputStream(in);
        dout.writeUTF(MAGIC);
        dout.flush();
        return MAGIC.equals(din.readUTF());
    }

    public static boolean clientSide(InputStream in, OutputStream out) throws IOException {
        DataInputStream  din  = new DataInputStream(in);
        DataOutputStream dout = new DataOutputStream(out);
        String got;
        try {
            got = din.readUTF();
        } catch (UTFDataFormatException e) {
            return false; // чужой протокол
        }
        if (!MAGIC.equals(got)) return false;
        dout.writeUTF(MAGIC);
        dout.flush();
        return true;
    }
}