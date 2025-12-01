package com.gomoku.service;

import com.gomoku.model.Board;
import com.gomoku.model.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service for editing the game board, allowing users to place or remove
 * stones at any position for setting up custom board configurations.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
public class BoardEditorService {
    private static final Logger logger = LoggerFactory.getLogger(BoardEditorService.class);
    
    private Board board;

    /**
     * Creates a new BoardEditorService with a default board.
     */
    public BoardEditorService() {
        this(new Board());
    }

    /**
     * Creates a new BoardEditorService with the specified board.
     * 
     * @param board The board to edit
     */
    public BoardEditorService(Board board) {
        this.board = board;
        logger.debug("BoardEditorService initialized");
    }

    /**
     * Gets the current board being edited.
     * 
     * @return The board
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Sets a new board for editing.
     * 
     * @param board The new board
     */
    public void setBoard(Board board) {
        this.board = board;
        logger.debug("Board updated in editor");
    }

    /**
     * Places a stone for the specified player at the given position.
     * 
     * @param row The row index
     * @param column The column index
     * @param player The player (HUMAN or COMPUTER)
     * @return true if the stone was placed successfully, false otherwise
     */
    public boolean placeStone(int row, int column, Player player) {
        if (!board.isValidPosition(row, column)) {
            logger.warn("Invalid position for placing stone: ({}, {})", row, column);
            return false;
        }

        if (player == Player.NONE) {
            logger.warn("Cannot place stone for NONE player");
            return false;
        }

        board.setCell(row, column, player);
        logger.info("Stone placed: {} at ({}, {})", player, row, column);
        return true;
    }

    /**
     * Removes a stone from the specified position.
     * 
     * @param row The row index
     * @param column The column index
     * @return true if a stone was removed, false if position was already empty
     */
    public boolean removeStone(int row, int column) {
        if (!board.isValidPosition(row, column)) {
            logger.warn("Invalid position for removing stone: ({}, {})", row, column);
            return false;
        }

        if (board.isEmpty(row, column)) {
            logger.debug("Position ({}, {}) is already empty", row, column);
            return false;
        }

        board.setCell(row, column, Player.NONE);
        logger.info("Stone removed from ({}, {})", row, column);
        return true;
    }

    /**
     * Toggles the stone at the specified position.
     * If empty, places a stone for the given player.
     * If occupied, removes the stone.
     * 
     * @param row The row index
     * @param column The column index
     * @param player The player to place if the cell is empty
     * @return true if the operation was successful
     */
    public boolean toggleStone(int row, int column, Player player) {
        if (!board.isValidPosition(row, column)) {
            return false;
        }

        if (board.isEmpty(row, column)) {
            return placeStone(row, column, player);
        } else {
            return removeStone(row, column);
        }
    }

    /**
     * Clears the entire board, removing all stones.
     */
    public void clearBoard() {
        board.clear();
        logger.info("Board cleared");
    }

    /**
     * Fills a specific row with stones for the given player.
     * 
     * @param row The row to fill
     * @param player The player whose stones to place
     * @return true if successful, false if row is invalid
     */
    public boolean fillRow(int row, Player player) {
        if (row < 0 || row >= board.getRows()) {
            logger.warn("Invalid row: {}", row);
            return false;
        }

        if (player == Player.NONE) {
            logger.warn("Cannot fill row with NONE player");
            return false;
        }

        for (int col = 0; col < board.getColumns(); col++) {
            board.setCell(row, col, player);
        }
        
        logger.info("Row {} filled with {} stones", row, player);
        return true;
    }

    /**
     * Fills a specific column with stones for the given player.
     * 
     * @param column The column to fill
     * @param player The player whose stones to place
     * @return true if successful, false if column is invalid
     */
    public boolean fillColumn(int column, Player player) {
        if (column < 0 || column >= board.getColumns()) {
            logger.warn("Invalid column: {}", column);
            return false;
        }

        if (player == Player.NONE) {
            logger.warn("Cannot fill column with NONE player");
            return false;
        }

        for (int row = 0; row < board.getRows(); row++) {
            board.setCell(row, column, player);
        }
        
        logger.info("Column {} filled with {} stones", column, player);
        return true;
    }

    /**
     * Creates a test pattern for win condition testing.
     * Places five consecutive stones for the specified player.
     * 
     * @param startRow The starting row
     * @param startCol The starting column
     * @param player The player
     * @param rowDelta Row direction (0 for horizontal, 1 for diagonal)
     * @param colDelta Column direction (1 for horizontal/diagonal, 0 for vertical)
     * @return true if pattern was created successfully
     */
    public boolean createWinPattern(int startRow, int startCol, Player player, 
                                   int rowDelta, int colDelta) {
        if (player == Player.NONE) {
            return false;
        }

        for (int i = 0; i < Board.WIN_CONDITION; i++) {
            int row = startRow + (i * rowDelta);
            int col = startCol + (i * colDelta);
            
            if (!board.isValidPosition(row, col)) {
                logger.warn("Win pattern extends beyond board boundaries");
                return false;
            }
            
            board.setCell(row, col, player);
        }
        
        logger.info("Win pattern created for {} starting at ({}, {})", 
            player, startRow, startCol);
        return true;
    }

    /**
     * Validates if the current board configuration is valid for starting a game.
     * Checks that the difference in stone counts between players is at most 1.
     * 
     * @return true if the board is valid for gameplay
     */
    public boolean isValidConfiguration() {
        int humanCount = 0;
        int computerCount = 0;

        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                Player cell = board.getCell(i, j);
                if (cell == Player.HUMAN) {
                    humanCount++;
                } else if (cell == Player.COMPUTER) {
                    computerCount++;
                }
            }
        }

        int difference = Math.abs(humanCount - computerCount);
        boolean isValid = difference <= 1;
        
        if (!isValid) {
            logger.warn("Invalid board configuration: Human={}, Computer={}", 
                humanCount, computerCount);
        }
        
        return isValid;
    }

    /**
     * Creates a copy of the current board.
     * 
     * @return A new Board instance with the same configuration
     */
    public Board copyBoard() {
        return board.copy();
    }

    /**
     * Gets a stone count summary for the current board.
     * 
     * @return Array with [humanCount, computerCount, emptyCount]
     */
    public int[] getStoneCounts() {
        int humanCount = 0;
        int computerCount = 0;
        int emptyCount = 0;

        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                Player cell = board.getCell(i, j);
                switch (cell) {
                    case HUMAN:
                        humanCount++;
                        break;
                    case COMPUTER:
                        computerCount++;
                        break;
                    case NONE:
                        emptyCount++;
                        break;
                }
            }
        }

        return new int[]{humanCount, computerCount, emptyCount};
    }
}
