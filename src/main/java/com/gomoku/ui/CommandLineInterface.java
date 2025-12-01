package com.gomoku.ui;

import com.gomoku.dao.BoardDAO;
import com.gomoku.model.Board;
import com.gomoku.model.GameState;
import com.gomoku.model.Move;
import com.gomoku.model.Player;
import com.gomoku.service.AIService;
import com.gomoku.service.BoardEditorService;
import com.gomoku.service.GameService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Command-line interface for the Gomoku game.
 * Provides an interactive menu system for playing games and editing boards.
 * 
 * @author Gomoku Game Development Team
 * @version 1.0.0
 */
public class CommandLineInterface {
    private static final Logger logger = LoggerFactory.getLogger(CommandLineInterface.class);
    
    private final Scanner scanner;
    private final GameService gameService;
    private final AIService aiService;
    private final BoardEditorService editorService;
    private final BoardDAO boardDAO;
    private boolean running;

    /**
     * Creates a new CommandLineInterface with default services.
     */
    public CommandLineInterface() {
        this.scanner = new Scanner(System.in);
        this.gameService = new GameService();
        this.aiService = new AIService();
        this.editorService = new BoardEditorService();
        this.boardDAO = new BoardDAO();
        this.running = false;
        
        logger.info("CommandLineInterface initialized");
    }

    /**
     * Starts the command-line interface main loop.
     */
    public void start() {
        running = true;
        logger.info("Starting Gomoku game interface");
        
        System.out.println("==============================================");
        System.out.println("    Welcome to Gomoku Game!");
        System.out.println("==============================================");
        System.out.println();

        while (running) {
            showMainMenu();
            String choice = scanner.nextLine().trim();
            handleMainMenuChoice(choice);
        }
        
        logger.info("Gomoku game interface stopped");
    }

