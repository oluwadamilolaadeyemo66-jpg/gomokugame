package com.gomoku.dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages database connections and schema initialization for SQLite.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
public class DatabaseManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    
    private static final String DB_URL = "jdbc:sqlite:gomoku.db";
    private static DatabaseManager instance;
    
    /**
     * Private constructor for singleton pattern.
     */
    private DatabaseManager() {
        initializeDatabase();
    }

    /**
     * Gets the singleton instance of DatabaseManager.
     * 
     * @return The DatabaseManager instance
     */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Gets a connection to the database.
     * 
     * @return A database connection
     * @throws SQLException if connection cannot be established
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    /**
     * Initializes the database schema if it doesn't exist.
     */
    private void initializeDatabase() {
        logger.info("Initializing database...");
        
        String createBoardsTable = "CREATE TABLE IF NOT EXISTS boards (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL UNIQUE, " +
            "rows INTEGER NOT NULL, " +
            "columns INTEGER NOT NULL, " +
            "board_state TEXT NOT NULL, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")";

        String createGamesTable = "CREATE TABLE IF NOT EXISTS games (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "board_id INTEGER, " +
            "game_state TEXT NOT NULL, " +
            "current_player TEXT NOT NULL, " +
            "move_history TEXT, " +
            "winner TEXT, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "completed_at TIMESTAMP, " +
            "FOREIGN KEY (board_id) REFERENCES boards(id)" +
            ")";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(createBoardsTable);
            stmt.execute(createGamesTable);
            
            logger.info("Database initialized successfully");
        } catch (SQLException e) {
            logger.error("Error initializing database", e);
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    /**
     * Closes all database resources and shuts down the database connection.
     */
    public void shutdown() {
        logger.info("Database manager shutdown");
    }

    /**
     * Creates an index on the boards table for faster name lookups.
     */
    public void createIndexes() {
        String createNameIndex = "CREATE INDEX IF NOT EXISTS idx_board_name ON boards(name)";
        String createGameStateIndex = "CREATE INDEX IF NOT EXISTS idx_game_state ON games(game_state)";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(createNameIndex);
            stmt.execute(createGameStateIndex);
            
            logger.info("Database indexes created");
        } catch (SQLException e) {
            logger.error("Error creating indexes", e);
        }
    }

    /**
     * Drops all tables (for testing purposes).
     * WARNING: This will delete all data!
     */
    public void dropAllTables() {
        logger.warn("Dropping all tables - THIS WILL DELETE ALL DATA!");
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute("DROP TABLE IF EXISTS games");
            stmt.execute("DROP TABLE IF EXISTS boards");
            
            logger.info("All tables dropped");
        } catch (SQLException e) {
            logger.error("Error dropping tables", e);
        }
    }
}
