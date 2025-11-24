// TicTacToeGUI.java
// A Swing GUI for Tic-Tac-Toe with AI (Easy / Medium / Unbeatable)
// Single-file application. Compile with `javac TicTacToeGUI.java` and run `java TicTacToeGUI`.

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TicTacToeGUI extends JFrame {
    private final JButton[] cells = new JButton[10]; // 1..9
    private final char[] board = new char[10];
    private char human = 'X';
    private char ai = 'O';
    private char currentPlayer = 'X';

    private final JComboBox<String> modeCombo;
    private final JComboBox<String> diffCombo;
    private final JButton newGameButton;
    private final JLabel statusLabel;
    private final JLabel scoreLabel;

    private int humanScore = 0;
    private int aiScore = 0;
    private int draws = 0;

    private final Random random = new Random();

    public TicTacToeGUI() {
        setTitle("Tic-Tac-Toe — GUI (with AI)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Top panel: controls
        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        top.setBorder(new EmptyBorder(8,8,0,8));

        modeCombo = new JComboBox<>(new String[]{"Two-player (Local)", "Single-player (You vs Computer)"});
        diffCombo = new JComboBox<>(new String[]{"Easy", "Medium", "Unbeatable"});
        newGameButton = new JButton("New Game");
        statusLabel = new JLabel("Welcome! Choose mode and press New Game.");
        scoreLabel = new JLabel(scoreText());

        top.add(new JLabel("Mode:"));
        top.add(modeCombo);
        top.add(new JLabel("Difficulty:"));
        top.add(diffCombo);
        top.add(newGameButton);

        // Center: board
        JPanel boardPanel = new JPanel(new GridLayout(3,3,6,6));
        boardPanel.setBorder(new EmptyBorder(8,8,8,8));
        boardPanel.setBackground(Color.DARK_GRAY);

        Font cellFont = new Font(Font.SANS_SERIF, Font.BOLD, 36);
        for (int i = 1; i <= 9; i++) {
            JButton b = new JButton(" ");
            b.setFocusPainted(false);
            b.setFont(cellFont);
            b.setBackground(Color.WHITE);
            int idx = i;
            b.addActionListener(e -> onCellClicked(idx));
            cells[i] = b;
            boardPanel.add(b);
        }

        // Bottom: status + score
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(new EmptyBorder(0,8,8,8));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(scoreLabel, BorderLayout.SOUTH);

        // Assemble
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(boardPanel, BorderLayout.CENTER);
        getContentPane().add(bottom, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);

        // Initialize
        resetBoard();
        hookActions();
    }

    private void hookActions() {
        newGameButton.addActionListener(e -> startNewGame());

        modeCombo.addActionListener(e -> {
            boolean single = modeCombo.getSelectedIndex() == 1;
            diffCombo.setEnabled(single);
        });
    }

    private void startNewGame() {
        // Ask who goes first if single player
        resetBoard();
        scoreLabel.setText(scoreText());
        statusLabel.setText("Game started — " + (modeCombo.getSelectedIndex()==1 ? "Single-player" : "Two-player"));

        if (modeCombo.getSelectedIndex() == 1) {
            // single-player: choose whether human is X
            int option = JOptionPane.showConfirmDialog(this, "Do you want to play first (X)?", "Play order", JOptionPane.YES_NO_OPTION);
            human = (option == JOptionPane.YES_OPTION) ? 'X' : 'O';
            ai = (human == 'X') ? 'O' : 'X';
            currentPlayer = 'X';
            // if AI goes first
            if (currentPlayer == ai) doAIMove();
        } else {
            human = 'X'; ai = 'O';
            currentPlayer = 'X';
        }
        updateBoardUI();
    }

    private void onCellClicked(int pos) {
        if (board[pos] != ' ') return; // occupied
        if (modeCombo.getSelectedIndex() == 1) {
            // single-player: only allow human to play when it's their turn
            if (currentPlayer != human) return;
            board[pos] = human;
            updateBoardUI();
            if (checkGameEnd()) return;
            currentPlayer = ai;
            doAIMove();
        } else {
            // two-player mode
            board[pos] = currentPlayer;
            updateBoardUI();
            if (checkGameEnd()) return;
            currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
            statusLabel.setText("Player " + currentPlayer + "'s turn");
        }
    }

    private void doAIMove() {
        statusLabel.setText("Computer is thinking...");
        // use SwingWorker to avoid freezing UI
        SwingWorker<Integer, Void> worker = new SwingWorker<>() {
            @Override
            protected Integer doInBackground() {
                try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                int difficulty = diffCombo.getSelectedIndex() + 1; // 1..3
                return selectAIMove(ai, human, difficulty);
            }

            @Override
            protected void done() {
                try {
                    int move = get();
                    if (move >= 1 && move <= 9 && board[move] == ' ') {
                        board[move] = ai;
                        updateBoardUI();
                        if (checkGameEnd()) return;
                        currentPlayer = human;
                        statusLabel.setText("Your turn (" + human + ")");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private boolean checkGameEnd() {
        if (isWinner(human)) {
            statusLabel.setText("You (" + human + ") win!");
            humanScore++;
            scoreLabel.setText(scoreText());
            highlightWinningCells(human);
            offerPlayAgain();
            return true;
        }
        if (isWinner(ai)) {
            statusLabel.setText("Computer (" + ai + ") wins!");
            aiScore++;
            scoreLabel.setText(scoreText());
            highlightWinningCells(ai);
            offerPlayAgain();
            return true;
        }
        if (isBoardFull()) {
            statusLabel.setText("It's a draw!");
            draws++;
            scoreLabel.setText(scoreText());
            offerPlayAgain();
            return true;
        }
        return false;
    }

    private void offerPlayAgain() {
        int r = JOptionPane.showConfirmDialog(this, "Play again?", "Game Over", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) startNewGame();
    }

    private void highlightWinningCells(char p) {
        // highlight the three cells that formed the win
        int[][] lines = {{1,2,3},{4,5,6},{7,8,9},{1,4,7},{2,5,8},{3,6,9},{1,5,9},{3,5,7}};
        for (int[] line : lines) {
            if (board[line[0]]==p && board[line[1]]==p && board[line[2]]==p) {
                for (int i=0;i<3;i++) cells[line[i]] .setBackground(Color.YELLOW);
            }
        }
    }

    private void resetBoard() {
        for (int i = 1; i <= 9; i++) board[i] = ' ';
        currentPlayer = 'X';
        for (int i = 1; i <= 9; i++) {
            cells[i].setText(" ");
            cells[i].setBackground(Color.WHITE);
        }
        statusLabel.setText("Ready");
    }

    private void updateBoardUI() {
        for (int i = 1; i <= 9; i++) {
            cells[i].setText(board[i] == ' ' ? "" : String.valueOf(board[i]));
        }
    }

    private String scoreText() {
        return String.format("Score — You: %d   Computer: %d   Draws: %d", humanScore, aiScore, draws);
    }

    // -------------- Game logic (same as console version) ----------------
    private int selectAIMove(char aiChar, char humanChar, int difficulty) {
        List<Integer> moves = availableMoves();
        if (moves.isEmpty()) return 1;
        if (difficulty == 1) {
            return moves.get(random.nextInt(moves.size()));
        } else if (difficulty == 2) {
            // win if possible
            for (int m : moves) {
                board[m] = aiChar;
                boolean wins = isWinner(aiChar);
                board[m] = ' ';
                if (wins) return m;
            }
            // block
            for (int m : moves) {
                board[m] = humanChar;
                boolean wouldWin = isWinner(humanChar);
                board[m] = ' ';
                if (wouldWin) return m;
            }
            return moves.get(random.nextInt(moves.size()));
        } else {
            int bestScore = Integer.MIN_VALUE;
            int bestMove = moves.get(0);
            for (int m : moves) {
                board[m] = aiChar;
                int score = minimax(false, aiChar, humanChar, 0);
                board[m] = ' ';
                if (score > bestScore) {
                    bestScore = score;
                    bestMove = m;
                }
            }
            return bestMove;
        }
    }

    private int minimax(boolean isMaximizing, char aiChar, char humanChar, int depth) {
        if (isWinner(aiChar)) return 10 - depth;
        if (isWinner(humanChar)) return -10 + depth;
        if (isBoardFull()) return 0;

        List<Integer> moves = availableMoves();
        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (int m : moves) {
                board[m] = aiChar;
                int v = minimax(false, aiChar, humanChar, depth + 1);
                board[m] = ' ';
                best = Math.max(best, v);
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int m : moves) {
                board[m] = humanChar;
                int v = minimax(true, aiChar, humanChar, depth + 1);
                board[m] = ' ';
                best = Math.min(best, v);
            }
            return best;
        }
    }

    private List<Integer> availableMoves() {
        List<Integer> moves = new ArrayList<>();
        for (int i = 1; i <= 9; i++) if (board[i] == ' ') moves.add(i);
        return moves;
    }

    private int readMoveLocalConsole() {
        return 0; // unused in GUI
    }

    private boolean isBoardFull() {
        for (int i = 1; i <= 9; i++) if (board[i] == ' ') return false;
        return true;
    }

    private boolean isWinner(char p) {
        if (match(p,1,2,3)) return true;
        if (match(p,4,5,6)) return true;
        if (match(p,7,8,9)) return true;
        if (match(p,1,4,7)) return true;
        if (match(p,2,5,8)) return true;
        if (match(p,3,6,9)) return true;
        if (match(p,1,5,9)) return true;
        if (match(p,3,5,7)) return true;
        return false;
    }

    private boolean match(char p, int a, int b, int c) {
        return board[a] == p && board[b] == p && board[c] == p;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TicTacToeGUI gui = new TicTacToeGUI();
            gui.setVisible(true);
        });
    }
}
