# Quick Reference Guide - Gomoku Game

## Quick Start

### 1. Build the Project
```bash
mvn clean compile
```

### 2. Run Tests
```bash
mvn test
```

### 3. Run the Game
```bash
mvn exec:java -Dexec.mainClass="com.gomoku.GomokuGameApplication"
```

## Game Commands

### Main Menu
```
1 - Start New Game
2 - Load Saved Board
3 - Board Editor
4 - List Saved Boards
5 - Exit
```

### During Gameplay
```
Enter row: 7
Enter column: 7
or
Enter row (or 'q' to quit): q
```

### Board Editor Menu
```
1 - Place Human Stone (X)
2 - Place Computer Stone (O)
3 - Remove Stone
4 - Clear Board
5 - Save Board
6 - Load Board
7 - Back to Main Menu
```

## Common Tasks

### Save a Board Configuration
1. Go to Board Editor (Menu → 3)
2. Create your board layout
3. Select "Save Board" (5)
4. Enter a unique name
5. Board saved!

### Load a Saved Board
1. Main Menu → Load Saved Board (2)
2. Enter the board name
3. Game starts with loaded board

### View All Saved Boards
1. Main Menu → List Saved Boards (4)
2. All saved board names displayed

## Board Coordinates

```
     0  1  2  3  4  5  6  7  8  9 10 11 12 13 14
  0  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
  1  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
  2  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
  3  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
  4  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
  5  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
  6  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
  7  .  .  .  .  .  X  .  .  .  .  .  .  .  .  .  ← Row 7, Column 7
  8  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
  9  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
 10  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
 11  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
 12  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
 13  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
 14  .  .  .  .  .  .  .  .  .  .  .  .  .  .  .
```

- Rows: 0 to 14
- Columns: 0 to 14
- Center: Row 7, Column 7

## Symbols

- **X** = Human player (you)
- **O** = Computer player (AI)
- **.** = Empty cell

## Win Conditions

Get 5 consecutive stones in any direction:

### Horizontal
```
X X X X X
```

### Vertical
```
X
X
X
X
X
```

### Diagonal (\)
```
X . . . .
. X . . .
. . X . .
. . . X .
. . . . X
```

### Diagonal (/)
```
. . . . X
. . . X .
. . X . .
. X . . .
X . . . .
```

## Maven Commands Cheat Sheet

```bash
# Clean build artifacts
mvn clean

# Compile source code
mvn compile

# Compile and run tests
mvn test

# Run a specific test class
mvn test -Dtest=GameServiceTest

# Package into JAR
mvn package

# Generate JavaDoc
mvn javadoc:javadoc

# Run the application
mvn exec:java -Dexec.mainClass="com.gomoku.GomokuGameApplication"

# Clean, compile, test, and package
mvn clean package

# Skip tests during package
mvn package -DskipTests
```

## Build Script (Windows)

Use `build.bat` for an interactive menu:

```bash
# Run the build script
build.bat

# Or use command-line arguments
build.bat compile    # Compile only
build.bat test       # Run tests
build.bat run        # Run the game
build.bat package    # Create JAR
build.bat clean      # Clean artifacts
build.bat javadoc    # Generate docs
```

## Running the JAR

After packaging:

```bash
# From project root
java -jar target/gomoku-game-1.0.0.jar

# Or with full path
java -jar C:\path\to\gomokugame\target\gomoku-game-1.0.0.jar
```

## Project Structure Quick Ref

```
gomokugame/
├── src/main/java/com/gomoku/
│   ├── GomokuGameApplication.java     → Main entry point
│   ├── model/                         → Domain models
│   ├── service/                       → Business logic
│   ├── dao/                           → Database access
│   └── ui/                            → User interface
├── src/test/java/com/gomoku/          → Unit tests
├── pom.xml                            → Maven config
├── build.bat                          → Build helper
├── README.md                          → User guide
├── DEVELOPER_GUIDE.md                 → Developer docs
└── PROJECT_SUMMARY.md                 → Project overview
```

## Common Issues & Solutions

### Issue: Maven not found
**Solution**: Install Maven and add to PATH
```bash
# Check Maven installation
mvn --version
```

### Issue: Java version error
**Solution**: Use Java 11 or higher
```bash
# Check Java version
java -version
```

### Issue: Database locked
**Solution**: Close all instances of the application

### Issue: Port already in use
**Solution**: Not applicable (no network ports used)

### Issue: OutOfMemoryError
**Solution**: Increase heap size
```bash
set MAVEN_OPTS=-Xmx1024m
mvn exec:java -Dexec.mainClass="com.gomoku.GomokuGameApplication"
```

## Log Files

Logs are written to:
```
logs/gomoku-game.log
```

View recent logs:
```bash
# Windows
type logs\gomoku-game.log

# Or open in notepad
notepad logs\gomoku-game.log
```

## Database File

SQLite database location:
```
gomoku.db (in project root)
```

Reset database:
```bash
# Simply delete the file
del gomoku.db
# Database will be recreated on next run
```

## Testing Shortcuts

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=GameServiceTest

# Run specific test method
mvn test -Dtest=GameServiceTest#testMakeValidMove

# Run tests with verbose output
mvn test -X

# Run tests and generate report
mvn test
# View: target/surefire-reports/
```

## Documentation Locations

```
README.md                → User documentation
DEVELOPER_GUIDE.md       → Developer documentation
PROJECT_SUMMARY.md       → Project overview
QUICK_REFERENCE.md       → This file
target/site/apidocs/     → Generated JavaDoc (after: mvn javadoc:javadoc)
```

## Tips & Tricks

### 1. Fast Development Cycle
```bash
# Edit code, then:
mvn compile && mvn exec:java -Dexec.mainClass="com.gomoku.GomokuGameApplication"
```

### 2. Quick Test Specific Class
```bash
mvn test -Dtest=GameServiceTest
```

### 3. Clean Start
```bash
mvn clean compile test
```

### 4. Create Distributable
```bash
mvn clean package
# Share: target/gomoku-game-1.0.0.jar
```

### 5. View JavaDoc Locally
```bash
mvn javadoc:javadoc
start target/site/apidocs/index.html
```

## Support

For issues or questions:
1. Check this Quick Reference
2. Read the README.md
3. Review the DEVELOPER_GUIDE.md
4. Examine the JavaDoc documentation
5. Review test cases for usage examples

## Version Info

**Application Version**: 1.0.0  
**Java Version**: 11+  
**Maven Version**: 3.6+  
**Last Updated**: December 1, 2025
