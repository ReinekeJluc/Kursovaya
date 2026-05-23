package com.game2048.utils;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Логирование действий пользователей и состояния программы
 */
public class ActionLogger {
    private static final String LOG_FILE = "game2048.log";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    /**
     * Запись сообщения в лог
     */
    public static void log(String message, String level) {
        String timestamp = DATE_FORMAT.format(new Date());
        String logMessage = String.format("[%s] [%s] %s", timestamp, level, message);
        
        // Вывод в консоль
        System.out.println(logMessage);
        
        // Запись в файл
        try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            writer.println(logMessage);
        } catch (IOException e) {
            System.err.println("Ошибка при записи в лог: " + e.getMessage());
        }
    }
    
    /**
     * Логирование информационного сообщения
     */
    public static void info(String message) {
        log(message, "INFO");
    }
    
    /**
     * Логирование предупреждения
     */
    public static void warning(String message) {
        log(message, "WARNING");
    }
    
    /**
     * Логирование ошибки
     */
    public static void error(String message) {
        log(message, "ERROR");
    }
    
    /**
     * Логирование действия пользователя
     */
    public static void logUserAction(int userId, String action, int score) {
        String message = String.format("UserID: %d, Action: %s, Score: %d", userId, action, score);
        log(message, "USER_ACTION");
    }
}