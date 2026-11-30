We used 4 Design Patterns for this Project (search the code for the pattern name in comments)

Design patterns
*Observer- The game (SudokuGameImpl) is the subject and notifies the GUI (SudokuBoardPanel)
through notifyObservers whenever the board changes.

*Builder- Every new game of sudoku is built using SudokuGameBuilder that chains optional settings.

*Strategy- A user selects their difficulty using DifficultyStrategy (Easy/Medium/Hard), which
decides which cells get removed.

*Command- Every number placed is a PlaceNumberCommand saved in a history stack, so the Undo
button can undo moves one at a time.

Dependency Injection
*SudokuGameImpl gets its PuzzleGenerator and DifficultyStrategy through its constructor.
*PuzzleGenerator gets its Random through its constructor (tests pass a seeded one).
*SudokuFrame and SudokuBoardPanel get the SudokuGame through their constructors.

Features
*New Game button (uses the selected difficulty)
*Undo button
*Cells lock once a number is put in (Backspace/Delete or Undo clears them)
*Timer that resets to 0 on every new game
*Win popup that shows your time and lets you pick a difficulty and start a new game

Tests
17 JUnit tests. Method coverage of the core model code (sudoku.model) is above 50%.
Coverage report: build/reports/jacoco/test/html/index.html

How to run
    ./gradlew run      (play the game)
    ./gradlew test     (run tests and make the coverage report)
