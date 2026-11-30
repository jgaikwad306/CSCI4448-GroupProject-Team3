package sudoku.model;

import sudoku.difficulty.DifficultyStrategy;
import sudoku.observer.AbstractGameSubject;
import sudoku.observer.GameEvent;

import java.util.ArrayDeque;
import java.util.Deque;

public class SudokuGameImpl extends AbstractGameSubject implements SudokuGame {
    private final PuzzleGenerator generator;
    private final String fixedPuzzle; //null means generate a new puzzle each game
    private final Deque<PlaceNumberCommand> history = new ArrayDeque<>();
    private DifficultyStrategy difficulty;
    private Board board;

    //dependency injection
    //package-private so games are only created through SudokuGameBuilder
    SudokuGameImpl(PuzzleGenerator generator, DifficultyStrategy difficulty, String fixedPuzzle) {
        this.generator = generator;
        this.difficulty = difficulty;
        this.fixedPuzzle = fixedPuzzle;
        this.board = createBoard();
    }

    private Board createBoard() {
        if (fixedPuzzle != null) {
            return Board.fromString(fixedPuzzle);
        }
        return generator.generate(difficulty);
    }

    @Override
    public int getValue(int row, int col) {
        return board.getValue(row, col);
    }

    @Override
    public boolean isGiven(int row, int col) {
        return board.isGiven(row, col);
    }

    @Override
    public boolean hasConflict(int row, int col) {
        return board.hasConflict(row, col);
    }

    @Override
    public void setValue(int row, int col, int value) {
        boolean erase = value == EMPTY && !board.isEmpty(row, col);
        boolean place = value > EMPTY && value <= SIZE && board.isEmpty(row, col);
        if (board.isGiven(row, col) || !(erase || place)) {
            notifyObservers(GameEvent.invalidMove(row, col));
            return;
        }
        PlaceNumberCommand command = new PlaceNumberCommand(board, row, col, value);
        command.execute();
        history.push(command);
        notifyObservers(GameEvent.cellChanged(row, col));
        if (board.isSolved()) {
            notifyObservers(GameEvent.gameWon());
        }
    }

    @Override
    public void undo() {
        if (history.isEmpty()) {
            return;
        }
        PlaceNumberCommand command = history.pop();
        command.undo();
        notifyObservers(GameEvent.cellChanged(command.getRow(), command.getCol()));
    }

    @Override
    public boolean canUndo() {
        return !history.isEmpty();
    }

    @Override
    public void newGame() {
        board = createBoard();
        history.clear();
        notifyObservers(GameEvent.boardReset());
    }

    @Override
    public boolean isSolved() {
        return board.isSolved();
    }

    @Override
    public DifficultyStrategy getDifficulty() {
        return difficulty;
    }

    @Override
    public void setDifficulty(DifficultyStrategy difficulty) {
        this.difficulty = difficulty;
    }
}
