package com.game2048.gui;

import com.game2048.model.GameBoard;

import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel {
    private GameBoard gameBoard;
    private final Color[] tileColors = {
            new Color(205, 193, 180), // 0
            new Color(238, 228, 218), // 2
            new Color(237, 224, 200), // 4
            new Color(242, 177, 121), // 8
            new Color(245, 149, 99),  // 16
            new Color(246, 124, 95),  // 32
            new Color(246, 94, 59),   // 64
            new Color(237, 207, 114), // 128
            new Color(237, 204, 97),  // 256
            new Color(237, 200, 80),  // 512
            new Color(237, 197, 63),  // 1024
            new Color(237, 194, 46)   // 2048
    };

    public GamePanel(GameBoard gameBoard) {
        this.gameBoard = gameBoard;
        setBackground(new Color(187, 173, 160));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = gameBoard.getSize();
        int panelSize = Math.min(getWidth(), getHeight());
        int tileSize = panelSize / size;
        int margin = 10;

        int[][] board = gameBoard.getBoard();

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int value = board[i][j];
                int x = j * tileSize + margin / 2;
                int y = i * tileSize + margin / 2;
                int tileWidth = tileSize - margin;
                int tileHeight = tileSize - margin;

                int colorIndex = 0;
                if (value > 0) {
                    colorIndex = (int) (Math.log(value) / Math.log(2));
                }
                if (colorIndex >= tileColors.length) {
                    colorIndex = tileColors.length - 1;
                }

                g2d.setColor(tileColors[colorIndex]);
                g2d.fillRoundRect(x, y, tileWidth, tileHeight, 8, 8);

                g2d.setColor(new Color(187, 173, 160));
                g2d.drawRoundRect(x, y, tileWidth, tileHeight, 8, 8);

                if (value > 0) {
                    String text = String.valueOf(value);
                    int fontSize = value >= 1000 ? 20 : value >= 100 ? 24 : 28;
                    g2d.setFont(new Font("Arial", Font.BOLD, fontSize));

                    FontMetrics fm = g2d.getFontMetrics();
                    int textWidth = fm.stringWidth(text);
                    int textHeight = fm.getHeight();

                    g2d.setColor(value <= 4 ? new Color(119, 110, 101) : Color.WHITE);
                    g2d.drawString(text,
                            x + (tileWidth - textWidth) / 2,
                            y + (tileHeight - textHeight) / 2 + fm.getAscent());
                }
            }
        }
    }
}