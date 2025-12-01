package com.gomoku.service;

import com.gomoku.model.Board;
import com.gomoku.model.Move;
import com.gomoku.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for the AIService class.
 * Tests the AI's move selection logic and random behavior.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
class AIServiceTest {

    private AIService aiService;
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
        aiService = new AIService();
    }

    @Test
    @DisplayName("Test AI initialization")
    void testInitialization() {
        assertNotNull(aiService);
    }

    @Test
    @DisplayName("Test AI selects a move on empty board")
    void testSelectMoveOnEmptyBoard() {
        Move move = aiService.selectMove(board);
        
        assertNotNull(move);
        assertTrue(board.isValidPosition(move.getRow(), move.getColumn()));
        assertEquals(Player.COMPUTER, move.getPlayer());
    }

    @Test
    @DisplayName("Test AI selects a valid empty position")
    void testSelectValidEmptyPosition() {
        // Fill most of the board
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns() - 1; j++) {
                board.setCell(i, j, Player.HUMAN);
            }
        }
        
        Move move = aiService.selectMove(board);
        
        assertNotNull(move);
        assertTrue(board.isEmpty(move.getRow(), move.getColumn()));
        assertEquals(Player.COMPUTER, move.getPlayer());
    }

    @Test
    @DisplayName("Test AI returns null when board is full")
    void testSelectMoveOnFullBoard() {
        // Fill entire board
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                board.setCell(i, j, Player.HUMAN);
            }
        }
        
        Move move = aiService.selectMove(board);
        
        assertNull(move);
    }

    @Test
    @DisplayName("Test AI returns null when board is null")
    void testSelectMoveOnNullBoard() {
        Move move = aiService.selectMove(null);
        
        assertNull(move);
    }

    @Test
    @DisplayName("Test AI with seeded random for predictability")
    void testSelectMoveWithSeed() {
        AIService seededAI = new AIService(42);
        
        Move move1 = seededAI.selectMove(board);
        
        // Create new AI with same seed
        AIService seededAI2 = new AIService(42);
        Board board2 = new Board();
        
        Move move2 = seededAI2.selectMove(board2);
        
        // Should select same position with same seed
        assertEquals(move1.getRow(), move2.getRow());
        assertEquals(move1.getColumn(), move2.getColumn());
    }

    @Test
    @DisplayName("Test generateMove returns a valid move")
    void testGenerateMove() {
        Move move = aiService.generateMove(board);
        
        assertNotNull(move);
        assertTrue(board.isValidPosition(move.getRow(), move.getColumn()));
        assertEquals(Player.COMPUTER, move.getPlayer());
    }

    @Test
    @DisplayName("Test hasAvailableMoves returns true on empty board")
    void testHasAvailableMovesEmptyBoard() {
        assertTrue(aiService.hasAvailableMoves(board));
    }

    @Test
    @DisplayName("Test hasAvailableMoves returns false on full board")
    void testHasAvailableMovesFullBoard() {
        // Fill entire board
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                board.setCell(i, j, Player.HUMAN);
            }
        }
        
        assertFalse(aiService.hasAvailableMoves(board));
    }

    @Test
    @DisplayName("Test hasAvailableMoves returns false for null board")
    void testHasAvailableMovesNullBoard() {
        assertFalse(aiService.hasAvailableMoves(null));
    }

    @Test
    @DisplayName("Test AI selects different moves over multiple calls")
    void testRandomnessOfMoveSelection() {
        boolean foundDifferent = false;
        Move firstMove = aiService.selectMove(board);
        
        // Try multiple times to get a different move
        for (int i = 0; i < 50; i++) {
            Board testBoard = new Board();
            Move move = aiService.selectMove(testBoard);
            
            if (move.getRow() != firstMove.getRow() || 
                move.getColumn() != firstMove.getColumn()) {
                foundDifferent = true;
                break;
            }
        }
        
        assertTrue(foundDifferent, "AI should select different positions randomly");
    }

    @Test
    @DisplayName("Test AI selects last remaining position")
    void testSelectLastRemainingPosition() {
        // Fill all but one position
        int lastRow = 7;
        int lastCol = 7;
        
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                if (i != lastRow || j != lastCol) {
                    board.setCell(i, j, Player.HUMAN);
                }
            }
        }
        
        Move move = aiService.selectMove(board);
        
        assertNotNull(move);
        assertEquals(lastRow, move.getRow());
        assertEquals(lastCol, move.getColumn());
        assertEquals(Player.COMPUTER, move.getPlayer());
    }

    @Test
    @DisplayName("Test AI handles partially filled board")
    void testSelectMoveOnPartiallyFilledBoard() {
        // Fill some positions
        board.setCell(5, 5, Player.HUMAN);
        board.setCell(5, 6, Player.COMPUTER);
        board.setCell(6, 5, Player.HUMAN);
        
        Move move = aiService.selectMove(board);
        
        assertNotNull(move);
        assertTrue(board.isEmpty(move.getRow(), move.getColumn()));
        assertEquals(Player.COMPUTER, move.getPlayer());
    }

    @Test
    @DisplayName("Test multiple consecutive AI moves")
    void testMultipleConsecutiveMoves() {
        Move move1 = aiService.selectMove(board);
        board.setCell(move1.getRow(), move1.getColumn(), Player.COMPUTER);
        
        Move move2 = aiService.selectMove(board);
        board.setCell(move2.getRow(), move2.getColumn(), Player.COMPUTER);
        
        Move move3 = aiService.selectMove(board);
        
        assertNotNull(move1);
        assertNotNull(move2);
        assertNotNull(move3);
        
        // Ensure all moves are at different positions
        assertFalse(move1.getRow() == move2.getRow() && move1.getColumn() == move2.getColumn());
        assertFalse(move2.getRow() == move3.getRow() && move2.getColumn() == move3.getColumn());
    }

    @Test
    @DisplayName("Test AI move selection on small board")
    void testSelectMoveOnSmallBoard() {
        Board smallBoard = new Board(5);
        
        Move move = aiService.selectMove(smallBoard);
        
        assertNotNull(move);
        assertTrue(smallBoard.isValidPosition(move.getRow(), move.getColumn()));
        assertEquals(Player.COMPUTER, move.getPlayer());
    }
}
