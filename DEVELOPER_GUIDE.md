# Gomoku Game - Developer Documentation

## Table of Contents
1. [System Overview](#system-overview)
2. [Architecture](#architecture)
3. [Core Components](#core-components)
4. [Business Logic](#business-logic)
5. [Database Schema](#database-schema)
6. [Testing Strategy](#testing-strategy)
7. [Build and Deployment](#build-and-deployment)

## System Overview

The Gomoku Game is a Java-based implementation of the classic Five-in-a-Row board game. It features:

- **Command-line Interface**: Interactive text-based UI
- **AI Opponent**: Random move selection algorithm
- **Board Editor**: Custom board configuration tool
- **Database Persistence**: SQLite-based board storage
- **Comprehensive Logging**: SLF4J with Logback
- **Extensive Testing**: JUnit 5 with 100+ test cases

## Architecture

### Layered Architecture

```
┌─────────────────────────────────┐
│   Presentation Layer (UI)       │
│   - CommandLineInterface         │
└─────────────────────────────────┘
              │
┌─────────────────────────────────┐
│   Service Layer (Business)      │
│   - GameService                  │
│   - AIService                    │
│   - BoardEditorService           │
└─────────────────────────────────┘
              │
┌─────────────────────────────────┐
│   Data Access Layer (DAO)       │
│   - BoardDAO                     │
│   - DatabaseManager              │
└─────────────────────────────────┘
              │
┌─────────────────────────────────┐
│   Model Layer (Domain)          │
│   - Board, Player, Move,        │
│     GameState                    │
└─────────────────────────────────┘
```

## Core Components

### Model Layer (com.gomoku.model)

#### Board
- **Purpose**: Represents the game board state
- **Key Features**:
  - Configurable dimensions (default 15x15)
  - Cell state management
  - Move validation
  - Board cloning
- **Key Methods**:
  - `getCell(int row, int column)`: Get player at position
  - `setCell(int row, int column, Player player)`: Set player at position
  - `isEmpty(int row, int column)`: Check if position is empty
  - `isFull()`: Check if board is completely filled
  - `getAvailableMoves()`: Get all valid empty positions
  - `copy()`: Create independent copy of board

#### Player (Enum)
- **Values**: HUMAN, COMPUTER, NONE
- **Key Methods**:
  - `getOpponent()`: Returns opposite player
  - `toDisplayString()`: Returns display character (X, O, .)

#### Move
- **Purpose**: Immutable representation of a game move
- **Fields**: row, column, player
- **Key Features**: Implements equals() and hashCode()

#### GameState (Enum)
- **Values**: NOT_STARTED, IN_PROGRESS, HUMAN_WON, COMPUTER_WON, DRAW
- **Key Methods**:
  - `isGameOver()`: Check if game has ended
  - `getWinner()`: Get winning player

### Service Layer (com.gomoku.service)

#### GameService
- **Purpose**: Core game logic and state management
- **Responsibilities**:
  - Move validation and execution
  - Win condition detection
  - Turn management
  - Move history tracking
  - Game state transitions

**Key Methods**:
```java
// Game lifecycle
void startNewGame()
void reset()

// Move operations
boolean makeMove(int row, int column)
boolean isValidMove(int row, int column)
boolean undoLastMove()

// Win detection
boolean checkWin(int row, int column, Player player)

// State queries
GameState getGameState()
Player getCurrentPlayer()
List<Move> getMoveHistory()
```

**Win Detection Algorithm**:
The game checks for 5 consecutive stones in 4 directions:
1. Horizontal (→)
2. Vertical (↓)
3. Diagonal (\)
4. Diagonal (/)

For each direction, it counts stones in both directions from the last move.

#### AIService
- **Purpose**: Computer opponent move selection
- **Strategy**: Random move selection from available positions
- **Key Methods**:
  - `selectMove(Board board)`: Returns random valid move
  - `hasAvailableMoves(Board board)`: Checks for available moves
- **Design Note**: Can be extended with strategic algorithms (minimax, alpha-beta pruning)

#### BoardEditorService
- **Purpose**: Board configuration and editing
- **Key Methods**:
  - `placeStone(int row, int column, Player player)`: Place stone
  - `removeStone(int row, int column)`: Remove stone
  - `toggleStone(int row, int column, Player player)`: Toggle cell state
  - `clearBoard()`: Clear all stones
  - `fillRow(int row, Player player)`: Fill entire row
  - `fillColumn(int column, Player player)`: Fill entire column
  - `createWinPattern(...)`: Create test patterns
  - `isValidConfiguration()`: Validate board for gameplay

### Data Access Layer (com.gomoku.dao)

#### DatabaseManager
- **Pattern**: Singleton
- **Purpose**: Database connection and schema management
- **Database**: SQLite (gomoku.db)
- **Key Methods**:
  - `getInstance()`: Get singleton instance
  - `getConnection()`: Get database connection
  - `createIndexes()`: Create performance indexes

#### BoardDAO
- **Purpose**: Board persistence operations
- **Key Methods**:
  - `saveBoard(String name, Board board)`: Save/update board
  - `loadBoard(String name)`: Load board by name
  - `deleteBoard(String name)`: Delete board
  - `listBoardNames()`: List all saved boards
  - `boardExists(String name)`: Check board existence

**Serialization Format**:
- Board state stored as string
- Each cell: X (HUMAN), O (COMPUTER), . (NONE)
- Row-major order

### Presentation Layer (com.gomoku.ui)

#### CommandLineInterface
- **Purpose**: User interaction and menu system
- **Features**:
  - Main menu navigation
  - Game play interface
  - Board editor interface
  - Board management
- **Input Handling**: Scanner-based input with validation

## Business Logic

### Game Flow

```
1. Application Start
   ↓
2. Main Menu
   ↓
3. User Choice:
   - New Game → Start Game Loop
   - Load Board → Load → Start Game Loop
   - Board Editor → Editor Loop
   - List Boards → Display → Back to Menu
   - Exit → Cleanup → End
   
4. Game Loop:
   - Display Board
   - Human Turn → Get Input → Validate → Execute Move
   - Check Win/Draw → If over, show result and exit loop
   - Computer Turn → AI Select → Execute Move
   - Check Win/Draw → If over, show result and exit loop
   - Repeat

5. Board Editor Loop:
   - Display Board
   - Show Editor Menu
   - Execute Editor Command
   - Repeat until Exit
```

### Win Detection Logic

```java
// Pseudo-code for win detection
boolean checkWin(row, col, player) {
    // Check 4 directions
    for each direction (horizontal, vertical, diagonal1, diagonal2) {
        count = 1  // Current stone
        
        // Count in positive direction
        count += countConsecutive(row, col, player, +rowDelta, +colDelta)
        
        // Count in negative direction
        count += countConsecutive(row, col, player, -rowDelta, -colDelta)
        
        if (count >= 5) return true
    }
    return false
}
```

## Database Schema

### boards Table
```sql
CREATE TABLE boards (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE,
    rows INTEGER NOT NULL,
    columns INTEGER NOT NULL,
    board_state TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### games Table (Future Use)
```sql
CREATE TABLE games (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    board_id INTEGER,
    game_state TEXT NOT NULL,
    current_player TEXT NOT NULL,
    move_history TEXT,
    winner TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    FOREIGN KEY (board_id) REFERENCES boards(id)
);
```

## Testing Strategy

### Test Coverage

1. **Model Tests** (BoardTest)
   - Board initialization
   - Cell operations
   - Move counting
   - Boundary validation
   - Copy functionality

2. **Service Tests**
   - **GameServiceTest** (40+ test cases)
     - Move validation
     - Win detection (all directions)
     - Game state transitions
     - Move history
     - Undo functionality
   
   - **AIServiceTest** (15+ test cases)
     - Move selection
     - Random behavior
     - Edge cases (null, full board)
   
   - **BoardEditorServiceTest** (30+ test cases)
     - Stone placement/removal
     - Board manipulation
     - Configuration validation
     - Pattern creation

3. **DAO Tests** (BoardDAOTest)
   - CRUD operations
   - Serialization/deserialization
   - Data persistence
   - Error handling

### Test Execution

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=GameServiceTest

# Run with verbose output
mvn test -X

# Generate coverage report (with JaCoCo plugin)
mvn test jacoco:report
```

## Build and Deployment

### Prerequisites
- JDK 11 or higher
- Maven 3.6 or higher

### Build Commands

```bash
# Clean build
mvn clean

# Compile
mvn compile

# Run tests
mvn test

# Package JAR
mvn package

# Install to local repository
mvn install

# Generate JavaDoc
mvn javadoc:javadoc

# Run application
mvn exec:java -Dexec.mainClass="com.gomoku.GomokuGameApplication"
```

### Directory Structure After Build

```
target/
├── classes/                    # Compiled classes
├── test-classes/              # Compiled test classes
├── gomoku-game-1.0.0.jar     # Packaged application
├── site/apidocs/             # Generated JavaDoc
└── surefire-reports/         # Test reports
```

### Running the Application

**Option 1: Using Maven**
```bash
mvn exec:java -Dexec.mainClass="com.gomoku.GomokuGameApplication"
```

**Option 2: Using JAR**
```bash
java -jar target/gomoku-game-1.0.0.jar
```

**Option 3: Direct Execution**
```bash
java -cp target/classes com.gomoku.GomokuGameApplication
```

## Logging Configuration

Located in `src/main/resources/logback.xml`

**Default Configuration**:
- Console output: INFO level
- File output: DEBUG level (`logs/gomoku-game.log`)
- Daily log rotation
- 30-day retention

**Log Levels**:
- ERROR: Critical errors
- WARN: Warnings and invalid inputs
- INFO: Important events (game start, moves, wins)
- DEBUG: Detailed debugging information

## Extension Points

### Adding New AI Strategies

Extend `AIService` or create new AI classes:

```java
public class StrategicAIService extends AIService {
    @Override
    public Move selectMove(Board board) {
        // Implement strategic algorithm
        // e.g., minimax, alpha-beta pruning
    }
}
```

### Adding New Game Modes

Extend `GameService`:

```java
public class TournamentGameService extends GameService {
    private int gameCount;
    
    public void nextGame() {
        // Implement tournament logic
    }
}
```

### Custom Board Validators

Implement in `BoardEditorService`:

```java
public boolean validateCustomRule(Board board) {
    // Implement custom validation logic
    return true;
}
```

## Performance Considerations

1. **Database**: Indexed on board name for fast lookups
2. **Win Detection**: O(1) space, O(4 × W) time where W is WIN_CONDITION
3. **Move Generation**: O(R × C) where R=rows, C=columns
4. **Memory**: Board uses ~225 references for default 15×15 size

## Security Considerations

1. **Input Validation**: All user inputs validated before processing
2. **SQL Injection**: PreparedStatements used for all queries
3. **File System**: Database created in application directory only
4. **Error Handling**: Exceptions caught and logged appropriately

## Known Limitations

1. **AI**: Uses random selection (no strategy)
2. **Multiplayer**: No network support
3. **UI**: Text-only (no GUI)
4. **Game History**: Not fully implemented
5. **Undo**: Single level only

## Future Improvements

1. Implement strategic AI (minimax algorithm)
2. Add GUI (JavaFX/Swing)
3. Network multiplayer support
4. Complete game history tracking
5. Multi-level undo/redo
6. Game replay functionality
7. Different board sizes
8. Configurable win conditions
9. Player profiles and statistics
10. Tournament mode

## Contact & Support

For questions or issues:
- Review JavaDoc documentation
- Check test cases for usage examples
- Review this developer guide

---
**Document Version**: 1.0.0  
**Last Updated**: 2025-12-01  
**Author**: Gomoku Game Development Team