    /**
     * Displays the main menu options.
     */
    private void showMainMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Start New Game");
        System.out.println("2. Load Saved Board");
        System.out.println("3. Board Editor");
        System.out.println("4. List Saved Boards");
        System.out.println("5. Exit");
        System.out.print("\nEnter your choice: ");
    }

    /**
     * Handles the user's main menu selection.
     * 
     * @param choice The user's menu choice
     */
    private void handleMainMenuChoice(String choice) {
        switch (choice) {
            case "1":
                startNewGame();
                break;
            case "2":
                loadAndPlayGame();
                break;
            case "3":
                enterBoardEditor();
                break;
            case "4":
                listSavedBoards();
                break;
            case "5":
                exitApplication();
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
                logger.warn("Invalid menu choice: {}", choice);
        }
    }

    /**
     * Starts a new game with a fresh board.
     */
    private void startNewGame() {
        logger.info("Starting new game");
        gameService.startNewGame();
        playGame();
    }

    /**
     * Loads a saved board and starts a game with it.
     */
    private void loadAndPlayGame() {
        System.out.print("\nEnter the name of the board to load: ");
        String boardName = scanner.nextLine().trim();
        
        try {
            Board board = boardDAO.loadBoard(boardName);
            if (board != null) {
                gameService.setBoard(board);
                gameService.startNewGame();
                System.out.println("\nBoard '" + boardName + "' loaded successfully!");
                logger.info("Board loaded: {}", boardName);
                playGame();
            } else {
                System.out.println("Board not found: " + boardName);
                logger.warn("Board not found: {}", boardName);
            }
        } catch (SQLException e) {
            System.out.println("Error loading board: " + e.getMessage());
            logger.error("Error loading board", e);
        }
    }

    /**
     * Main game loop for playing Gomoku.
     */
    private void playGame() {
        Board board = gameService.getBoard();
        
        while (!gameService.isGameOver()) {
            displayBoard(board);
            
            Player currentPlayer = gameService.getCurrentPlayer();
            
            if (currentPlayer == Player.HUMAN) {
                handleHumanMove();
            } else {
                handleComputerMove();
            }
        }
        
        // Game over - display final state
        displayBoard(board);
        displayGameResult();
    }

    /**
     * Handles a human player's move.
     */
    private void handleHumanMove() {
        System.out.println("\n--- Your Turn (X) ---");
        
        while (true) {
            System.out.print("Enter row (or 'q' to quit): ");
            String rowInput = scanner.nextLine().trim();
            
            if (rowInput.equalsIgnoreCase("q")) {
                System.out.println("Returning to main menu...");
                gameService.reset();
                return;
            }
            
            System.out.print("Enter column: ");
            String colInput = scanner.nextLine().trim();
            
            try {
                int row = Integer.parseInt(rowInput);
                int col = Integer.parseInt(colInput);
                
                if (gameService.makeMove(row, col)) {
                    logger.info("Human move: ({}, {})", row, col);
                    break;
                } else {
                    System.out.println("Invalid move. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter valid numbers.");
            }
        }
    }

    /**
     * Handles the computer's move.
     */
    private void handleComputerMove() {
        System.out.println("\n--- Computer's Turn (O) ---");
        
        Move move = aiService.selectMove(gameService.getBoard());
        
        if (move != null) {
            gameService.makeMove(move.getRow(), move.getColumn(), Player.COMPUTER);
            System.out.println("Computer placed at (" + move.getRow() + ", " + move.getColumn() + ")");
            logger.info("Computer move: ({}, {})", move.getRow(), move.getColumn());
            
            // Brief pause for better UX
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Displays the current game board.
     * 
     * @param board The board to display
     */
    private void displayBoard(Board board) {
        System.out.println("\n" + board.toString());
    }

    /**
     * Displays the game result.
     */
    private void displayGameResult() {
        GameState state = gameService.getGameState();
        
        System.out.println("\n==============================================");
        switch (state) {
            case HUMAN_WON:
                System.out.println("    Congratulations! You won!");
                logger.info("Game ended: Human won");
                break;
            case COMPUTER_WON:
                System.out.println("    Computer won! Better luck next time.");
                logger.info("Game ended: Computer won");
                break;
            case DRAW:
                System.out.println("    It's a draw!");
                logger.info("Game ended: Draw");
                break;
            default:
                break;
        }
        System.out.println("==============================================");
    }

    /**
     * Enters the board editor mode.
     */
    private void enterBoardEditor() {
        logger.info("Entering board editor");
        editorService.setBoard(new Board());
        
        boolean editing = true;
        
        while (editing) {
            displayBoard(editorService.getBoard());
            showEditorMenu();
            
            String choice = scanner.nextLine().trim();
            editing = handleEditorChoice(choice);
        }
    }

    /**
     * Displays the board editor menu.
     */
    private void showEditorMenu() {
        System.out.println("\n--- Board Editor ---");
        System.out.println("1. Place Human Stone (X)");
        System.out.println("2. Place Computer Stone (O)");
        System.out.println("3. Remove Stone");
        System.out.println("4. Clear Board");
        System.out.println("5. Save Board");
        System.out.println("6. Load Board");
        System.out.println("7. Back to Main Menu");
        System.out.print("\nEnter your choice: ");
    }

    /**
     * Handles the user's board editor menu choice.
     * 
     * @param choice The user's choice
     * @return false if exiting editor, true otherwise
     */
    private boolean handleEditorChoice(String choice) {
        switch (choice) {
            case "1":
                placeStone(Player.HUMAN);
                break;
            case "2":
                placeStone(Player.COMPUTER);
                break;
            case "3":
                removeStone();
                break;
            case "4":
                editorService.clearBoard();
                System.out.println("Board cleared.");
                logger.info("Board cleared in editor");
                break;
            case "5":
                saveBoardFromEditor();
                break;
            case "6":
                loadBoardInEditor();
                break;
            case "7":
                return false;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
        return true;
    }

    /**
     * Places a stone at a specified position in the editor.
     * 
     * @param player The player whose stone to place
     */
    private void placeStone(Player player) {
        System.out.print("Enter row: ");
        String rowInput = scanner.nextLine().trim();
        System.out.print("Enter column: ");
        String colInput = scanner.nextLine().trim();
        
        try {
            int row = Integer.parseInt(rowInput);
            int col = Integer.parseInt(colInput);
            
            if (editorService.placeStone(row, col, player)) {
                System.out.println("Stone placed successfully.");
            } else {
                System.out.println("Failed to place stone.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter valid numbers.");
        }
    }

    /**
     * Removes a stone from a specified position in the editor.
     */
    private void removeStone() {
        System.out.print("Enter row: ");
        String rowInput = scanner.nextLine().trim();
        System.out.print("Enter column: ");
        String colInput = scanner.nextLine().trim();
        
        try {
            int row = Integer.parseInt(rowInput);
            int col = Integer.parseInt(colInput);
            
            if (editorService.removeStone(row, col)) {
                System.out.println("Stone removed successfully.");
            } else {
                System.out.println("No stone to remove or invalid position.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter valid numbers.");
        }
    }

    /**
     * Saves the current board from the editor to the database.
     */
    private void saveBoardFromEditor() {
        System.out.print("Enter a name for this board: ");
        String name = scanner.nextLine().trim();
        
        if (name.isEmpty()) {
            System.out.println("Board name cannot be empty.");
            return;
        }
        
        try {
            boardDAO.saveBoard(name, editorService.getBoard());
            System.out.println("Board saved successfully as '" + name + "'");
            logger.info("Board saved from editor: {}", name);
        } catch (SQLException e) {
            System.out.println("Error saving board: " + e.getMessage());
            logger.error("Error saving board from editor", e);
        }
    }

    /**
     * Loads a board into the editor from the database.
     */
    private void loadBoardInEditor() {
        System.out.print("Enter the name of the board to load: ");
        String name = scanner.nextLine().trim();
        
        try {
            Board board = boardDAO.loadBoard(name);
            if (board != null) {
                editorService.setBoard(board);
                System.out.println("Board loaded successfully.");
                logger.info("Board loaded in editor: {}", name);
            } else {
                System.out.println("Board not found: " + name);
            }
        } catch (SQLException e) {
            System.out.println("Error loading board: " + e.getMessage());
            logger.error("Error loading board in editor", e);
        }
    }

    /**
     * Lists all saved boards in the database.
     */
    private void listSavedBoards() {
        try {
            List<String> boardNames = boardDAO.listBoardNames();
            
            if (boardNames.isEmpty()) {
                System.out.println("\nNo saved boards found.");
            } else {
                System.out.println("\n--- Saved Boards ---");
                for (int i = 0; i < boardNames.size(); i++) {
                    System.out.println((i + 1) + ". " + boardNames.get(i));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving board list: " + e.getMessage());
            logger.error("Error listing boards", e);
        }
    }

    /**
     * Exits the application gracefully.
     */
    private void exitApplication() {
        System.out.println("\nThank you for playing Gomoku! Goodbye.");
        logger.info("Application exit requested");
        running = false;
    }

    /**
     * Closes the scanner and releases resources.
     */
    public void shutdown() {
        if (scanner != null) {
            scanner.close();
        }
        logger.info("CommandLineInterface shutdown");
    }
}
