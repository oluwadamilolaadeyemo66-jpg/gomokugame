package com.gomoku.service;

import com.gomoku.model.Board;
import com.gomoku.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for the BoardEditorService class.
 * Tests board editing functionality including placing, removing, and validating stones.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
class BoardEditorServiceTest {

    private BoardEditorService editorService;
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
        editorService = new BoardEditorService(board);
    }

    @Test
    @DisplayName("Test initialization of BoardEditorService")
    void testInitialization() {
        assertNotNull(editorService);
        assertNotNull(editorService.getBoard());
    }

    @Test
    @DisplayName("Test placing a human stone")
    void testPlaceHumanStone() {
        boolean result = editorService.placeStone(5, 5, Player.HUMAN);
        
        assertTrue(result);
        assertEquals(Player.HUMAN, board.getCell(5, 5));
    }

    @Test
    @DisplayName("Test placing a computer stone")
    void testPlaceComputerStone() {
        boolean result = editorService.placeStone(7, 7, Player.COMPUTER);
        
        assertTrue(result);
        assertEquals(Player.COMPUTER, board.getCell(7, 7));
    }

    @Test
    @DisplayName("Test cannot place NONE stone")
    void testCannotPlaceNoneStone() {
        boolean result = editorService.placeStone(5, 5, Player.NONE);
        
        assertFalse(result);
        assertEquals(Player.NONE, board.getCell(5, 5));
    }

    @Test
    @DisplayName("Test placing stone out of bounds")
    void testPlaceStoneOutOfBounds() {
        boolean result = editorService.placeStone(20, 20, Player.HUMAN);
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test placing stone with negative coordinates")
    void testPlaceStoneNegativeCoordinates() {
        boolean result = editorService.placeStone(-1, 5, Player.HUMAN);
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test replacing an existing stone")
    void testReplaceExistingStone() {
        editorService.placeStone(5, 5, Player.HUMAN);
        editorService.placeStone(5, 5, Player.COMPUTER);
        
        assertEquals(Player.COMPUTER, board.getCell(5, 5));
    }

    @Test
    @DisplayName("Test removing a stone")
    void testRemoveStone() {
        editorService.placeStone(5, 5, Player.HUMAN);
        boolean result = editorService.removeStone(5, 5);
        
        assertTrue(result);
        assertEquals(Player.NONE, board.getCell(5, 5));
    }

    @Test
    @DisplayName("Test removing stone from empty cell")
    void testRemoveStoneFromEmptyCell() {
        boolean result = editorService.removeStone(5, 5);
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test removing stone out of bounds")
    void testRemoveStoneOutOfBounds() {
        boolean result = editorService.removeStone(20, 20);
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test toggle stone on empty cell places stone")
    void testToggleStoneOnEmptyCell() {
        boolean result = editorService.toggleStone(5, 5, Player.HUMAN);
        
        assertTrue(result);
        assertEquals(Player.HUMAN, board.getCell(5, 5));
    }

    @Test
    @DisplayName("Test toggle stone on occupied cell removes stone")
    void testToggleStoneOnOccupiedCell() {
        editorService.placeStone(5, 5, Player.HUMAN);
        boolean result = editorService.toggleStone(5, 5, Player.COMPUTER);
        
        assertTrue(result);
        assertEquals(Player.NONE, board.getCell(5, 5));
    }

    @Test
    @DisplayName("Test clear board")
    void testClearBoard() {
        editorService.placeStone(5, 5, Player.HUMAN);
        editorService.placeStone(6, 6, Player.COMPUTER);
        editorService.placeStone(7, 7, Player.HUMAN);
        
        editorService.clearBoard();
        
        assertTrue(board.isEmpty(5, 5));
        assertTrue(board.isEmpty(6, 6));
        assertTrue(board.isEmpty(7, 7));
        assertEquals(0, board.getMoveCount());
    }

    @Test
    @DisplayName("Test fill row with human stones")
    void testFillRowHuman() {
        boolean result = editorService.fillRow(5, Player.HUMAN);
        
        assertTrue(result);
        for (int col = 0; col < board.getColumns(); col++) {
            assertEquals(Player.HUMAN, board.getCell(5, col));
        }
    }

    @Test
    @DisplayName("Test fill row with computer stones")
    void testFillRowComputer() {
        boolean result = editorService.fillRow(7, Player.COMPUTER);
        
        assertTrue(result);
        for (int col = 0; col < board.getColumns(); col++) {
            assertEquals(Player.COMPUTER, board.getCell(7, col));
        }
    }

    @Test
    @DisplayName("Test fill row with invalid row index")
    void testFillRowInvalidIndex() {
        boolean result = editorService.fillRow(20, Player.HUMAN);
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test fill row with NONE player")
    void testFillRowWithNone() {
        boolean result = editorService.fillRow(5, Player.NONE);
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test fill column with human stones")
    void testFillColumnHuman() {
        boolean result = editorService.fillColumn(5, Player.HUMAN);
        
        assertTrue(result);
        for (int row = 0; row < board.getRows(); row++) {
            assertEquals(Player.HUMAN, board.getCell(row, 5));
        }
    }

    @Test
    @DisplayName("Test fill column with computer stones")
    void testFillColumnComputer() {
        boolean result = editorService.fillColumn(7, Player.COMPUTER);
        
        assertTrue(result);
        for (int row = 0; row < board.getRows(); row++) {
            assertEquals(Player.COMPUTER, board.getCell(row, 7));
        }
    }

    @Test
    @DisplayName("Test fill column with invalid column index")
    void testFillColumnInvalidIndex() {
        boolean result = editorService.fillColumn(20, Player.HUMAN);
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test fill column with NONE player")
    void testFillColumnWithNone() {
        boolean result = editorService.fillColumn(5, Player.NONE);
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test create horizontal win pattern")
    void testCreateHorizontalWinPattern() {
        boolean result = editorService.createWinPattern(5, 5, Player.HUMAN, 0, 1);
        
        assertTrue(result);
        for (int i = 0; i < 5; i++) {
            assertEquals(Player.HUMAN, board.getCell(5, 5 + i));
        }
    }

    @Test
    @DisplayName("Test create vertical win pattern")
    void testCreateVerticalWinPattern() {
        boolean result = editorService.createWinPattern(5, 5, Player.COMPUTER, 1, 0);
        
        assertTrue(result);
        for (int i = 0; i < 5; i++) {
            assertEquals(Player.COMPUTER, board.getCell(5 + i, 5));
        }
    }

    @Test
    @DisplayName("Test create diagonal win pattern")
    void testCreateDiagonalWinPattern() {
        boolean result = editorService.createWinPattern(5, 5, Player.HUMAN, 1, 1);
        
        assertTrue(result);
        for (int i = 0; i < 5; i++) {
            assertEquals(Player.HUMAN, board.getCell(5 + i, 5 + i));
        }
    }

    @Test
    @DisplayName("Test create win pattern that extends beyond board")
    void testCreateWinPatternBeyondBoard() {
        boolean result = editorService.createWinPattern(12, 12, Player.HUMAN, 1, 1);
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test create win pattern with NONE player")
    void testCreateWinPatternWithNone() {
        boolean result = editorService.createWinPattern(5, 5, Player.NONE, 0, 1);
        
        assertFalse(result);
    }

    @Test
    @DisplayName("Test valid configuration with equal stones")
    void testValidConfigurationEqual() {
        editorService.placeStone(0, 0, Player.HUMAN);
        editorService.placeStone(0, 1, Player.COMPUTER);
        
        assertTrue(editorService.isValidConfiguration());
    }

    @Test
    @DisplayName("Test valid configuration with one more human stone")
    void testValidConfigurationOneMoreHuman() {
        editorService.placeStone(0, 0, Player.HUMAN);
        editorService.placeStone(0, 1, Player.HUMAN);
        editorService.placeStone(0, 2, Player.COMPUTER);
        
        assertTrue(editorService.isValidConfiguration());
    }

    @Test
    @DisplayName("Test invalid configuration with too many stones")
    void testInvalidConfigurationTooManyStones() {
        editorService.placeStone(0, 0, Player.HUMAN);
        editorService.placeStone(0, 1, Player.HUMAN);
        editorService.placeStone(0, 2, Player.HUMAN);
        editorService.placeStone(0, 3, Player.COMPUTER);
        
        assertFalse(editorService.isValidConfiguration());
    }

    @Test
    @DisplayName("Test valid configuration with empty board")
    void testValidConfigurationEmptyBoard() {
        assertTrue(editorService.isValidConfiguration());
    }

    @Test
    @DisplayName("Test copy board")
    void testCopyBoard() {
        editorService.placeStone(5, 5, Player.HUMAN);
        editorService.placeStone(6, 6, Player.COMPUTER);
        
        Board copy = editorService.copyBoard();
        
        assertEquals(Player.HUMAN, copy.getCell(5, 5));
        assertEquals(Player.COMPUTER, copy.getCell(6, 6));
        assertNotSame(board, copy);
    }

    @Test
    @DisplayName("Test get stone counts on empty board")
    void testGetStoneCountsEmptyBoard() {
        int[] counts = editorService.getStoneCounts();
        
        assertEquals(0, counts[0]); // Human
        assertEquals(0, counts[1]); // Computer
        assertEquals(board.getRows() * board.getColumns(), counts[2]); // Empty
    }

    @Test
    @DisplayName("Test get stone counts with mixed stones")
    void testGetStoneCountsMixedStones() {
        editorService.placeStone(0, 0, Player.HUMAN);
        editorService.placeStone(0, 1, Player.HUMAN);
        editorService.placeStone(0, 2, Player.COMPUTER);
        
        int[] counts = editorService.getStoneCounts();
        
        assertEquals(2, counts[0]); // Human
        assertEquals(1, counts[1]); // Computer
        assertEquals(board.getRows() * board.getColumns() - 3, counts[2]); // Empty
    }

    @Test
    @DisplayName("Test set board")
    void testSetBoard() {
        Board newBoard = new Board();
        newBoard.setCell(5, 5, Player.HUMAN);
        
        editorService.setBoard(newBoard);
        
        assertEquals(newBoard, editorService.getBoard());
        assertEquals(Player.HUMAN, editorService.getBoard().getCell(5, 5));
    }

    @Test
    @DisplayName("Test placing multiple stones at different positions")
    void testPlaceMultipleStones() {
        editorService.placeStone(0, 0, Player.HUMAN);
        editorService.placeStone(1, 1, Player.COMPUTER);
        editorService.placeStone(2, 2, Player.HUMAN);
        editorService.placeStone(3, 3, Player.COMPUTER);
        
        assertEquals(Player.HUMAN, board.getCell(0, 0));
        assertEquals(Player.COMPUTER, board.getCell(1, 1));
        assertEquals(Player.HUMAN, board.getCell(2, 2));
        assertEquals(Player.COMPUTER, board.getCell(3, 3));
    }
}
