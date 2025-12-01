package com.gomoku.service;

import com.gomoku.model.Board;
import com.gomoku.model.Move;
import com.gomoku.model.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Random;

/**
 * AI service for the computer opponent that selects moves randomly
 * from the available valid positions.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
public class AIService {
    private static final Logger logger = LoggerFactory.getLogger(AIService.class);
    
    private final Random random;

    /**
     * Creates a new AIService with a default random number generator.
     */
    public AIService() {
        this.random = new Random();
        logger.debug("AIService initialized");
    }

    /**
     * Creates a new AIService with a seeded random number generator.
     * Useful for testing with predictable behavior.
     * 
     * @param seed The seed for the random number generator
     */
    public AIService(long seed) {
        this.random = new Random(seed);
        logger.debug("AIService initialized with seed: {}", seed);
    }

    /**
     * Selects a random valid move from the available positions on the board.
     * 
     * @param board The current game board
     * @return A randomly selected valid move, or null if no moves available
     */
    public Move selectMove(Board board) {
        if (board == null) {
            logger.error("Board is null");
            return null;
        }

        List<Move> availableMoves = board.getAvailableMoves();
        
        if (availableMoves.isEmpty()) {
            logger.warn("No available moves on the board");
            return null;
        }

        int index = random.nextInt(availableMoves.size());
        Move selectedMove = availableMoves.get(index);
        
        // Convert the move to a computer player move
        Move computerMove = new Move(
            selectedMove.getRow(), 
            selectedMove.getColumn(), 
            Player.COMPUTER
        );
        
        logger.info("AI selected move: ({}, {})", 
            computerMove.getRow(), computerMove.getColumn());
        
        return computerMove;
    }

    /**
     * Generates a random move for the computer player.
     * This is a convenience method that wraps selectMove.
     * 
     * @param board The current game board
     * @return A randomly selected move for the computer
     */
    public Move generateMove(Board board) {
        return selectMove(board);
    }

    /**
     * Checks if any moves are available on the board.
     * 
     * @param board The game board to check
     * @return true if at least one move is available, false otherwise
     */
    public boolean hasAvailableMoves(Board board) {
        if (board == null) {
            return false;
        }
        return !board.getAvailableMoves().isEmpty();
    }
}
