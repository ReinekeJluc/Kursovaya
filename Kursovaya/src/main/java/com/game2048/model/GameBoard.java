package com.game2048.model;

import java.util.Random;

/**
 * Модель игрового поля игры 2048
 * Содержит логику перемещения плиток и добавления новых чисел
 */
public class GameBoard {
    private int[][] board;
    private int score;
    private int bestScore;
    private final int size;
    private final Random random;
    private boolean gameOver;
    private boolean win;

    public GameBoard(int size) {
        this.size = size;
        this.board = new int[size][size];
        this.random = new Random();
        this.score = 0;
        this.gameOver = false;
        this.win = false;
        initGame();
    }

    /**
     * Инициализация игры: очистка поля и добавление двух начальных плиток
     */
    private void initGame() {
        clearBoard();
        addRandomTile();
        addRandomTile();
    }

    /**
     * Очистка игрового поля
     */
    private void clearBoard() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                board[i][j] = 0;
            }
        }
        score = 0;
        gameOver = false;
        win = false;
    }

    /**
     * Добавление случайной плитки (2 или 4) на случайную пустую клетку
     */
    public void addRandomTile() {
        int emptyCells = countEmptyCells();
        if (emptyCells == 0) return;

        int index = random.nextInt(emptyCells);
        int count = 0;
        
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] == 0) {
                    if (count == index) {
                        board[i][j] = random.nextInt(10) < 9 ? 2 : 4; // 90% шанс получить 2, 10% - 4
                        return;
                    }
                    count++;
                }
            }
        }
    }

    /**
     * Подсчёт количества пустых клеток
     */
    public int countEmptyCells() {
        int count = 0;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] == 0) count++;
            }
        }
        return count;
    }

    /**
     * Проверка, можно ли выполнить ход
     */
    public boolean isMovePossible() {
        if (countEmptyCells() > 0) return true;
        
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size - 1; j++) {
                if (board[i][j] == board[i][j + 1]) return true;
            }
        }
        
        for (int j = 0; j < size; j++) {
            for (int i = 0; i < size - 1; i++) {
                if (board[i][j] == board[i + 1][j]) return true;
            }
        }
        
        return false;
    }

    /**
     * Проверка победы (наличие плитки 2048)
     */
    public void checkWin() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j] == 2048) {
                    win = true;
                    return;
                }
            }
        }
    }

    /**
     * Проверка окончания игры
     */
    public void checkGameOver() {
        if (!isMovePossible()) {
            gameOver = true;
        }
    }

    /**
     * Движение влево
     */
    public boolean moveLeft() {
        boolean changed = false;
        for (int i = 0; i < size; i++) {
            int[] newRow = new int[size];
            int pos = 0;
            
            for (int j = 0; j < size; j++) {
                if (board[i][j] != 0) {
                    newRow[pos++] = board[i][j];
                }
            }
            
            for (int j = 0; j < size - 1; j++) {
                if (newRow[j] != 0 && newRow[j] == newRow[j + 1]) {
                    newRow[j] *= 2;
                    score += newRow[j];
                    newRow[j + 1] = 0;
                    changed = true;
                }
            }
            
            int[] finalRow = new int[size];
            pos = 0;
            for (int j = 0; j < size; j++) {
                if (newRow[j] != 0) {
                    finalRow[pos++] = newRow[j];
                }
            }
            
            for (int j = 0; j < size; j++) {
                if (board[i][j] != finalRow[j]) {
                    changed = true;
                }
                board[i][j] = finalRow[j];
            }
        }
        
        if (changed) {
            addRandomTile();
            checkWin();
            checkGameOver();
        }
        
        return changed;
    }

    /**
     * Движение вправо
     */
    public boolean moveRight() {
        reverseBoard();
        boolean changed = moveLeft();
        reverseBoard();
        return changed;
    }

    /**
     * Движение вверх
     */
    public boolean moveUp() {
        transposeBoard();
        boolean changed = moveLeft();
        transposeBoard();
        return changed;
    }

    /**
     * Движение вниз
     */
    public boolean moveDown() {
        transposeBoard();
        boolean changed = moveRight();
        transposeBoard();
        return changed;
    }

    /**
     * Транспонирование матрицы (для преобразования вертикальных движений в горизонтальные)
     */
    private void transposeBoard() {
        int[][] temp = new int[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                temp[j][i] = board[i][j];
            }
        }
        board = temp;
    }

    /**
     * Реверс строк (для преобразования движения вправо в движение влево)
     */
    private void reverseBoard() {
        int[][] temp = new int[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                temp[i][j] = board[i][size - 1 - j];
            }
        }
        board = temp;
    }

    /**
     * Перезапуск игры
     */
    public void restartGame() {
        clearBoard();
        addRandomTile();
        addRandomTile();
    }

    // Getters and Setters
    public int[][] getBoard() {
        return board;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getBestScore() {
        return bestScore;
    }

    public void setBestScore(int bestScore) {
        this.bestScore = bestScore;
    }

    public int getSize() {
        return size;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isWin() {
        return win;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }
}