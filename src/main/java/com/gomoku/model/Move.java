package com.gomoku.model;

import java.util.Objects;

/**
 * Represents a move in the Gomoku game, consisting of row and column coordinates
 * and the player making the move.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
public class Move {
    private final int row;
    private final int column;
    private final Player player;

    /**
     * Constructs a new Move with the specified row, column, and player.
     * 
     * @param row The row index (0-based)
     * @param column The column index (0-based)
     * @param player The player making the move
     */
    public Move(int row, int column, Player player) {
        this.row = row;
        this.column = column;
        this.player = player;
    }

    /**
     * Gets the row index of this move.
     * 
     * @return The row index
     */
    public int getRow() {
        return row;
    }

    /**
     * Gets the column index of this move.
     * 
     * @return The column index
     */
    public int getColumn() {
        return column;
    }

    /**
     * Gets the player who made this move.
     * 
     * @return The player
     */
    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Move move = (Move) o;
        return row == move.row && column == move.column && player == move.player;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, column, player);
    }

    @Override
    public String toString() {
        return String.format("Move{row=%d, col=%d, player=%s}", row, column, player);
    }
}
