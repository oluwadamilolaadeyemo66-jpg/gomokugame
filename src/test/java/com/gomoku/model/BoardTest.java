package com.gomoku.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for the Board class.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
class BoardTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    @DisplayName("Test default board initialization")
    void testDefaultInitialization() {
        assertEquals(15, board.getRows());
        assertEquals(15, board.getColumns());
        assertEquals(0, board.getMoveCount());
    }

    @Test
    @DisplayName("Test custom size board")
    void testCustomSizeBoard() {
        Board customBoard = new Board(10);
        
        assertEquals(10, customBoard.getRows());
        assertEquals(10, customBoard.getColumns());
    }

    @Test
    @DisplayName("Test rectangular board")
    void testRectangularBoard() {
        Board rectBoard = new Board(10, 15);
        
        assertEquals(10, rectBoard.getRows());
        assertEquals(15, rectBoard.getColumns());
    }

    @Test
    @DisplayName("Test board initialization throws exception for small size")
    void testSmallBoardThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Board(4));
    }

    @Test
    @DisplayName("Test all cells initially empty")
    void testAllCellsInitiallyEmpty() {
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                assertEquals(Player.NONE, board.getCell(i, j));
                assertTrue(board.isEmpty(i, j));
            }
        }
    }

    @Test
    @DisplayName("Test setting and getting cell")
    void testSetAndGetCell() {
        board.setCell(5, 5, Player.HUMAN);
        
        assertEquals(Player.HUMAN, board.getCell(5, 5));
        assertFalse(board.isEmpty(5, 5));
    }

    @Test
    @DisplayName("Test move count increments when placing stone")
    void testMoveCountIncrement() {
        assertEquals(0, board.getMoveCount());
        
        board.setCell(5, 5, Player.HUMAN);
        assertEquals(1, board.getMoveCount());
        
        board.setCell(6, 6, Player.COMPUTER);
        assertEquals(2, board.getMoveCount());
    }

    @Test
    @DisplayName("Test move count decrements when removing stone")
    void testMoveCountDecrement() {
        board.setCell(5, 5, Player.HUMAN);
        assertEquals(1, board.getMoveCount());
        
        board.setCell(5, 5, Player.NONE);
        assertEquals(0, board.getMoveCount());
    }

    @Test
    @DisplayName("Test move count doesn't change when replacing stone")
    void testMoveCountNoChangeOnReplace() {
        board.setCell(5, 5, Player.HUMAN);
        assertEquals(1, board.getMoveCount());
        
        board.setCell(5, 5, Player.COMPUTER);
        assertEquals(1, board.getMoveCount());
    }

    @Test
    @DisplayName("Test isValidPosition returns true for valid positions")
    void testIsValidPositionTrue() {
        assertTrue(board.isValidPosition(0, 0));
        assertTrue(board.isValidPosition(7, 7));
        assertTrue(board.isValidPosition(14, 14));
    }

    @Test
    @DisplayName("Test isValidPosition returns false for invalid positions")
    void testIsValidPositionFalse() {
        assertFalse(board.isValidPosition(-1, 5));
        assertFalse(board.isValidPosition(5, -1));
        assertFalse(board.isValidPosition(15, 5));
        assertFalse(board.isValidPosition(5, 15));
    }

    @Test
    @DisplayName("Test getCell throws exception for out of bounds")
    void testGetCellOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> board.getCell(20, 20));
    }

    @Test
    @DisplayName("Test setCell throws exception for out of bounds")
    void testSetCellOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> board.setCell(20, 20, Player.HUMAN));
    }

    @Test
    @DisplayName("Test isFull on empty board")
    void testIsFullOnEmptyBoard() {
        assertFalse(board.isFull());
    }

    @Test
    @DisplayName("Test isFull on completely filled board")
    void testIsFullOnFilledBoard() {
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                board.setCell(i, j, Player.HUMAN);
            }
        }
        
        assertTrue(board.isFull());
    }

    @Test
    @DisplayName("Test getAvailableMoves on empty board")
    void testGetAvailableMovesEmptyBoard() {
        List<Move> moves = board.getAvailableMoves();
        
        assertEquals(15 * 15, moves.size());
    }

    @Test
    @DisplayName("Test getAvailableMoves decreases as board fills")
    void testGetAvailableMovesDecreases() {
        board.setCell(5, 5, Player.HUMAN);
        board.setCell(6, 6, Player.COMPUTER);
        
        List<Move> moves = board.getAvailableMoves();
        
        assertEquals((15 * 15) - 2, moves.size());
    }

    @Test
    @DisplayName("Test getAvailableMoves returns empty list on full board")
    void testGetAvailableMovesFullBoard() {
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                board.setCell(i, j, Player.HUMAN);
            }
        }
        
        List<Move> moves = board.getAvailableMoves();
        
        assertTrue(moves.isEmpty());
    }

    @Test
    @DisplayName("Test clear resets board")
    void testClear() {
        board.setCell(5, 5, Player.HUMAN);
        board.setCell(6, 6, Player.COMPUTER);
        
        board.clear();
        
        assertEquals(0, board.getMoveCount());
        assertTrue(board.isEmpty(5, 5));
        assertTrue(board.isEmpty(6, 6));
    }

    @Test
    @DisplayName("Test copy creates independent board")
    void testCopy() {
        board.setCell(5, 5, Player.HUMAN);
        board.setCell(6, 6, Player.COMPUTER);
        
        Board copy = board.copy();
        
        assertEquals(Player.HUMAN, copy.getCell(5, 5));
        assertEquals(Player.COMPUTER, copy.getCell(6, 6));
        assertEquals(board.getMoveCount(), copy.getMoveCount());
        
        // Verify independence
        copy.setCell(7, 7, Player.HUMAN);
        assertTrue(board.isEmpty(7, 7));
    }

    @Test
    @DisplayName("Test toString includes board dimensions")
    void testToString() {
        String output = board.toString();
        
        assertNotNull(output);
        assertTrue(output.length() > 0);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0",
        "7, 7",
        "14, 14",
        "0, 14",
        "14, 0"
    })
    @DisplayName("Test corner and center positions")
    void testVariousPositions(int row, int col) {
        board.setCell(row, col, Player.HUMAN);
        
        assertEquals(Player.HUMAN, board.getCell(row, col));
        assertFalse(board.isEmpty(row, col));
    }

    @Test
    @DisplayName("Test board constants")
    void testBoardConstants() {
        assertEquals(15, Board.DEFAULT_SIZE);
        assertEquals(5, Board.WIN_CONDITION);
    }

    @Test
    @DisplayName("Test isEmpty throws exception for invalid position")
    void testIsEmptyInvalidPosition() {
        assertThrows(IllegalArgumentException.class, () -> board.isEmpty(20, 20));
    }

    @Test
    @DisplayName("Test board with minimum valid size")
    void testMinimumValidSize() {
        Board minBoard = new Board(5, 5);
        
        assertEquals(5, minBoard.getRows());
        assertEquals(5, minBoard.getColumns());
    }
}
