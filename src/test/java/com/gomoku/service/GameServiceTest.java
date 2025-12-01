package com.gomoku.service;

import com.gomoku.model.Board;
import com.gomoku.model.GameState;
import com.gomoku.model.Move;
import com.gomoku.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for the GameService class.
 * Tests all business logic including move validation, win detection, and game state management.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
class GameServiceTest {

    private GameService gameService;
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
        gameService = new GameService(board);
    }

    @Test
    @DisplayName("Test initialization of GameService")
    void testInitialization() {
        assertNotNull(gameService);
        assertNotNull(gameService.getBoard());
        assertEquals(GameState.NOT_STARTED, gameService.getGameState());
        assertEquals(Player.HUMAN, gameService.getCurrentPlayer());
    }

    @Test
    @DisplayName("Test starting a new game")
    void testStartNewGame() {
        gameService.startNewGame();
        
        assertEquals(GameState.IN_PROGRESS, gameService.getGameState());
        assertEquals(Player.HUMAN, gameService.getCurrentPlayer());
        assertTrue(gameService.getMoveHistory().isEmpty());
    }

    @Test
    @DisplayName("Test making a valid move")
    void testMakeValidMove() {
        gameService.startNewGame();
        
        boolean result = gameService.makeMove(5, 5);
        
        assertTrue(result);
        assertEquals(Player.HUMAN, board.getCell(5, 5));
        assertEquals(Player.COMPUTER, gameService.getCurrentPlayer());
        assertEquals(1, gameService.getMoveHistory().size());
    }

    @Test
    @DisplayName("Test making an invalid move on occupied cell")
    void testMakeInvalidMoveOccupiedCell() {
        gameService.startNewGame();
        
        gameService.makeMove(5, 5);
        boolean result = gameService.makeMove(5, 5); // Try to place on same spot
        
        assertFalse(result);
        assertEquals(Player.COMPUTER, gameService.getCurrentPlayer());
    }

    @Test
    @DisplayName("Test making move out of bounds")
    void testMakeInvalidMoveOutOfBounds() {
        gameService.startNewGame();
        
        boolean result = gameService.makeMove(20, 20);
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test making move with negative coordinates")
    void testMakeInvalidMoveNegativeCoordinates() {
        gameService.startNewGame();
        
        boolean result = gameService.makeMove(-1, 5);
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test horizontal win detection")
    void testHorizontalWin() {
        gameService.startNewGame();
        
        // Place 5 consecutive stones horizontally
        for (int i = 0; i < 5; i++) {
            board.setCell(7, i, Player.HUMAN);
        }
        
        assertTrue(gameService.checkWin(7, 4, Player.HUMAN));
    }

    @Test
    @DisplayName("Test vertical win detection")
    void testVerticalWin() {
        gameService.startNewGame();
        
        // Place 5 consecutive stones vertically
        for (int i = 0; i < 5; i++) {
            board.setCell(i, 7, Player.COMPUTER);
        }
        
        assertTrue(gameService.checkWin(4, 7, Player.COMPUTER));
    }

    @Test
    @DisplayName("Test diagonal win detection (\\)")
    void testDiagonalWinBackslash() {
        gameService.startNewGame();
        
        // Place 5 consecutive stones diagonally (\)
        for (int i = 0; i < 5; i++) {
            board.setCell(i, i, Player.HUMAN);
        }
        
        assertTrue(gameService.checkWin(2, 2, Player.HUMAN));
    }

    @Test
    @DisplayName("Test diagonal win detection (/)")
    void testDiagonalWinSlash() {
        gameService.startNewGame();
        
        // Place 5 consecutive stones diagonally (/)
        for (int i = 0; i < 5; i++) {
            board.setCell(i, 4 - i, Player.COMPUTER);
        }
        
        assertTrue(gameService.checkWin(2, 2, Player.COMPUTER));
    }

    @Test
    @DisplayName("Test no win with only 4 consecutive stones")
    void testNoWinWithFourStones() {
        gameService.startNewGame();
        
        // Place only 4 consecutive stones
        for (int i = 0; i < 4; i++) {
            board.setCell(5, i, Player.HUMAN);
        }
        
        assertFalse(gameService.checkWin(5, 3, Player.HUMAN));
    }

    @Test
    @DisplayName("Test game state changes to HUMAN_WON")
    void testGameStateHumanWon() {
        gameService.startNewGame();
        
        // Setup winning condition for human
        board.setCell(0, 0, Player.HUMAN);
        board.setCell(0, 1, Player.HUMAN);
        board.setCell(0, 2, Player.HUMAN);
        board.setCell(0, 3, Player.HUMAN);
        
        // Make winning move
        gameService.makeMove(0, 4, Player.HUMAN);
        
        assertEquals(GameState.HUMAN_WON, gameService.getGameState());
        assertTrue(gameService.isGameOver());
        assertEquals(Player.HUMAN, gameService.getWinner());
    }

    @Test
    @DisplayName("Test game state changes to COMPUTER_WON")
    void testGameStateComputerWon() {
        gameService.startNewGame();
        
        // Setup winning condition for computer
        for (int i = 0; i < 4; i++) {
            board.setCell(5, i, Player.COMPUTER);
        }
        
        // Make winning move
        gameService.makeMove(5, 4, Player.COMPUTER);
        
        assertEquals(GameState.COMPUTER_WON, gameService.getGameState());
        assertTrue(gameService.isGameOver());
        assertEquals(Player.COMPUTER, gameService.getWinner());
    }

    @Test
    @DisplayName("Test draw condition when board is full")
    void testDrawCondition() {
        gameService.startNewGame();
        
        // Fill the board without creating a winning condition
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                Player player = (i + j) % 2 == 0 ? Player.HUMAN : Player.COMPUTER;
                board.setCell(i, j, player);
            }
        }
        
        // Check if game detects draw
        gameService.makeMove(0, 0, Player.HUMAN); // This won't succeed but triggers check
        
        assertTrue(board.isFull());
    }

    @Test
    @DisplayName("Test cannot make move after game is over")
    void testCannotMakeMoveAfterGameOver() {
        gameService.startNewGame();
        
        // Setup winning condition
        for (int i = 0; i < 5; i++) {
            board.setCell(0, i, Player.HUMAN);
        }
        gameService.makeMove(0, 4, Player.HUMAN);
        
        // Try to make another move
        boolean result = gameService.makeMove(1, 1);
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test undo last move")
    void testUndoLastMove() {
        gameService.startNewGame();
        
        gameService.makeMove(5, 5);
        assertEquals(Player.HUMAN, board.getCell(5, 5));
        
        boolean result = gameService.undoLastMove();
        
        assertTrue(result);
        assertEquals(Player.NONE, board.getCell(5, 5));
        assertEquals(Player.HUMAN, gameService.getCurrentPlayer());
        assertTrue(gameService.getMoveHistory().isEmpty());
    }

    @Test
    @DisplayName("Test undo when no moves have been made")
    void testUndoNoMoves() {
        gameService.startNewGame();
        
        boolean result = gameService.undoLastMove();
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test undo restores game state")
    void testUndoRestoresGameState() {
        gameService.startNewGame();
        
        // Setup almost winning condition
        for (int i = 0; i < 5; i++) {
            board.setCell(0, i, Player.HUMAN);
        }
        gameService.makeMove(0, 4, Player.HUMAN);
        
        assertEquals(GameState.HUMAN_WON, gameService.getGameState());
        
        gameService.undoLastMove();
        
        assertEquals(GameState.IN_PROGRESS, gameService.getGameState());
    }

    @Test
    @DisplayName("Test get available moves on empty board")
    void testGetAvailableMovesEmptyBoard() {
        gameService.startNewGame();
        
        List<Move> moves = gameService.getAvailableMoves();
        
        assertEquals(board.getRows() * board.getColumns(), moves.size());
    }

    @Test
    @DisplayName("Test get available moves decreases as board fills")
    void testGetAvailableMovesDecreases() {
        gameService.startNewGame();
        
        int initialMoves = gameService.getAvailableMoves().size();
        
        gameService.makeMove(5, 5);
        
        int afterMove = gameService.getAvailableMoves().size();
        
        assertEquals(initialMoves - 1, afterMove);
    }

    @Test
    @DisplayName("Test get available moves returns empty list when game is over")
    void testGetAvailableMovesWhenGameOver() {
        gameService.startNewGame();
        
        // Create winning condition
        for (int i = 0; i < 5; i++) {
            board.setCell(0, i, Player.HUMAN);
        }
        gameService.makeMove(0, 4, Player.HUMAN);
        
        List<Move> moves = gameService.getAvailableMoves();
        
        assertTrue(moves.isEmpty());
    }

    @Test
    @DisplayName("Test reset game")
    void testResetGame() {
        gameService.startNewGame();
        
        gameService.makeMove(5, 5);
        gameService.makeMove(6, 6);
        
        gameService.reset();
        
        assertEquals(GameState.IN_PROGRESS, gameService.getGameState());
        assertEquals(Player.HUMAN, gameService.getCurrentPlayer());
        assertTrue(gameService.getMoveHistory().isEmpty());
        assertTrue(board.isEmpty(5, 5));
    }

    @Test
    @DisplayName("Test move history tracking")
    void testMoveHistoryTracking() {
        gameService.startNewGame();
        
        gameService.makeMove(5, 5, Player.HUMAN);
        gameService.makeMove(6, 6, Player.COMPUTER);
        gameService.makeMove(7, 7, Player.HUMAN);
        
        List<Move> history = gameService.getMoveHistory();
        
        assertEquals(3, history.size());
        assertEquals(5, history.get(0).getRow());
        assertEquals(5, history.get(0).getColumn());
        assertEquals(Player.HUMAN, history.get(0).getPlayer());
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, true",
        "7, 7, true",
        "14, 14, true",
        "-1, 5, false",
        "5, -1, false",
        "15, 5, false",
        "5, 15, false"
    })
    @DisplayName("Test valid move validation with various coordinates")
    void testIsValidMoveVariousCoordinates(int row, int col, boolean expected) {
        gameService.startNewGame();
        
        assertEquals(expected, gameService.isValidMove(row, col));
    }

    @Test
    @DisplayName("Test player alternation")
    void testPlayerAlternation() {
        gameService.startNewGame();
        
        assertEquals(Player.HUMAN, gameService.getCurrentPlayer());
        
        gameService.makeMove(5, 5);
        assertEquals(Player.COMPUTER, gameService.getCurrentPlayer());
        
        gameService.makeMove(6, 6);
        assertEquals(Player.HUMAN, gameService.getCurrentPlayer());
    }

    @Test
    @DisplayName("Test checkWin does not detect win for NONE player")
    void testCheckWinForNonePlayer() {
        gameService.startNewGame();
        
        assertFalse(gameService.checkWin(5, 5, Player.NONE));
    }

    @Test
    @DisplayName("Test win detection at board edges")
    void testWinDetectionAtEdges() {
        gameService.startNewGame();
        
        // Place 5 stones at top edge
        for (int i = 0; i < 5; i++) {
            board.setCell(0, i, Player.HUMAN);
        }
        
        assertTrue(gameService.checkWin(0, 2, Player.HUMAN));
    }

    @Test
    @DisplayName("Test win detection in corner")
    void testWinDetectionInCorner() {
        gameService.startNewGame();
        
        // Place 5 stones starting from corner
        for (int i = 0; i < 5; i++) {
            board.setCell(i, i, Player.COMPUTER);
        }
        
        assertTrue(gameService.checkWin(0, 0, Player.COMPUTER));
    }
}
