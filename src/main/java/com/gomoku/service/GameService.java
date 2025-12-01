package com.gomoku.service;

import com.gomoku.model.Board;
import com.gomoku.model.GameState;
import com.gomoku.model.Move;
import com.gomoku.model.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class containing the core game logic for Gomoku.
 * Handles move validation, win detection, and game state management.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
public class GameService {
    private static final Logger logger = LoggerFactory.getLogger(GameService.class);
    
    private Board board;
    private GameState gameState;
    private Player currentPlayer;
    private List<Move> moveHistory;

    /**
     * Creates a new GameService with a default board.
     */
    public GameService() {
        this(new Board());
    }

    /**
     * Creates a new GameService with the specified board.
     * 
     * @param board The game board to use
     */
    public GameService(Board board) {
        this.board = board;
        this.gameState = GameState.NOT_STARTED;
        this.currentPlayer = Player.HUMAN;
        this.moveHistory = new ArrayList<>();
        logger.info("GameService initialized with board size: {}x{}", 
            board.getRows(), board.getColumns());
    }

    /**
     * Starts a new game, resetting the board and game state.
     */
    public void startNewGame() {
        board.clear();
        gameState = GameState.IN_PROGRESS;
        currentPlayer = Player.HUMAN;
        moveHistory.clear();
        logger.info("New game started");
    }

    /**
     * Gets the current game board.
     * 
     * @return The game board
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Sets a new board for the game.
     * 
     * @param board The new board
     */
    public void setBoard(Board board) {
        this.board = board;
        logger.debug("Board updated");
    }

    /**
     * Gets the current game state.
     * 
     * @return The game state
     */
    public GameState getGameState() {
        return gameState;
    }

    /**
     * Gets the current player whose turn it is.
     * 
     * @return The current player
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Gets the history of all moves made in the current game.
     * 
     * @return List of moves
     */
    public List<Move> getMoveHistory() {
        return new ArrayList<>(moveHistory);
    }

    /**
     * Validates if a move is legal at the specified position.
     * 
     * @param row The row index
     * @param column The column index
     * @return true if the move is valid, false otherwise
     */
    public boolean isValidMove(int row, int column) {
        if (gameState.isGameOver()) {
            logger.warn("Move attempted after game over");
            return false;
        }
        
        if (!board.isValidPosition(row, column)) {
            logger.warn("Invalid position: ({}, {})", row, column);
            return false;
        }
        
        if (!board.isEmpty(row, column)) {
            logger.warn("Position ({}, {}) is already occupied", row, column);
            return false;
        }
        
        return true;
    }

    /**
     * Makes a move at the specified position for the current player.
     * 
     * @param row The row index
     * @param column The column index
     * @return true if the move was successful, false otherwise
     */
    public boolean makeMove(int row, int column) {
        return makeMove(row, column, currentPlayer);
    }

    /**
     * Makes a move at the specified position for the specified player.
     * 
     * @param row The row index
     * @param column The column index
     * @param player The player making the move
     * @return true if the move was successful, false otherwise
     */
    public boolean makeMove(int row, int column, Player player) {
        if (!isValidMove(row, column)) {
            return false;
        }

        board.setCell(row, column, player);
        Move move = new Move(row, column, player);
        moveHistory.add(move);
        
        logger.info("Move made: {} at ({}, {})", player, row, column);

        // Check for win or draw
        if (checkWin(row, column, player)) {
            gameState = (player == Player.HUMAN) ? GameState.HUMAN_WON : GameState.COMPUTER_WON;
            logger.info("Game over: {} won!", player);
        } else if (board.isFull()) {
            gameState = GameState.DRAW;
            logger.info("Game over: Draw!");
        } else {
            // Switch to next player
            currentPlayer = currentPlayer.getOpponent();
        }

        return true;
    }

    /**
     * Checks if the specified player has won after placing a stone at the given position.
     * 
     * @param row The row of the last move
     * @param column The column of the last move
     * @param player The player who made the move
     * @return true if the player has won, false otherwise
     */
    public boolean checkWin(int row, int column, Player player) {
        if (player == Player.NONE) {
            return false;
        }

        // Check all four directions: horizontal, vertical, and two diagonals
        return checkDirection(row, column, player, 0, 1) ||  // Horizontal
               checkDirection(row, column, player, 1, 0) ||  // Vertical
               checkDirection(row, column, player, 1, 1) ||  // Diagonal \
               checkDirection(row, column, player, 1, -1);   // Diagonal /
    }

    /**
     * Checks if there are five or more consecutive stones in a specific direction.
     * 
     * @param row The row of the last move
     * @param column The column of the last move
     * @param player The player to check for
     * @param rowDelta The row direction (-1, 0, or 1)
     * @param colDelta The column direction (-1, 0, or 1)
     * @return true if five or more consecutive stones are found
     */
    private boolean checkDirection(int row, int column, Player player, 
                                   int rowDelta, int colDelta) {
        int count = 1; // Count the current stone

        // Check in positive direction
        count += countConsecutive(row, column, player, rowDelta, colDelta);

        // Check in negative direction
        count += countConsecutive(row, column, player, -rowDelta, -colDelta);

        return count >= Board.WIN_CONDITION;
    }

    /**
     * Counts consecutive stones of the same player in a specific direction.
     * 
     * @param row The starting row
     * @param column The starting column
     * @param player The player to count for
     * @param rowDelta The row direction
     * @param colDelta The column direction
     * @return The count of consecutive stones
     */
    private int countConsecutive(int row, int column, Player player, 
                                 int rowDelta, int colDelta) {
        int count = 0;
        int r = row + rowDelta;
        int c = column + colDelta;

        while (board.isValidPosition(r, c) && board.getCell(r, c) == player) {
            count++;
            r += rowDelta;
            c += colDelta;
        }

        return count;
    }

    /**
     * Gets all possible valid moves on the current board.
     * 
     * @return List of valid moves
     */
    public List<Move> getAvailableMoves() {
        if (gameState.isGameOver()) {
            return new ArrayList<>();
        }
        return board.getAvailableMoves();
    }

    /**
     * Undoes the last move made.
     * 
     * @return true if the undo was successful, false if no moves to undo
     */
    public boolean undoLastMove() {
        if (moveHistory.isEmpty()) {
            logger.warn("No moves to undo");
            return false;
        }

        Move lastMove = moveHistory.remove(moveHistory.size() - 1);
        board.setCell(lastMove.getRow(), lastMove.getColumn(), Player.NONE);
        
        // Reset game state if game was over
        if (gameState.isGameOver()) {
            gameState = GameState.IN_PROGRESS;
        }
        
        // Restore current player
        currentPlayer = lastMove.getPlayer();
        
        logger.info("Move undone: {}", lastMove);
        return true;
    }

    /**
     * Checks if the game is over.
     * 
     * @return true if the game has ended, false otherwise
     */
    public boolean isGameOver() {
        return gameState.isGameOver();
    }

    /**
     * Gets the winner of the game.
     * 
     * @return The winning player, or Player.NONE if no winner yet
     */
    public Player getWinner() {
        return gameState.getWinner();
    }

    /**
     * Resets the game to its initial state.
     */
    public void reset() {
        startNewGame();
    }
}
