import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
public class TicTacToeAI {

    private char[] board; // index 1..9 used
    private char currentPlayer; // 'X' or 'O'
    private final Scanner scanner = new Scanner(System.in);
    private final Random random = new Random();

    public TicTacToeAI() {
        board = new char[10]; // ignore index 0
        resetBoard();
    }

    public void start() {
        System.out.println("Welcome to Tic-Tac-Toe (Console) with AI");
        while (true) {
            System.out.println("Choose mode:\n1) Two-player (local)\n2) Single-player vs Computer\n0) Quit");
            String modeInput = scanner.nextLine().trim();
            if (modeInput.equals("0")) break;
            if (modeInput.equals("1")) {
                playTwoPlayer();
            } else if (modeInput.equals("2")) {
                playSinglePlayer();
            } else {
                System.out.println("Invalid choice. Try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    private void playTwoPlayer() {
        resetBoard();
        currentPlayer = 'X';
        while (true) {
            printBoard();
            int move = readMoveLocal();
            if (move == 0) return; // back to menu
            board[move] = currentPlayer;
            if (isWinner(currentPlayer)) {
                printBoard();
                System.out.println("Player " + currentPlayer + " wins!");
                if (!playAgain()) return;
                resetBoard();
                continue;
            }
            if (isBoardFull()) {
                printBoard();
                System.out.println("It's a draw!");
                if (!playAgain()) return;
                resetBoard();
                continue;
            }
            switchPlayer();
        }
    }

    private void playSinglePlayer() {
        resetBoard();
        System.out.println("Choose difficulty: 1) Easy 2) Medium 3) Unbeatable");
        int diff = 1;
        try {
            diff = Integer.parseInt(scanner.nextLine().trim());
        } catch (Exception e) { /* default easy */ }
        if (diff < 1 || diff > 3) diff = 1;

        System.out.println("Do you want to play as X (go first)? (y/n)");
        String asX = scanner.nextLine().trim().toLowerCase();
        char human = asX.equals("y") || asX.equals("yes") ? 'X' : 'O';
        char ai = (human == 'X') ? 'O' : 'X';

        currentPlayer = 'X';

        while (true) {
            printBoard();
            if (currentPlayer == human) {
                int move = readMoveLocal();
                if (move == 0) return; // back to menu
                board[move] = human;
            } else {
                System.out.println("Computer is thinking...");
                int aiMove = selectAIMove(ai, human, diff);
                System.out.println("Computer chooses: " + aiMove);
                board[aiMove] = ai;
            }

            if (isWinner(currentPlayer)) {
                printBoard();
                if (currentPlayer == human) System.out.println("You win! Congratulations!");
                else System.out.println("Computer wins. Try again!");
                if (!playAgain()) return;
                resetBoard();
                currentPlayer = 'X';
                continue;
            }
            if (isBoardFull()) {
                printBoard();
                System.out.println("It's a draw!");
                if (!playAgain()) return;
                resetBoard();
                currentPlayer = 'X';
                continue;
            }
            switchPlayer();
        }
    }

    private int selectAIMove(char ai, char human, int difficulty) {
        List<Integer> moves = availableMoves();
        if (difficulty == 1) {
            // Easy: random
            return moves.get(random.nextInt(moves.size()));
        } else if (difficulty == 2) {
            // Medium: win if possible, block if needed, else random
            // Try winning move
            for (int m : moves) {
                board[m] = ai;
                boolean wins = isWinner(ai);
                board[m] = ' ';
                if (wins) return m;
            }
            // Try block
            for (int m : moves) {
                board[m] = human;
                boolean wouldWin = isWinner(human);
                board[m] = ' ';
                if (wouldWin) return m;
            }
            // Else random
            return moves.get(random.nextInt(moves.size()));
        } else {
            // Unbeatable: Minimax
            int bestScore = Integer.MIN_VALUE;
            int bestMove = moves.get(0);
            for (int m : moves) {
                board[m] = ai;
                int score = minimax(false, ai, human);
                board[m] = ' ';
                if (score > bestScore) {
                    bestScore = score;
                    bestMove = m;
                }
            }
            return bestMove;
        }
    }

    private int minimax(boolean isMaximizing, char ai, char human) {
        if (isWinner(ai)) return 10;
        if (isWinner(human)) return -10;
        if (isBoardFull()) return 0;

        List<Integer> moves = availableMoves();
        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (int m : moves) {
                board[m] = ai;
                int v = minimax(false, ai, human);
                board[m] = ' ';
                best = Math.max(best, v);
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int m : moves) {
                board[m] = human;
                int v = minimax(true, ai, human);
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

    private int readMoveLocal() {
        while (true) {
            System.out.println("Player " + currentPlayer + ", enter your move (1-9) or 0 to return to menu:");
            String s = scanner.nextLine().trim();
            int move;
            try {
                move = Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number between 1 and 9.");
                continue;
            }
            if (move == 0) return 0;
            if (move < 1 || move > 9) {
                System.out.println("Please enter a number between 1 and 9.");
                continue;
            }
            if (board[move] != ' ') {
                System.out.println("That cell is already taken. Try again.");
                continue;
            }
            return move;
        }
    }

    private boolean playAgain() {
        System.out.println("Play again? (y/n)");
        String ans = scanner.nextLine().trim().toLowerCase();
        return ans.equals("y") || ans.equals("yes");
    }

    private void resetBoard() {
        for (int i = 1; i <= 9; i++) board[i] = ' ';
        currentPlayer = 'X';
    }

    private boolean isBoardFull() {
        for (int i = 1; i <= 9; i++) if (board[i] == ' ') return false;
        return true;
    }

    private void switchPlayer() {
        currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
    }

    private boolean isWinner(char p) {
        // rows
        if (match(p,1,2,3)) return true;
        if (match(p,4,5,6)) return true;
        if (match(p,7,8,9)) return true;
        // cols
        if (match(p,1,4,7)) return true;
        if (match(p,2,5,8)) return true;
        if (match(p,3,6,9)) return true;
        // diagonals
        if (match(p,1,5,9)) return true;
        if (match(p,3,5,7)) return true;
        return false;
    }

    private boolean match(char p, int a, int b, int c) {
        return board[a] == p && board[b] == p && board[c] == p;
    }

    private void printBoard() {
        System.out.println();
        System.out.println(" " + printCell(1) + " | " + printCell(2) + " | " + printCell(3));
        System.out.println("---+---+---");
        System.out.println(" " + printCell(4) + " | " + printCell(5) + " | " + printCell(6));
        System.out.println("---+---+---");
        System.out.println(" " + printCell(7) + " | " + printCell(8) + " | " + printCell(9));
        System.out.println();
    }

    private String printCell(int i) {
        return (board[i] == ' ') ? Integer.toString(i) : Character.toString(board[i]);
    }

    public static void main(String[] args) {
        TicTacToeAI game = new TicTacToeAI();
        game.start();
    }
}
