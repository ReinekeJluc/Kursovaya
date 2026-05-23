package com.game2048.dao;

import com.game2048.model.User;
import com.game2048.utils.DatabaseManager;
import com.game2048.utils.PasswordUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class UserDAO {

    public boolean createUser(User user) {
        String sql = "INSERT INTO users (username, password_hash, high_score, created_at, last_login) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setInt(3, user.getHighScore());
            pstmt.setTimestamp(4, new Timestamp(user.getCreatedAt().getTime()));
            pstmt.setTimestamp(5, new Timestamp(user.getLastLogin().getTime()));

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Ошибка при создании пользователя: " + e.getMessage());
            return false;
        }
    }

    public User authenticateUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String passwordHash = rs.getString("password_hash");
                if (PasswordUtils.verifyPassword(password, passwordHash)) {
                    int userId = rs.getInt("id");
                    int highScore = rs.getInt("high_score");
                    Date createdAt = new Date(rs.getTimestamp("created_at").getTime());

                    // Обновляем время входа
                    String updateSql = "UPDATE users SET last_login = ? WHERE id = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        Date now = new Date();
                        updateStmt.setTimestamp(1, new Timestamp(now.getTime()));
                        updateStmt.setInt(2, userId);
                        updateStmt.executeUpdate();

                        // Возвращаем пользователя с новым временем
                        User user = new User();
                        user.setId(userId);
                        user.setUsername(username);
                        user.setPasswordHash(passwordHash);
                        user.setHighScore(highScore);
                        user.setCreatedAt(createdAt);
                        user.setLastLogin(now);

                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при аутентификации: " + e.getMessage());
        }
        return null;
    }

    public User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setPasswordHash(rs.getString("password_hash"));
                user.setHighScore(rs.getInt("high_score"));
                user.setCreatedAt(new Date(rs.getTimestamp("created_at").getTime()));
                user.setLastLogin(new Date(rs.getTimestamp("last_login").getTime()));
                return user;
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении пользователя: " + e.getMessage());
        }
        return null;
    }

    public boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при проверке пользователя: " + e.getMessage());
        }
        return false;
    }

    public boolean updateHighScore(int userId, int newHighScore) {
        String sql = "UPDATE users SET high_score = ? WHERE id = ? AND high_score < ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, newHighScore);
            pstmt.setInt(2, userId);
            pstmt.setInt(3, newHighScore);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Ошибка при обновлении рекорда: " + e.getMessage());
            return false;
        }
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY high_score DESC";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setPasswordHash(rs.getString("password_hash"));
                user.setHighScore(rs.getInt("high_score"));
                user.setCreatedAt(new Date(rs.getTimestamp("created_at").getTime()));
                user.setLastLogin(new Date(rs.getTimestamp("last_login").getTime()));
                users.add(user);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении списка пользователей: " + e.getMessage());
        }
        return users;
    }
}