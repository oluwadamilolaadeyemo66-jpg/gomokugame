# Gomoku Game Application

A comprehensive Java-based Gomoku (Five in a Row) game with a command-line interface, board editor, AI opponent, and SQLite database persistence.

## Features

- **Two-Player Gameplay**: Play against a random AI opponent
- **Board Editor**: Create and edit custom board configurations
- **Database Persistence**: Save and load board states using SQLite
- **Comprehensive Logging**: Full game activity logging with SLF4J and Logback
- **Extensive Testing**: JUnit 5 tests for all business logic components
- **Complete JavaDoc**: Developer documentation for all classes and methods

## Technology Stack

- **Java 11**: Core programming language
- **Maven**: Build and dependency management
- **SQLite**: Local database for board persistence
- **SLF4J/Logback**: Logging framework
- **JUnit 5**: Unit testing framework
- **Mockito**: Mocking framework for tests

## Project Structure

```
gomokugame/
├── src/
│   ├── main/
│   │   ├── java/com/gomoku/
│   │   │   ├── GomokuGameApplication.java    # Main application entry point
│   │   │   ├── model/                        # Domain models
│   │   │   │   ├── Board.java
│   │   │   │   ├── GameState.java
│   │   │   │   ├── Move.java
│   │   │   │   └── Player.java
│   │   │   ├── service/                      # Business logic
│   │   │   │   ├── GameService.java
│   │   │   │   ├── AIService.java
│   │   │   │   └── BoardEditorService.java
│   │   │   ├── dao/                          # Data access layer
│   │   │   │   ├── DatabaseManager.java
│   │   │   │   └── BoardDAO.java
│   │   │   └── ui/                           # User interface
│   │   │       └── CommandLineInterface.java
│   │   └── resources/
│   │       └── logback.xml                   # Logging configuration
│   └── test/
│       └── java/com/gomoku/                  # Comprehensive tests
│           ├── model/BoardTest.java
│           ├── service/
│           │   ├── GameServiceTest.java
│           │   ├── AIServiceTest.java
│           │   └── BoardEditorServiceTest.java
│           └── dao/BoardDAOTest.java
├── pom.xml                                   # Maven configuration
└── README.md                                 # This file
```

## Building the Project

### Prerequisites

- Java 11 or higher
- Maven 3.6 or higher

### Build Commands

```bash
# Compile the project
mvn clean compile

# Run all tests
mvn test

# Package as JAR
mvn clean package

# Generate JavaDoc
mvn javadoc:javadoc
```

## Running the Application

### Using Maven

```bash
mvn exec:java -Dexec.mainClass="com.gomoku.GomokuGameApplication"
```

### Using JAR

```bash
java -jar target/gomoku-game-1.0.0.jar
```

## How to Play

### Main Menu Options

1. **Start New Game**: Begin a new game on a fresh 15x15 board
2. **Load Saved Board**: Load a previously saved board configuration
3. **Board Editor**: Create custom board configurations
4. **List Saved Boards**: View all saved board configurations
5. **Exit**: Close the application

### Gameplay

- The human player uses 'X' marks (plays first)
- The computer AI uses 'O' marks
- Enter row and column coordinates when prompted (0-14)
- First player to get 5 consecutive stones wins
- Type 'q' during your turn to return to the main menu

### Board Editor

The board editor allows you to:
- Place human stones (X) at any position
- Place computer stones (O) at any position
- Remove stones from any position
- Clear the entire board
- Save custom board configurations
- Load previously saved boards

## Database

The application uses SQLite for local persistence:
- **Database File**: `gomoku.db` (created in the application directory)
- **Tables**:
  - `boards`: Stores board configurations
  - `games`: Stores game history (for future expansion)

## Logging

Logs are written to:
- **Console**: All INFO and above messages
- **File**: `logs/gomoku-game.log` (with daily rotation)

Log levels can be configured in `src/main/resources/logback.xml`.

## Testing

The project includes comprehensive JUnit tests covering:

### Model Tests
- `BoardTest`: Board state management, move validation, boundary conditions

### Service Tests
- `GameServiceTest`: Game logic, win detection, move validation, game state
- `AIServiceTest`: AI move selection, random behavior, edge cases
- `BoardEditorServiceTest`: Board editing operations, validation

### DAO Tests
- `BoardDAOTest`: Database CRUD operations, persistence

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=GameServiceTest

# Run tests with coverage
mvn test jacoco:report
```

## API Documentation

Generate JavaDoc documentation:

```bash
mvn javadoc:javadoc
```

View documentation at: `target/site/apidocs/index.html`

## Architecture

### Design Patterns Used

- **Singleton**: `DatabaseManager` for single database connection
- **DAO Pattern**: Separation of data access logic
- **Service Layer**: Business logic separated from presentation
- **MVC-like**: Model (domain), Service (controller), UI (view)

### Key Components

#### Model Layer
- `Board`: Represents the game board with 15x15 grid
- `Player`: Enum for HUMAN, COMPUTER, NONE
- `Move`: Represents a move with row, column, and player
- `GameState`: Enum for game status tracking

#### Service Layer
- `GameService`: Core game logic and win detection
- `AIService`: Random AI opponent implementation
- `BoardEditorService`: Board editing functionality

#### Data Access Layer
- `DatabaseManager`: Database connection and schema management
- `BoardDAO`: Board persistence operations

#### UI Layer
- `CommandLineInterface`: Interactive command-line interface

## Future Enhancements

Possible improvements:
- Network multiplayer support
- Enhanced AI with strategic move selection
- Undo/redo functionality in games
- Game replay from history
- Different board sizes
- Custom win conditions
- GUI version using JavaFX or Swing

## License

This project is created for educational purposes.

## Authors

Gomoku Game Development Team

## Version History

- **1.0.0** (2025-12-01): Initial release
  - Core gameplay functionality
  - Board editor
  - Database persistence
  - Comprehensive testing
  - Full JavaDoc documentation
