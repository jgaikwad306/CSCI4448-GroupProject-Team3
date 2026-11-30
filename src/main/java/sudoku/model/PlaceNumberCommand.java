package sudoku.model;

public class PlaceNumberCommand implements Command {
    private final Board board;
    private final int row;
    private final int col;
    private final int value;

    public PlaceNumberCommand(Board board, int row, int col, int value) {
        this.board = board;
        this.row = row;
        this.col = col;
        this.value = value;
    }

    @Override
    public void execute() {
        board.setValue(row, col, value);
    }

    @Override
    public void undo() {
        board.clear(row, col);
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
}
