package sudoku.gui;

import sudoku.difficulty.DifficultyStrategy;
import sudoku.difficulty.EasyStrategy;
import sudoku.difficulty.HardStrategy;
import sudoku.difficulty.MediumStrategy;
import sudoku.model.SudokuGame;
import sudoku.observer.GameEvent;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

public class SudokuFrame extends JFrame {
    private final SudokuGame game;
    private final SudokuBoardPanel board;
    private final JComboBox<DifficultyStrategy> difficultyBox = createDifficultyBox();
    private final JLabel timeLabel = new JLabel();
    private final Timer timer = new Timer(1000, e -> tick());
    private int seconds;

    public SudokuFrame(SudokuGame game) {
        super("Sudoku");
        this.game = game;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        board = new SudokuBoardPanel(game);
        selectCurrentDifficulty(difficultyBox, game.getDifficulty());

        JButton newGameButton = new JButton("New Game");
        newGameButton.addActionListener(e -> startNewGame());

        JButton undoButton = new JButton("Undo");
        undoButton.addActionListener(e -> {
            game.undo();
            board.requestFocusInWindow();
        });

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(new JLabel("Difficulty:"));
        toolbar.add(difficultyBox);
        toolbar.add(newGameButton);
        toolbar.add(undoButton);
        toolbar.add(timeLabel);

        setLayout(new BorderLayout());
        add(toolbar, BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);

        game.addObserver(event -> {
            if (event.getType() == GameEvent.Type.BOARD_RESET) {
                restartTimer();
            } else if (event.getType() == GameEvent.Type.GAME_WON) {
                timer.stop();
                SwingUtilities.invokeLater(this::showWinDialog);
            }
        });
        restartTimer();

        pack();
        setLocationRelativeTo(null);
    }

    private void startNewGame() {
        game.setDifficulty((DifficultyStrategy) difficultyBox.getSelectedItem());
        game.newGame();
        board.requestFocusInWindow();
    }

    private void restartTimer() {
        seconds = 0;
        timeLabel.setText("Time: " + formatTime());
        timer.restart();
    }

    private void tick() {
        seconds++;
        timeLabel.setText("Time: " + formatTime());
    }

    private String formatTime() {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    private void showWinDialog() {
        JComboBox<DifficultyStrategy> choice = createDifficultyBox();
        selectCurrentDifficulty(choice, game.getDifficulty());

        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 6));
        panel.add(new JLabel("You win! Your time was " + formatTime() + "."));
        panel.add(new JLabel("Choose a difficulty for the next game:"));
        panel.add(choice);

        int result = JOptionPane.showOptionDialog(this, panel, "You Win!",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
                new String[] {"New Game", "Close"}, "New Game");
        if (result == 0) {
            selectCurrentDifficulty(difficultyBox, (DifficultyStrategy) choice.getSelectedItem());
            startNewGame();
        }
    }

    private static JComboBox<DifficultyStrategy> createDifficultyBox() {
        return new JComboBox<>(new DifficultyStrategy[] {
                new EasyStrategy(), new MediumStrategy(), new HardStrategy()
        });
    }

    private static void selectCurrentDifficulty(JComboBox<DifficultyStrategy> box, DifficultyStrategy current) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).getName().equals(current.getName())) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }
}
