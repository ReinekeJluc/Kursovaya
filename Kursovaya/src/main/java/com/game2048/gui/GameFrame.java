package com.game2048.gui;

import com.game2048.dao.UserDAO;
import com.game2048.model.GameBoard;
import com.game2048.model.User;
import com.game2048.utils.ActionLogger;
import com.game2048.utils.ReportGenerator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Главное игровое окно
 * Содержит игровое поле, управление, таблицу лидеров и генерацию отчётов
 */
public class GameFrame extends JFrame {
    private GameBoard gameBoard;
    private User currentUser;
    private AnimatedGamePanel gamePanel;
    private JLabel scoreLabel;
    private JLabel bestScoreLabel;
    private UserDAO userDAO;

    public GameFrame(User user) {
        this.currentUser = user;
        this.userDAO = new UserDAO();
        this.gameBoard = new GameBoard(4);
        this.gameBoard.setBestScore(user.getHighScore());

        initComponents();
        setupKeyListener();

        ActionLogger.log("Игровая сессия начата для пользователя: " + user.getUsername(), "INFO");
    }

    private void initComponents() {
        setTitle("Игра 2048 - " + currentUser.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(250, 248, 239));

        // Верхняя панель с информацией
        JPanel topPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        topPanel.setBackground(new Color(250, 248, 239));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel userLabel = new JLabel("Игрок: " + currentUser.getUsername());
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        userLabel.setForeground(new Color(119, 110, 101));

        scoreLabel = new JLabel("Счёт: 0");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 18));
        scoreLabel.setForeground(new Color(119, 110, 101));

        bestScoreLabel = new JLabel("Рекорд: " + currentUser.getHighScore());
        bestScoreLabel.setFont(new Font("Arial", Font.BOLD, 18));
        bestScoreLabel.setForeground(new Color(119, 110, 101));

        JButton leaderboardButton = new JButton("Таблица лидеров");
        leaderboardButton.setBackground(new Color(100, 149, 237));
        leaderboardButton.setForeground(Color.WHITE);
        leaderboardButton.setFocusPainted(false);
        leaderboardButton.addActionListener(e -> showLeaderboard());

        topPanel.add(userLabel);
        topPanel.add(scoreLabel);
        topPanel.add(bestScoreLabel);
        topPanel.add(leaderboardButton);

        // Игровое поле с индикацией
        gamePanel = new AnimatedGamePanel(gameBoard);
        gamePanel.setPreferredSize(new Dimension(480, 400));

        // Нижняя панель с кнопками
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        bottomPanel.setBackground(new Color(250, 248, 239));

        JButton restartButton = new JButton("Новая игра");
        restartButton.setBackground(new Color(119, 110, 101));
        restartButton.setForeground(Color.WHITE);
        restartButton.setFocusPainted(false);
        restartButton.addActionListener(e -> restartGame());

        JButton personalReportButton = new JButton("Мой отчёт");
        personalReportButton.setBackground(new Color(143, 122, 102));
        personalReportButton.setForeground(Color.WHITE);
        personalReportButton.setFocusPainted(false);
        personalReportButton.addActionListener(e -> generatePersonalReport());

        JButton fullReportButton = new JButton("Общий отчёт");
        fullReportButton.setBackground(new Color(100, 149, 237));
        fullReportButton.setForeground(Color.WHITE);
        fullReportButton.setFocusPainted(false);
        fullReportButton.addActionListener(e -> generateFullReport());

        JButton logoutButton = new JButton("Выйти");
        logoutButton.setBackground(new Color(187, 173, 160));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> logout());

        bottomPanel.add(restartButton);
        bottomPanel.add(personalReportButton);
        bottomPanel.add(fullReportButton);
        bottomPanel.add(logoutButton);

        add(topPanel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private void setupKeyListener() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (gameBoard.isGameOver()) {
                    return;
                }

                // Сохраняем состояние ДО хода для индикации
                int[][] oldBoard = copyBoard(gameBoard.getBoard());

                boolean moved = false;
                String direction = "";

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                        moved = gameBoard.moveLeft();
                        direction = "left";
                        break;
                    case KeyEvent.VK_RIGHT:
                        moved = gameBoard.moveRight();
                        direction = "right";
                        break;
                    case KeyEvent.VK_UP:
                        moved = gameBoard.moveUp();
                        direction = "up";
                        break;
                    case KeyEvent.VK_DOWN:
                        moved = gameBoard.moveDown();
                        direction = "down";
                        break;
                }

                if (moved) {
                    // Показываем индикацию хода
                    gamePanel.showMoveIndicator(oldBoard, gameBoard.getBoard(), direction);

                    // Обновляем UI
                    updateUI();

                    // Проверяем победу или поражение
                    if (gameBoard.isWin()) {
                        handleWin();
                    } else if (gameBoard.isGameOver()) {
                        handleGameOver();
                    }
                }
            }
        });
        setFocusable(true);
        requestFocusInWindow();
    }

    /**
     * Копирование состояния игрового поля
     */
    private int[][] copyBoard(int[][] original) {
        int size = original.length;
        int[][] copy = new int[size][size];
        for (int i = 0; i < size; i++) {
            System.arraycopy(original[i], 0, copy[i], 0, size);
        }
        return copy;
    }

    /**
     * Обновление интерфейса (счёт, рекорды)
     */
    private void updateUI() {
        scoreLabel.setText("Счёт: " + gameBoard.getScore());

        if (gameBoard.getScore() > currentUser.getHighScore()) {
            currentUser.setHighScore(gameBoard.getScore());
            bestScoreLabel.setText("Рекорд: " + currentUser.getHighScore());
            gameBoard.setBestScore(currentUser.getHighScore());
            userDAO.updateHighScore(currentUser.getId(), currentUser.getHighScore());
            ActionLogger.log("Новый рекорд пользователя " + currentUser.getUsername() +
                    ": " + currentUser.getHighScore(), "INFO");
        }

        gamePanel.repaint();
    }

    /**
     * Перезапуск игры
     */
    private void restartGame() {
        gameBoard.restartGame();
        gameBoard.setBestScore(currentUser.getHighScore());
        gamePanel.refreshDisplay();
        updateUI();
        ActionLogger.log("Игра перезапущена пользователем: " + currentUser.getUsername(), "INFO");
        requestFocusInWindow();
    }

    /**
     * Обработка победы
     */
    private void handleWin() {
        SwingUtilities.invokeLater(() -> {
            int option = JOptionPane.showConfirmDialog(this,
                    "Поздравляем! Вы достигли 2048!\nХотите продолжить игру?",
                    "Победа!",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE);

            if (option == JOptionPane.NO_OPTION) {
                restartGame();
            }
        });
        ActionLogger.log("Победа! Пользователь " + currentUser.getUsername() +
                " достиг 2048 с результатом " + gameBoard.getScore(), "INFO");
    }

    /**
     * Обработка окончания игры
     */
    private void handleGameOver() {
        SwingUtilities.invokeLater(() -> {
            String message = String.format(
                    "Игра окончена!\nВаш счёт: %d\nРекорд: %d\n\nХотите сыграть снова?",
                    gameBoard.getScore(),
                    currentUser.getHighScore()
            );

            int option = JOptionPane.showConfirmDialog(this,
                    message,
                    "Конец игры",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (option == JOptionPane.YES_OPTION) {
                restartGame();
            }
        });
        ActionLogger.log("Игра окончена. Пользователь: " + currentUser.getUsername() +
                ", счёт: " + gameBoard.getScore(), "INFO");
    }

    /**
     * Показать таблицу лидеров
     */
    private void showLeaderboard() {
        LeaderboardFrame leaderboard = new LeaderboardFrame();
        leaderboard.setVisible(true);
    }

    /**
     * Генерация персонального отчёта
     */
    private void generatePersonalReport() {
        try {
            ReportGenerator.generateUserReport(currentUser);
            JOptionPane.showMessageDialog(this,
                    "Персональный отчёт успешно создан в папке reports/",
                    "Отчёт сгенерирован",
                    JOptionPane.INFORMATION_MESSAGE);
            ActionLogger.log("Сгенерирован персональный отчёт для пользователя: " + currentUser.getUsername(), "INFO");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при генерации отчёта: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            ActionLogger.log("Ошибка генерации персонального отчёта: " + e.getMessage(), "ERROR");
        }
    }

    /**
     * Генерация общего отчёта по всем пользователям
     */
    private void generateFullReport() {
        try {
            ReportGenerator.generateFullReport();
            JOptionPane.showMessageDialog(this,
                    "Общий отчёт успешно создан в папке reports/\n" +
                            "Отчёт содержит список всех пользователей с их рекордами,\n" +
                            "информацию о лучшем игроке и средний рекорд по всем игрокам.",
                    "Отчёт сгенерирован",
                    JOptionPane.INFORMATION_MESSAGE);
            ActionLogger.log("Сгенерирован общий отчёт по всем пользователям", "INFO");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при генерации общего отчёта: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            ActionLogger.log("Ошибка генерации общего отчёта: " + e.getMessage(), "ERROR");
        }
    }

    /**
     * Выход из аккаунта
     */
    private void logout() {
        ActionLogger.log("Пользователь " + currentUser.getUsername() + " вышел из системы", "INFO");
        dispose();
        new LoginFrame().setVisible(true);
    }
}