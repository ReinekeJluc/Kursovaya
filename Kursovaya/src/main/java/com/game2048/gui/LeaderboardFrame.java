package com.game2048.gui;

import com.game2048.dao.UserDAO;
import com.game2048.model.User;
import com.game2048.utils.ActionLogger;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Окно таблицы лидеров
 */
public class LeaderboardFrame extends JFrame {
    private UserDAO userDAO;
    private JTable leaderboardTable;
    private DefaultTableModel tableModel;

    public LeaderboardFrame() {
        userDAO = new UserDAO();
        initComponents();
        loadLeaderboardData();
        ActionLogger.log("Открыта таблица лидеров", "INFO");
    }

    private void initComponents() {
        setTitle("Таблица лидеров - Игра 2048");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(250, 248, 239));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("ТАБЛИЦА ЛИДЕРОВ");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(119, 110, 101));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Место", "Игрок", "Рекорд", "Дата регистрации"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        leaderboardTable = new JTable(tableModel);
        leaderboardTable.setFont(new Font("Arial", Font.PLAIN, 14));
        leaderboardTable.setRowHeight(30);
        leaderboardTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        leaderboardTable.getTableHeader().setBackground(new Color(119, 110, 101));
        leaderboardTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(leaderboardTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(187, 173, 160)));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Обновить");
        refreshButton.setBackground(new Color(119, 110, 101));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> loadLeaderboardData());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(250, 248, 239));
        buttonPanel.add(refreshButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadLeaderboardData() {
        tableModel.setRowCount(0);
        List<User> users = userDAO.getAllUsers();

        int rank = 1;
        for (User user : users) {
            Object[] row = {
                    rank++,
                    user.getUsername(),
                    user.getHighScore(),
                    user.getCreatedAt() != null ? user.getCreatedAt().toString() : "Неизвестно"
            };
            tableModel.addRow(row);
        }

        if (users.isEmpty()) {
            tableModel.addRow(new Object[]{"-", "Нет пользователей", "-", "-"});
        }
    }
}