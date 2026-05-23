package com.game2048.utils;

import com.game2048.dao.UserDAO;
import com.game2048.model.User;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Генератор отчётов
 * Формирует персональные отчёты по пользователю и общие отчёты по всем игрокам
 */
public class ReportGenerator {
    private static final String REPORTS_DIR = "reports";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
    private static final SimpleDateFormat FILE_DATE_FORMAT = new SimpleDateFormat("yyyyMMdd_HHmmss");

    /**
     * Генерация персонального отчёта для конкретного пользователя
     */
    public static void generateUserReport(User user) throws IOException {
        createReportsDirectory();

        String filename = String.format("%s/user_report_%s_%d.txt",
                REPORTS_DIR,
                user.getUsername(),
                System.currentTimeMillis());

        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("============================================================");
            writer.println("ОТЧЁТ ПОЛЬЗОВАТЕЛЯ");
            writer.println("============================================================");
            writer.println();
            writer.println("Дата генерации: " + DATE_FORMAT.format(new Date()));
            writer.println();
            writer.println("ИНФОРМАЦИЯ О ПОЛЬЗОВАТЕЛЕ:");
            writer.println("----------------------------------------");
            writer.printf("ID: %d%n", user.getId());
            writer.printf("Имя пользователя: %s%n", user.getUsername());
            writer.printf("Рекорд: %d%n", user.getHighScore());
            writer.printf("Дата регистрации: %s%n",
                    user.getCreatedAt() != null ? DATE_FORMAT.format(user.getCreatedAt()) : "Неизвестно");
            writer.printf("Последний вход: %s%n",
                    user.getLastLogin() != null ? DATE_FORMAT.format(user.getLastLogin()) : "Неизвестно");
            writer.println();
            writer.println("СТАТИСТИКА ИГРЫ:");
            writer.println("----------------------------------------");
            writer.printf("Лучший результат: %d%n", user.getHighScore());
            writer.println();
            writer.println("============================================================");
            writer.println("Конец отчёта");
            writer.println("============================================================");
        }

        ActionLogger.log("Создан отчёт для пользователя: " + user.getUsername(), "INFO");
    }

    /**
     * Генерация общего отчёта по всем пользователям
     * Содержит список всех пользователей с рекордами, лучшего игрока и средний рекорд
     */
    public static void generateFullReport() throws IOException {
        createReportsDirectory();

        UserDAO userDAO = new UserDAO();
        List<User> users = userDAO.getAllUsers();

        String filename = String.format("%s/full_report_%s.txt",
                REPORTS_DIR,
                FILE_DATE_FORMAT.format(new Date()));

        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("============================================================");
            writer.println("ОБЩИЙ ОТЧЁТ ПО ВСЕМ ПОЛЬЗОВАТЕЛЯМ");
            writer.println("============================================================");
            writer.println();
            writer.println("Дата генерации: " + DATE_FORMAT.format(new Date()));
            writer.println();
            writer.printf("Всего пользователей в системе: %d%n", users.size());
            writer.println();

            if (users.isEmpty()) {
                writer.println("В системе пока нет зарегистрированных пользователей.");
                writer.println();
                writer.println("============================================================");
                writer.println("Конец отчёта");
                writer.println("============================================================");
                return;
            }

            writer.println("СПИСОК ВСЕХ ПОЛЬЗОВАТЕЛЕЙ С ИХ РЕКОРДАМИ:");
            writer.println("----------------------------------------");

            int rank = 1;
            for (User user : users) {
                writer.printf("%d. %s - Рекорд: %d%n",
                        rank++,
                        user.getUsername(),
                        user.getHighScore());
            }

            writer.println();
            writer.println("ДОПОЛНИТЕЛЬНАЯ СТАТИСТИКА:");
            writer.println("----------------------------------------");

            User bestPlayer = users.get(0);
            writer.printf("Лучший игрок: %s (Рекорд: %d)%n",
                    bestPlayer.getUsername(),
                    bestPlayer.getHighScore());

            int totalScore = 0;
            for (User user : users) {
                totalScore += user.getHighScore();
            }
            double averageScore = (double) totalScore / users.size();
            writer.printf("Средний рекорд по всем игрокам: %.2f%n", averageScore);

            writer.println();
            writer.println("============================================================");
            writer.println("Конец отчёта");
            writer.println("============================================================");
        }

        ActionLogger.log("Создан общий отчёт по всем пользователям", "INFO");
    }

    /**
     * Создание директории для отчётов, если она не существует
     */
    private static void createReportsDirectory() {
        File directory = new File(REPORTS_DIR);
        if (!directory.exists()) {
            boolean created = directory.mkdir();
            if (created) {
                System.out.println("Директория reports создана");
            }
        }
    }
}