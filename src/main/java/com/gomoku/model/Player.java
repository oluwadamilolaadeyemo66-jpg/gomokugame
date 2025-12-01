package com.gomoku.model;

/**
 * Enumeration representing the players in the Gomoku game.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
public enum Player {
    /**
     * Represents the human player (typically uses 'X' or black stones).
     */
    HUMAN,
    
    /**
     * Represents the AI computer player (typically uses 'O' or white stones).
     */
    COMPUTER,
    
    /**
     * Represents an empty cell on the board.
     */
    NONE;

    /**
     * Returns the opposite player.
     * 
     * @return The opposite player, or NONE if called on NONE
     */
    public Player getOpponent() {
        switch (this) {
            case HUMAN:
                return COMPUTER;
            case COMPUTER:
                return HUMAN;
            default:
                return NONE;
        }
    }

    /**
     * Returns a string representation of the player for display purposes.
     * 
     * @return "X" for HUMAN, "O" for COMPUTER, "." for NONE
     */
    public String toDisplayString() {
        switch (this) {
            case HUMAN:
                return "X";
            case COMPUTER:
                return "O";
            default:
                return ".";
        }
    }
}
