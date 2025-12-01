package com.gomoku;

import com.gomoku.dao.DatabaseManager;
import com.gomoku.ui.CommandLineInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main application class for the Gomoku game.
 * Entry point for the application.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
public class GomokuGameApplication {
    private static final Logger logger = LoggerFactory.getLogger(GomokuGameApplication.class);

    /**
     * Main method - starts the Gomoku game application.
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        logger.info("Starting Gomoku Game Application");
        
        // Initialize database
        DatabaseManager dbManager = DatabaseManager.getInstance();
        dbManager.createIndexes();
        
        // Start the command line interface
        CommandLineInterface cli = new CommandLineInterface();
        
        try {
            cli.start();
        } finally {
            cli.shutdown();
            dbManager.shutdown();
            logger.info("Gomoku Game Application stopped");
        }
    }
}
