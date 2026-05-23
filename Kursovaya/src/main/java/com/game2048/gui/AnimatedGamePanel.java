package com.game2048.gui;

import com.game2048.model.GameBoard;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Панель игрового поля с индикацией слияний
 */
public class AnimatedGamePanel extends JPanel {
    private GameBoard gameBoard;
    private List<MergeCell> mergedCells;
    private String lastDirection;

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

    private final Color MERGE_BORDER_COLOR = new Color(255, 215, 0);
    private final int BORDER_WIDTH = 4;

    public AnimatedGamePanel(GameBoard gameBoard) {
        this.gameBoard = gameBoard;
        this.mergedCells = new ArrayList<>();
        this.lastDirection = null;
        setBackground(new Color(187, 173, 160));
        setPreferredSize(new Dimension(500, 400));  // Увеличил ширину для стрелки
    }

    public void showMoveIndicator(int[][] oldBoard, int[][] newBoard, String direction) {
        mergedCells.clear();
        int size = gameBoard.getSize();

        boolean[][] isMoving = new boolean[size][size];
        boolean[][] usedOld = new boolean[size][size];

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int newVal = newBoard[i][j];
                if (newVal == 0) continue;

                for (int ii = 0; ii < size; ii++) {
                    for (int jj = 0; jj < size; jj++) {
                        if (!usedOld[ii][jj] && oldBoard[ii][jj] == newVal && canMoveTo(ii, jj, i, j, direction)) {
                            isMoving[i][j] = true;
                            usedOld[ii][jj] = true;
                            break;
                        }
                    }
                }
            }
        }

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int newVal = newBoard[i][j];
                if (newVal == 0) continue;

                if (!isMoving[i][j]) {
                    int halfValue = newVal / 2;
                    int foundHalfCount = 0;

                    for (int ii = 0; ii < size; ii++) {
                        for (int jj = 0; jj < size; jj++) {
                            if (oldBoard[ii][jj] == halfValue) {
                                foundHalfCount++;
                                if (foundHalfCount >= 2) break;
                            }
                        }
                    }

                    if (foundHalfCount >= 2) {
                        mergedCells.add(new MergeCell(i, j, newVal));
                    }
                }
            }
        }

        lastDirection = direction;
        repaint();
    }

    private boolean canMoveTo(int fromRow, int fromCol, int toRow, int toCol, String direction) {
        switch (direction) {
            case "left":  return fromRow == toRow && fromCol >= toCol;
            case "right": return fromRow == toRow && fromCol <= toCol;
            case "up":    return fromCol == toCol && fromRow >= toRow;
            case "down":  return fromCol == toCol && fromRow <= toRow;
            default: return false;
        }
    }

    public void refreshDisplay() {
        mergedCells.clear();
        lastDirection = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = gameBoard.getSize();
        int panelWidth = getWidth();
        int panelHeight = getHeight();

        // Вычисляем размер игрового поля (квадрат)
        int gameSize = Math.min(panelHeight, panelWidth - 60); // -60 для стрелки
        int tileSize = gameSize / size;
        int margin = 8;

        // Вычисляем смещение по X для центрирования поля
        int fieldX = (panelWidth - gameSize - 60) / 2;  // Центрируем с учётом места для стрелки

        int[][] board = gameBoard.getBoard();

        // Отрисовка игрового поля
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int value = board[i][j];
                int x = fieldX + j * tileSize + margin / 2;
                int y = i * tileSize + margin / 2;
                int w = tileSize - margin;
                int h = tileSize - margin;

                int colorIndex = 0;
                if (value > 0) {
                    colorIndex = (int) (Math.log(value) / Math.log(2));
                }
                if (colorIndex >= tileColors.length) {
                    colorIndex = tileColors.length - 1;
                }

                g2d.setColor(tileColors[colorIndex]);
                g2d.fillRoundRect(x, y, w, h, 12, 12);

                // Золотая обводка
                for (MergeCell cell : mergedCells) {
                    if (cell.row == i && cell.col == j) {
                        g2d.setStroke(new BasicStroke(BORDER_WIDTH));
                        g2d.setColor(MERGE_BORDER_COLOR);
                        g2d.drawRoundRect(x + 2, y + 2, w - 4, h - 4, 8, 8);
                        g2d.setStroke(new BasicStroke(1));
                    }
                }

                g2d.setColor(new Color(187, 173, 160));
                g2d.drawRoundRect(x, y, w, h, 12, 12);

                if (value > 0) {
                    String text = String.valueOf(value);
                    int fontSize = value >= 1000 ? 20 : value >= 100 ? 24 : 28;
                    g2d.setFont(new Font("Arial", Font.BOLD, fontSize));

                    FontMetrics fm = g2d.getFontMetrics();
                    int tw = fm.stringWidth(text);
                    int th = fm.getHeight();

                    g2d.setColor(value <= 4 ? new Color(119, 110, 101) : Color.WHITE);
                    g2d.drawString(text, x + (w - tw) / 2, y + (h - th) / 2 + fm.getAscent());
                }
            }
        }

        // Стрелка направления справа от поля
        if (lastDirection != null) {
            int arrowX = fieldX + gameSize + 20;
            int arrowY = panelHeight / 2;
            drawArrow(g2d, arrowX, arrowY, lastDirection, tileSize);
        }
    }

    private void drawArrow(Graphics2D g2d, int x, int y, String direction, int tileSize) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color(100, 149, 237));
        g2d.setStroke(new BasicStroke(3));

        int arrowSize = tileSize;

        switch (direction) {
            case "left":
                Path2D leftArrow = new Path2D.Float();
                leftArrow.moveTo(x + arrowSize, y);
                leftArrow.lineTo(x, y);
                leftArrow.lineTo(x + 10, y - 10);
                leftArrow.moveTo(x, y);
                leftArrow.lineTo(x + 10, y + 10);
                g2d.draw(leftArrow);
                break;
            case "right":
                Path2D rightArrow = new Path2D.Float();
                rightArrow.moveTo(x, y);
                rightArrow.lineTo(x + arrowSize, y);
                rightArrow.lineTo(x + arrowSize - 10, y - 10);
                rightArrow.moveTo(x + arrowSize, y);
                rightArrow.lineTo(x + arrowSize - 10, y + 10);
                g2d.draw(rightArrow);
                break;
            case "up":
                Path2D upArrow = new Path2D.Float();
                upArrow.moveTo(x, y + arrowSize);
                upArrow.lineTo(x, y);
                upArrow.lineTo(x - 10, y + 10);
                upArrow.moveTo(x, y);
                upArrow.lineTo(x + 10, y + 10);
                g2d.draw(upArrow);
                break;
            case "down":
                Path2D downArrow = new Path2D.Float();
                downArrow.moveTo(x, y);
                downArrow.lineTo(x, y + arrowSize);
                downArrow.lineTo(x - 10, y + arrowSize - 10);
                downArrow.moveTo(x, y + arrowSize);
                downArrow.lineTo(x + 10, y + arrowSize - 10);
                g2d.draw(downArrow);
                break;
        }

        // Текст направления
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.setColor(new Color(100, 149, 237));
        String dirText = "";
        switch (direction) {
            case "left": dirText = "ВЛЕВО"; break;
            case "right": dirText = "ВПРАВО"; break;
            case "up": dirText = "ВВЕРХ"; break;
            case "down": dirText = "ВНИЗ"; break;
        }

        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(dirText);
        g2d.drawString(dirText, x + arrowSize / 2 - textWidth / 2,
                direction.equals("up") ? y - 10 :
                        direction.equals("down") ? y + arrowSize + 15 :
                                y + (direction.equals("left") || direction.equals("right") ? 25 : 0));
    }

    private class MergeCell {
        int row, col;
        int newValue;

        MergeCell(int row, int col, int newValue) {
            this.row = row;
            this.col = col;
            this.newValue = newValue;
        }
    }
}