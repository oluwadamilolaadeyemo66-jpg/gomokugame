package com.gomoku.dao;

import com.gomoku.model.Board;
import com.gomoku.model.Player;
import org.junit.jupiter.api.*;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for the BoardDAO class.
 * Tests database operations for board persistence.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BoardDAOTest {

    private static BoardDAO boardDAO;
    private static DatabaseManager dbManager;

    @BeforeAll
    static void setUpClass() {
        dbManager = DatabaseManager.getInstance();
        boardDAO = new BoardDAO(dbManager);
    }

    @BeforeEach
    void setUp() throws SQLException {
        // Clean up before each test
        List<String> boardNames = boardDAO.listBoardNames();
        for (String name : boardNames) {
            boardDAO.deleteBoard(name);
        }
    }

    @Test
    @Order(1)
    @DisplayName("Test saving a new board")
    void testSaveNewBoard() throws SQLException {
        Board board = new Board();
        board.setCell(5, 5, Player.HUMAN);
        board.setCell(6, 6, Player.COMPUTER);
        
        long id = boardDAO.saveBoard("test-board", board);
        
        assertTrue(id > 0);
    }

    @Test
    @Order(2)
    @DisplayName("Test loading a saved board")
    void testLoadSavedBoard() throws SQLException {
        Board originalBoard = new Board();
        originalBoard.setCell(5, 5, Player.HUMAN);
        originalBoard.setCell(6, 6, Player.COMPUTER);
        originalBoard.setCell(7, 7, Player.HUMAN);
        
        boardDAO.saveBoard("test-load", originalBoard);
        
        Board loadedBoard = boardDAO.loadBoard("test-load");
        
        assertNotNull(loadedBoard);
        assertEquals(Player.HUMAN, loadedBoard.getCell(5, 5));
        assertEquals(Player.COMPUTER, loadedBoard.getCell(6, 6));
        assertEquals(Player.HUMAN, loadedBoard.getCell(7, 7));
        assertEquals(Player.NONE, loadedBoard.getCell(0, 0));
    }

    @Test
    @Order(3)
    @DisplayName("Test loading non-existent board returns null")
    void testLoadNonExistentBoard() throws SQLException {
        Board board = boardDAO.loadBoard("non-existent");
        
        assertNull(board);
    }

    @Test
    @Order(4)
    @DisplayName("Test updating an existing board")
    void testUpdateExistingBoard() throws SQLException {
        Board board1 = new Board();
        board1.setCell(5, 5, Player.HUMAN);
        
        boardDAO.saveBoard("test-update", board1);
        
        // Update the same board
        Board board2 = new Board();
        board2.setCell(7, 7, Player.COMPUTER);
        
        long id = boardDAO.saveBoard("test-update", board2);
        
        assertTrue(id > 0);
        
        Board loadedBoard = boardDAO.loadBoard("test-update");
        assertEquals(Player.NONE, loadedBoard.getCell(5, 5));
        assertEquals(Player.COMPUTER, loadedBoard.getCell(7, 7));
    }

    @Test
    @Order(5)
    @DisplayName("Test deleting a board")
    void testDeleteBoard() throws SQLException {
        Board board = new Board();
        boardDAO.saveBoard("test-delete", board);
        
        boolean result = boardDAO.deleteBoard("test-delete");
        
        assertTrue(result);
        assertNull(boardDAO.loadBoard("test-delete"));
    }

    @Test
    @Order(6)
    @DisplayName("Test deleting non-existent board returns false")
    void testDeleteNonExistentBoard() throws SQLException {
        boolean result = boardDAO.deleteBoard("non-existent");
        
        assertFalse(result);
    }

    @Test
    @Order(7)
    @DisplayName("Test listing board names")
    void testListBoardNames() throws SQLException {
        boardDAO.saveBoard("board1", new Board());
        boardDAO.saveBoard("board2", new Board());
        boardDAO.saveBoard("board3", new Board());
        
        List<String> names = boardDAO.listBoardNames();
        
        assertEquals(3, names.size());
        assertTrue(names.contains("board1"));
        assertTrue(names.contains("board2"));
        assertTrue(names.contains("board3"));
    }

    @Test
    @Order(8)
    @DisplayName("Test listing board names when empty")
    void testListBoardNamesEmpty() throws SQLException {
        List<String> names = boardDAO.listBoardNames();
        
        assertTrue(names.isEmpty());
    }

    @Test
    @Order(9)
    @DisplayName("Test board exists")
    void testBoardExists() throws SQLException {
        boardDAO.saveBoard("exists-test", new Board());
        
        assertTrue(boardDAO.boardExists("exists-test"));
        assertFalse(boardDAO.boardExists("does-not-exist"));
    }

    @Test
    @Order(10)
    @DisplayName("Test saving and loading board with complex pattern")
    void testComplexBoardPattern() throws SQLException {
        Board originalBoard = new Board();
        
        // Create a complex pattern
        for (int i = 0; i < 5; i++) {
            originalBoard.setCell(i, i, Player.HUMAN);
            originalBoard.setCell(i, 14 - i, Player.COMPUTER);
        }
        
        boardDAO.saveBoard("complex-pattern", originalBoard);
        Board loadedBoard = boardDAO.loadBoard("complex-pattern");
        
        assertNotNull(loadedBoard);
        for (int i = 0; i < 5; i++) {
            assertEquals(Player.HUMAN, loadedBoard.getCell(i, i));
            assertEquals(Player.COMPUTER, loadedBoard.getCell(i, 14 - i));
        }
    }

    @Test
    @Order(11)
    @DisplayName("Test saving board with special characters in name")
    void testSaveBoardWithSpecialName() throws SQLException {
        Board board = new Board();
        String specialName = "test-board_123";
        
        long id = boardDAO.saveBoard(specialName, board);
        
        assertTrue(id > 0);
        assertNotNull(boardDAO.loadBoard(specialName));
    }

    @Test
    @Order(12)
    @DisplayName("Test loading board by ID")
    void testLoadBoardById() throws SQLException {
        Board board = new Board();
        board.setCell(5, 5, Player.HUMAN);
        
        long id = boardDAO.saveBoard("id-test", board);
        
        Board loadedBoard = boardDAO.loadBoardById(id);
        
        assertNotNull(loadedBoard);
        assertEquals(Player.HUMAN, loadedBoard.getCell(5, 5));
    }

    @Test
    @Order(13)
    @DisplayName("Test loading board by non-existent ID returns null")
    void testLoadBoardByNonExistentId() throws SQLException {
        Board board = boardDAO.loadBoardById(99999);
        
        assertNull(board);
    }

    @Test
    @Order(14)
    @DisplayName("Test saving empty board")
    void testSaveEmptyBoard() throws SQLException {
        Board board = new Board();
        
        long id = boardDAO.saveBoard("empty-board", board);
        
        assertTrue(id > 0);
        
        Board loadedBoard = boardDAO.loadBoard("empty-board");
        assertNotNull(loadedBoard);
        
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                assertEquals(Player.NONE, loadedBoard.getCell(i, j));
            }
        }
    }

    @Test
    @Order(15)
    @DisplayName("Test saving full board")
    void testSaveFullBoard() throws SQLException {
        Board board = new Board();
        
        // Fill entire board alternating players
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                Player player = (i + j) % 2 == 0 ? Player.HUMAN : Player.COMPUTER;
                board.setCell(i, j, player);
            }
        }
        
        boardDAO.saveBoard("full-board", board);
        Board loadedBoard = boardDAO.loadBoard("full-board");
        
        assertNotNull(loadedBoard);
        
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                Player expected = (i + j) % 2 == 0 ? Player.HUMAN : Player.COMPUTER;
                assertEquals(expected, loadedBoard.getCell(i, j));
            }
        }
    }

    @Test
    @Order(16)
    @DisplayName("Test saving multiple different boards")
    void testSaveMultipleBoards() throws SQLException {
        Board board1 = new Board();
        board1.setCell(0, 0, Player.HUMAN);
        
        Board board2 = new Board();
        board2.setCell(5, 5, Player.COMPUTER);
        
        Board board3 = new Board();
        board3.setCell(10, 10, Player.HUMAN);
        
        boardDAO.saveBoard("multi-1", board1);
        boardDAO.saveBoard("multi-2", board2);
        boardDAO.saveBoard("multi-3", board3);
        
        Board loaded1 = boardDAO.loadBoard("multi-1");
        Board loaded2 = boardDAO.loadBoard("multi-2");
        Board loaded3 = boardDAO.loadBoard("multi-3");
        
        assertEquals(Player.HUMAN, loaded1.getCell(0, 0));
        assertEquals(Player.COMPUTER, loaded2.getCell(5, 5));
        assertEquals(Player.HUMAN, loaded3.getCell(10, 10));
    }

    @Test
    @Order(17)
    @DisplayName("Test board dimensions are preserved")
    void testBoardDimensionsPreserved() throws SQLException {
        Board board = new Board(15, 15);
        
        boardDAO.saveBoard("dimensions-test", board);
        Board loadedBoard = boardDAO.loadBoard("dimensions-test");
        
        assertNotNull(loadedBoard);
        assertEquals(15, loadedBoard.getRows());
        assertEquals(15, loadedBoard.getColumns());
    }
}
