package sudoku.model;

//command pattern
public interface Command {
    void execute();
    void undo();
}
