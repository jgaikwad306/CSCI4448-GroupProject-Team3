package sudoku.model;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    void filledBoardIsSolved() {
        Board board = new Board();
        assertTrue(SudokuSolver.fillRandomly(board, new Random(1)));

        assertTrue(board.isSolved());
        assertEquals(1, SudokuSolver.countSolutions(board, 2));
    }

    @Test
    void clearedCellIsEmpty() {
        Board board = new Board();
        board.setValue(4, 4, 7);
        board.clear(4, 4);

        assertTrue(board.isEmpty(4, 4));
        assertFalse(board.isSolved());
    }

    @Test
    void lockedCellCannotChange() {
        Board board = new Board();
        board.setValue(0, 0, 3);
        board.lockFilledCells();

        assertTrue(board.isGiven(0, 0));
        assertThrows(IllegalStateException.class, () -> board.setValue(0, 0, 4));
    }

    @Test
    void badPuzzleStringIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Board.fromString("123"));
    }

    @Test
    void commandExecutesAndUndoes() {
        Board board = new Board();
        Command command = new PlaceNumberCommand(board, 2, 3, 8);

        command.execute();
        assertEquals(8, board.getValue(2, 3));

        command.undo();
        assertTrue(board.isEmpty(2, 3));
    }
}
