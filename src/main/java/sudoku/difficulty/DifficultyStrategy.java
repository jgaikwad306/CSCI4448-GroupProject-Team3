package sudoku.difficulty;

import sudoku.model.Board;

import java.util.Random;

//strategy pattern
public interface DifficultyStrategy {
    String getName();
    void removeCells(Board board, Random random);
}
