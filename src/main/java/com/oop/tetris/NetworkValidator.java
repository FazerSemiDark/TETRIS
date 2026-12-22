package com.oop.tetris;

// Проверка корректности IP и порта
public final class NetworkValidator {
    private NetworkValidator() {}

    public static boolean isValidIp(String ip) {
        if (ip == null) {
            return false;
        }
        ip = ip.trim();
        if (ip.isEmpty()) {
            return false;
        }

        // Проверяем, что это корректный IPv4-адрес
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            return false;
        }

        for (String part : parts) {
            if (part.isEmpty()) {
                return false;
            }
            // Только цифры, без знаков
            if (!part.matches("\\d+")) {
                return false;
            }
            // Без ведущих нулей (иначе "01" трактуется как восьмеричное в некоторых парсерах)
            if (part.length() > 1 && part.startsWith("0")) {
                return false;
            }
            int value;
            try {
                value = Integer.parseInt(part);
            } catch (NumberFormatException e) {
                return false;
            }
            if (value < 0 || value > 255) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidPort(int port) {
        return port >= 1 && port <= 65535;
    }
}