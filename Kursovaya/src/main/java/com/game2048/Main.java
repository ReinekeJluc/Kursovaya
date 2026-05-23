package com.game2048;

import com.game2048.gui.LoginFrame;
import com.game2048.utils.DatabaseManager;
import javax.swing.SwingUtilities;

/**
 * Главный класс приложения "Игра 2048"
 * Точка входа в программу
 * 
 * @author Course Work
 * @version 1.0
 */
public class Main {
    public static void main(String[] args) {
        // Запуск GUI в потоке обработки событий Swing
        SwingUtilities.invokeLater(() -> {
            try {
                // Инициализация базы данных
                DatabaseManager.initializeDatabase();
                
                // Отображение окна авторизации
                new LoginFrame().setVisible(true);
            } catch (Exception e) {
                System.err.println("Ошибка при запуске приложения: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}