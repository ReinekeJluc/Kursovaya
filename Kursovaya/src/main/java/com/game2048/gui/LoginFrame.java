package com.game2048.gui;

import com.game2048.dao.UserDAO;
import com.game2048.model.User;
import com.game2048.utils.ActionLogger;
import com.game2048.utils.PasswordUtils;

import javax.swing.*;
import java.awt.*;

/**
 * Окно авторизации и регистрации с таблицей лидеров
 */
public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private UserDAO userDAO;

    public LoginFrame() {
        userDAO = new UserDAO();
        initComponents();
        ActionLogger.log("Приложение запущено", "INFO");
    }

    private void initComponents() {
        setTitle("Игра 2048 - Авторизация");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(250, 248, 239));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Заголовок
        JLabel titleLabel = new JLabel("Добро пожаловать в 2048!");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(119, 110, 101));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Поле имени пользователя
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel usernameLabel = new JLabel("Имя пользователя:");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(usernameLabel, gbc);

        gbc.gridx = 1;
        usernameField = new JTextField(15);
        mainPanel.add(usernameField, gbc);

        // Поле пароля
        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel passwordLabel = new JLabel("Пароль:");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(15);
        mainPanel.add(passwordField, gbc);

        // Кнопки входа и регистрации
        gbc.gridy = 3;
        gbc.gridx = 0;
        JButton loginButton = new JButton("Войти");
        loginButton.setBackground(new Color(119, 110, 101));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        mainPanel.add(loginButton, gbc);

        gbc.gridx = 1;
        JButton registerButton = new JButton("Регистрация");
        registerButton.setBackground(new Color(143, 122, 102));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        mainPanel.add(registerButton, gbc);

        // Кнопка таблицы лидеров
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JButton leaderboardButton = new JButton("Таблица лидеров");
        leaderboardButton.setBackground(new Color(100, 149, 237));
        leaderboardButton.setForeground(Color.WHITE);
        leaderboardButton.setFocusPainted(false);
        leaderboardButton.setFont(new Font("Arial", Font.BOLD, 14));
        mainPanel.add(leaderboardButton, gbc);

        // Обработчики событий
        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> register());
        leaderboardButton.addActionListener(e -> showLeaderboard());

        add(mainPanel);
        getRootPane().setDefaultButton(loginButton);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Пожалуйста, заполните все поля");
            return;
        }

        try {
            User user = userDAO.authenticateUser(username, password);
            if (user != null) {
                ActionLogger.log("Пользователь " + username + " успешно вошел в систему", "INFO");
                dispose();
                new GameFrame(user).setVisible(true);
            } else {
                showError("Неверное имя пользователя или пароль");
                ActionLogger.log("Неудачная попытка входа для пользователя: " + username, "WARNING");
            }
        } catch (Exception e) {
            showError("Ошибка при входе: " + e.getMessage());
            ActionLogger.log("Ошибка при входе: " + e.getMessage(), "ERROR");
        }
    }

    private void register() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Пожалуйста, заполните все поля");
            return;
        }

        if (password.length() < 4) {
            showError("Пароль должен содержать минимум 4 символа");
            return;
        }

        if (username.length() < 3) {
            showError("Имя пользователя должно содержать минимум 3 символа");
            return;
        }

        try {
            if (userDAO.isUsernameExists(username)) {
                showError("Пользователь с таким именем уже существует");
                return;
            }

            String passwordHash = PasswordUtils.hashPassword(password);
            User newUser = new User(username, passwordHash);

            if (userDAO.createUser(newUser)) {
                JOptionPane.showMessageDialog(this,
                        "Регистрация успешна! Теперь вы можете войти.",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
                ActionLogger.log("Зарегистрирован новый пользователь: " + username, "INFO");
                usernameField.setText("");
                passwordField.setText("");
            } else {
                showError("Ошибка при регистрации");
            }
        } catch (Exception e) {
            showError("Ошибка при регистрации: " + e.getMessage());
            ActionLogger.log("Ошибка при регистрации: " + e.getMessage(), "ERROR");
        }
    }

    private void showLeaderboard() {
        LeaderboardFrame leaderboard = new LeaderboardFrame();
        leaderboard.setVisible(true);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Ошибка",
                JOptionPane.ERROR_MESSAGE);
    }
}