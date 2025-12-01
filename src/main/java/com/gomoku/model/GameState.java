package com.gomoku.model;

/**
 * Enumeration representing the state of the game.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
public enum GameState {
    /**
     * The game is in progress.
     */
    IN_PROGRESS,
    
    /**
     * The human player has won.
     */
    HUMAN_WON,
    
    /**
     * The computer player has won.
     */
    COMPUTER_WON,
    
    /**
     * The game ended in a draw (board is full with no winner).
     */
    DRAW,
    
    /**
     * The game has not started yet.
     */
    NOT_STARTED;

    /**
     * Checks if the game has ended.
     * 
     * @return true if the game is over, false otherwise
     */
    public boolean isGameOver() {
        return this == HUMAN_WON || this == COMPUTER_WON || this == DRAW;
    }

    /**
     * Gets the winner of the game.
     * 
     * @return The winning player, or Player.NONE if no winner
     */
    public Player getWinner() {
        switch (this) {
            case HUMAN_WON:
                return Player.HUMAN;
            case COMPUTER_WON:
                return Player.COMPUTER;
            default:
                return Player.NONE;
        }
    }
}
