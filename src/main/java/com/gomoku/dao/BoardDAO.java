package com.gomoku.dao;

import com.gomoku.model.Board;
import com.gomoku.model.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for managing board persistence in the database.
 * Handles saving, loading, and deleting board configurations.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
public class BoardDAO {
    private static final Logger logger = LoggerFactory.getLogger(BoardDAO.class);
    
    private final DatabaseManager dbManager;

    /**
     * Creates a new BoardDAO with the default DatabaseManager instance.
     */
    public BoardDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    /**
     * Creates a new BoardDAO with a specific DatabaseManager instance.
     * 
     * @param dbManager The database manager to use
     */
    public BoardDAO(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Saves a board to the database with the specified name.
     * If a board with the same name exists, it will be updated.
     * 
     * @param name The unique name for the board
     * @param board The board to save
     * @return The ID of the saved board
     * @throws SQLException if a database error occurs
     */
    public long saveBoard(String name, Board board) throws SQLException {
        logger.info("Saving board: {}", name);
        
        String boardState = serializeBoard(board);
        
        // Check if board already exists
        Long existingId = getBoardIdByName(name);
        
        if (existingId != null) {
            // Update existing board
            String updateSql = "UPDATE boards SET rows = ?, columns = ?, board_state = ?, " +
                             "updated_at = CURRENT_TIMESTAMP WHERE id = ?";
            
            try (Connection conn = dbManager.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                
                pstmt.setInt(1, board.getRows());
                pstmt.setInt(2, board.getColumns());
                pstmt.setString(3, boardState);
                pstmt.setLong(4, existingId);
                
                pstmt.executeUpdate();
                logger.info("Board updated: {} (ID: {})", name, existingId);
                return existingId;
            }
        } else {
            // Insert new board
            String insertSql = "INSERT INTO boards (name, rows, columns, board_state) VALUES (?, ?, ?, ?)";
            
            try (Connection conn = dbManager.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                
                pstmt.setString(1, name);
                pstmt.setInt(2, board.getRows());
                pstmt.setInt(3, board.getColumns());
                pstmt.setString(4, boardState);
                
                pstmt.executeUpdate();
                
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        long id = rs.getLong(1);
                        logger.info("Board saved: {} (ID: {})", name, id);
                        return id;
                    }
                }
            }
        }
        
        throw new SQLException("Failed to save board: " + name);
    }

    /**
     * Loads a board from the database by its name.
     * 
     * @param name The name of the board to load
     * @return The loaded board, or null if not found
     * @throws SQLException if a database error occurs
     */
    public Board loadBoard(String name) throws SQLException {
        logger.info("Loading board: {}", name);
        
        String sql = "SELECT rows, columns, board_state FROM boards WHERE name = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int rows = rs.getInt("rows");
                    int columns = rs.getInt("columns");
                    String boardState = rs.getString("board_state");
                    
                    Board board = new Board(rows, columns);
                    deserializeBoard(board, boardState);
                    
                    logger.info("Board loaded: {}", name);
                    return board;
                }
            }
        }
        
        logger.warn("Board not found: {}", name);
        return null;
    }

    /**
     * Loads a board from the database by its ID.
     * 
     * @param id The ID of the board to load
     * @return The loaded board, or null if not found
     * @throws SQLException if a database error occurs
     */
    public Board loadBoardById(long id) throws SQLException {
        logger.info("Loading board by ID: {}", id);
        
        String sql = "SELECT rows, columns, board_state FROM boards WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setLong(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int rows = rs.getInt("rows");
                    int columns = rs.getInt("columns");
                    String boardState = rs.getString("board_state");
                    
                    Board board = new Board(rows, columns);
                    deserializeBoard(board, boardState);
                    
                    logger.info("Board loaded by ID: {}", id);
                    return board;
                }
            }
        }
        
        logger.warn("Board not found with ID: {}", id);
        return null;
    }

    /**
     * Deletes a board from the database by its name.
     * 
     * @param name The name of the board to delete
     * @return true if the board was deleted, false if it didn't exist
     * @throws SQLException if a database error occurs
     */
    public boolean deleteBoard(String name) throws SQLException {
        logger.info("Deleting board: {}", name);
        
        String sql = "DELETE FROM boards WHERE name = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("Board deleted: {}", name);
                return true;
            }
        }
        
        logger.warn("Board not found for deletion: {}", name);
        return false;
    }

    /**
     * Gets a list of all saved board names.
     * 
     * @return List of board names
     * @throws SQLException if a database error occurs
     */
    public List<String> listBoardNames() throws SQLException {
        logger.debug("Listing all board names");
        
        List<String> names = new ArrayList<>();
        String sql = "SELECT name FROM boards ORDER BY name";
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
        }
        
        logger.debug("Found {} boards", names.size());
        return names;
    }

    /**
     * Gets the ID of a board by its name.
     * 
     * @param name The board name
     * @return The board ID, or null if not found
     * @throws SQLException if a database error occurs
     */
    private Long getBoardIdByName(String name) throws SQLException {
        String sql = "SELECT id FROM boards WHERE name = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                }
            }
        }
        
        return null;
    }

    /**
     * Serializes a board to a string representation for database storage.
     * Format: Each cell is represented by a character (X, O, or .)
     * 
     * @param board The board to serialize
     * @return The serialized board state
     */
    private String serializeBoard(Board board) {
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                Player player = board.getCell(i, j);
                sb.append(player.toDisplayString());
            }
        }
        
        return sb.toString();
    }

    /**
     * Deserializes a board state string and populates the board.
     * 
     * @param board The board to populate
     * @param boardState The serialized board state
     */
    private void deserializeBoard(Board board, String boardState) {
        int index = 0;
        
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                if (index < boardState.length()) {
                    char ch = boardState.charAt(index++);
                    Player player = parsePlayer(ch);
                    board.setCell(i, j, player);
                }
            }
        }
    }

    /**
     * Parses a character to a Player enum value.
     * 
     * @param ch The character to parse
     * @return The corresponding Player
     */
    private Player parsePlayer(char ch) {
        switch (ch) {
            case 'X':
                return Player.HUMAN;
            case 'O':
                return Player.COMPUTER;
            default:
                return Player.NONE;
        }
    }

    /**
     * Checks if a board with the given name exists.
     * 
     * @param name The board name to check
     * @return true if the board exists, false otherwise
     * @throws SQLException if a database error occurs
     */
    public boolean boardExists(String name) throws SQLException {
        return getBoardIdByName(name) != null;
    }
}
