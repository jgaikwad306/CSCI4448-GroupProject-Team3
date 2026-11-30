package sudoku.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sudoku.observer.GameEvent;
import sudoku.observer.RecordingObserver;

import static org.junit.jupiter.api.Assertions.*;

class SudokuGameImplTest {
    private static final String PUZZLE =
            "530070000" +
            "600195000" +
            "098000060" +
            "800060003" +
            "400803001" +
            "700020006" +
            "060000280" +
            "000419005" +
            "000080079";

    private SudokuGame game;
    private RecordingObserver observer;

    @BeforeEach
    void setUp() {
        game = new SudokuGameBuilder().puzzle(PUZZLE).build();
        observer = new RecordingObserver();
        game.addObserver(observer);
    }

    @Test
    void givenCellCannotBeChanged() {
        game.setValue(0, 0, 9);

        assertEquals(5, game.getValue(0, 0));
        assertEquals(GameEvent.Type.INVALID_MOVE, observer.lastEvent().getType());
    }

    @Test
    void duplicateInRowIsAConflict() {
        game.setValue(0, 2, 5);

        assertTrue(game.hasConflict(0, 2));
        assertEquals(GameEvent.Type.CELL_CHANGED, observer.lastEvent().getType());
    }

    @Test
    void filledCellIsLocked() {
        game.setValue(0, 2, 4);
        game.setValue(0, 2, 1);

        assertEquals(4, game.getValue(0, 2));
        assertEquals(GameEvent.Type.INVALID_MOVE, observer.lastEvent().getType());
    }

    @Test
    void undoClearsLastMove() {
        game.setValue(0, 2, 4);
        game.setValue(0, 3, 6);

        game.undo();

        assertEquals(4, game.getValue(0, 2));
        assertEquals(SudokuGame.EMPTY, game.getValue(0, 3));
        assertTrue(game.canUndo());
    }

    @Test
    void undoWithNoMovesDoesNothing() {
        game.undo();

        assertFalse(game.canUndo());
        assertNull(observer.lastEvent());
    }

    @Test
    void newGameClearsHistoryAndResetsBoard() {
        game.setValue(0, 2, 4);

        game.newGame();

        assertFalse(game.canUndo());
        assertEquals(SudokuGame.EMPTY, game.getValue(0, 2));
        assertTrue(game.isGiven(0, 0));
        assertFalse(game.isSolved());
        assertEquals(GameEvent.Type.BOARD_RESET, observer.lastEvent().getType());
    }

    @Test
    void eraseClearsEntryAndUndoBringsItBack() {
        game.setValue(0, 2, 4);
        game.setValue(0, 2, SudokuGame.EMPTY);
        assertEquals(SudokuGame.EMPTY, game.getValue(0, 2));

        game.undo();
        assertEquals(4, game.getValue(0, 2));
    }

    @Test
    void givenCellCannotBeErased() {
        game.setValue(0, 0, SudokuGame.EMPTY);

        assertEquals(5, game.getValue(0, 0));
        assertEquals(GameEvent.Type.INVALID_MOVE, observer.lastEvent().getType());
    }
}
