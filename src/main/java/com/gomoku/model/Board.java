package com.gomoku.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the Gomoku game board with configurable dimensions.
 * The standard Gomoku board is 15x15, but this implementation supports custom sizes.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
public class Board {
    private final int rows;
    private final int columns;
    private final Player[][] cells;
    private int moveCount;

    /**
     * Default board size for standard Gomoku game.
     */
    public static final int DEFAULT_SIZE = 15;

    /**
     * Number of consecutive stones needed to win.
     */
    public static final int WIN_CONDITION = 5;

    /**
     * Creates a square board with the default size (15x15).
     */
    public Board() {
        this(DEFAULT_SIZE);
    }

    /**
     * Creates a square board with the specified size.
     * 
     * @param size The size of the board (both rows and columns)
     */
    public Board(int size) {
        this(size, size);
    }

    /**
     * Creates a rectangular board with the specified dimensions.
     * 
     * @param rows The number of rows
     * @param columns The number of columns
     * @throws IllegalArgumentException if rows or columns are less than WIN_CONDITION
     */
    public Board(int rows, int columns) {
        if (rows < WIN_CONDITION || columns < WIN_CONDITION) {
            throw new IllegalArgumentException(
                String.format("Board dimensions must be at least %dx%d", WIN_CONDITION, WIN_CONDITION)
            );
        }
        this.rows = rows;
        this.columns = columns;
        this.cells = new Player[rows][columns];
        this.moveCount = 0;
        initializeBoard();
    }

    /**
     * Initializes all cells to NONE (empty).
     */
    private void initializeBoard() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                cells[i][j] = Player.NONE;
            }
        }
    }

    /**
     * Gets the number of rows on the board.
     * 
     * @return The number of rows
     */
    public int getRows() {
        return rows;
    }

    /**
     * Gets the number of columns on the board.
     * 
     * @return The number of columns
     */
    public int getColumns() {
        return columns;
    }

    /**
     * Gets the total number of moves made on the board.
     * 
     * @return The move count
     */
    public int getMoveCount() {
        return moveCount;
    }

    /**
     * Gets the player occupying the specified cell.
     * 
     * @param row The row index
     * @param column The column index
     * @return The player at the specified position, or Player.NONE if empty
     * @throws IllegalArgumentException if the position is out of bounds
     */
    public Player getCell(int row, int column) {
        validatePosition(row, column);
        return cells[row][column];
    }

    /**
     * Sets the player at the specified cell.
     * 
     * @param row The row index
     * @param column The column index
     * @param player The player to place at the position
     * @throws IllegalArgumentException if the position is out of bounds
     */
    public void setCell(int row, int column, Player player) {
        validatePosition(row, column);
        Player oldValue = cells[row][column];
        cells[row][column] = player;
        
        // Update move count
        if (oldValue == Player.NONE && player != Player.NONE) {
            moveCount++;
        } else if (oldValue != Player.NONE && player == Player.NONE) {
            moveCount--;
        }
    }

    /**
     * Checks if the specified position is valid on the board.
     * 
     * @param row The row index
     * @param column The column index
     * @return true if the position is valid, false otherwise
     */
    public boolean isValidPosition(int row, int column) {
        return row >= 0 && row < rows && column >= 0 && column < columns;
    }

    /**
     * Checks if the specified cell is empty.
     * 
     * @param row The row index
     * @param column The column index
     * @return true if the cell is empty, false otherwise
     * @throws IllegalArgumentException if the position is out of bounds
     */
    public boolean isEmpty(int row, int column) {
        validatePosition(row, column);
        return cells[row][column] == Player.NONE;
    }

    /**
     * Checks if the board is completely full.
     * 
     * @return true if all cells are occupied, false otherwise
     */
    public boolean isFull() {
        return moveCount >= rows * columns;
    }

    /**
     * Gets a list of all valid empty positions on the board.
     * 
     * @return List of moves representing empty positions
     */
    public List<Move> getAvailableMoves() {
        List<Move> moves = new ArrayList<>();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                if (cells[i][j] == Player.NONE) {
                    moves.add(new Move(i, j, Player.NONE));
                }
            }
        }
        return moves;
    }

    /**
     * Clears the entire board, setting all cells to empty.
     */
    public void clear() {
        initializeBoard();
        moveCount = 0;
    }

    /**
     * Creates a deep copy of this board.
     * 
     * @return A new Board instance with the same state
     */
    public Board copy() {
        Board newBoard = new Board(rows, columns);
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                newBoard.cells[i][j] = this.cells[i][j];
            }
        }
        newBoard.moveCount = this.moveCount;
        return newBoard;
    }

    /**
     * Validates that the specified position is within board bounds.
     * 
     * @param row The row index
     * @param column The column index
     * @throws IllegalArgumentException if the position is out of bounds
     */
    private void validatePosition(int row, int column) {
        if (!isValidPosition(row, column)) {
            throw new IllegalArgumentException(
                String.format("Position (%d, %d) is out of bounds. Board size: %dx%d",
                    row, column, rows, columns)
            );
        }
    }

    /**
     * Returns a string representation of the board for display.
     * 
     * @return A formatted string showing the current board state
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        
        // Column headers
        sb.append("   ");
        for (int j = 0; j < columns; j++) {
            sb.append(String.format("%2d ", j));
        }
        sb.append("\n");
        
        // Rows with content
        for (int i = 0; i < rows; i++) {
            sb.append(String.format("%2d ", i));
            for (int j = 0; j < columns; j++) {
                sb.append(" ").append(cells[i][j].toDisplayString()).append(" ");
            }
            sb.append("\n");
        }
        
        return sb.toString();
    }
}
