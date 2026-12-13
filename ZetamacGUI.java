/*
Name: Adi Sood, Sina Matian, Kushagara Pasricha
NetID: as22995, sm14572, kp3865
Course: CSCI-UA-0101 (003)
Description: Windowed version of Zetamac with a live countdown, auto-advancing answers and a play again button
Date: 12/13/2026
*/
import java.awt.*;
import javax.swing.*;
import javax.swing.event.*;

public class ZetamacGUI
{
    private OperandRange addA;
    private OperandRange addB;
    private OperandRange mulA;
    private OperandRange mulB;
    private boolean[] operations;
    private ZetamacSettings settings;

    private Problem current;
    private int score;
    private long deadline;

    private JFrame frame;
    private JLabel problemLabel;
    private JLabel scoreLabel;
    private JLabel timerLabel;
    private JTextField answerField;
    private JPanel playAgainRow;
    private Timer timer;

    public ZetamacGUI(int seconds, OperandRange addA, OperandRange addB,
                      OperandRange mulA, OperandRange mulB,
                      boolean[] operations, ZetamacSettings settings)
    {
        this.addA = addA;
        this.addB = addB;
        this.mulA = mulA;
        this.mulB = mulB;
        this.operations = operations;
        this.settings = settings;

        frame = new JFrame("Zetamac");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(4, 1, 10, 10));

        timerLabel = new JLabel("Time: " + seconds, SwingConstants.CENTER);
        timerLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));

        problemLabel = new JLabel("", SwingConstants.CENTER);
        problemLabel.setFont(new Font("SansSerif", Font.BOLD, 40));

        answerField = new JTextField();
        answerField.setFont(new Font("SansSerif", Font.PLAIN, 28));
        answerField.setHorizontalAlignment(JTextField.CENTER);

        // Checking the answer after every keystroke so the user never has to press Enter
        answerField.getDocument().addDocumentListener(new DocumentListener()
        {
            public void insertUpdate(DocumentEvent e)
            {
                SwingUtilities.invokeLater(() -> checkTyped());
            }

            public void removeUpdate(DocumentEvent e)
            {
                SwingUtilities.invokeLater(() -> checkTyped());
            }

            public void changedUpdate(DocumentEvent e)
            {
            }
        });

        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));

        // Creating the play again button, which only appears once the game ends
        JButton playAgainButton = new JButton("Play again");
        playAgainButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        playAgainButton.addActionListener(e -> playAgain());
        playAgainRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        playAgainRow.add(playAgainButton);

        frame.add(timerLabel);
        frame.add(problemLabel);
        frame.add(answerField);
        frame.add(scoreLabel);
        frame.setSize(420, 360);
        frame.setLocationRelativeTo(null);

        score = 0;
        showNextProblem();
        frame.setVisible(true);

        // Starting the clock only once the window is on screen
        deadline = System.currentTimeMillis() + seconds * 1000L;
        timer = new Timer(100, e -> tick());
        timer.start();
    }

    private void tick()
    {
        long remaining = deadline - System.currentTimeMillis();

        // Rounding the remaining time up to whole seconds for the countdown
        if (remaining > 0)
        {
            timerLabel.setText("Time: " + (remaining + 999) / 1000);
        }
        else
        {
            endGame();
        }
    }

    private void endGame()
    {
        // Ending the game only once, even if the timer and a keystroke both trigger it
        if (!timer.isRunning())
        {
            return;
        }

        timer.stop();
        timerLabel.setText("Time: 0");
        problemLabel.setText("Time!");
        scoreLabel.setText("Final score: " + score);

        // Swapping the answer box for the play again button
        frame.remove(answerField);
        frame.add(playAgainRow, 2);
        frame.revalidate();
        frame.repaint();
    }

    private void playAgain()
    {
        // Closing this round and returning to the settings screen
        frame.dispose();
        settings.showSettings();
    }

    private void checkTyped()
    {
        // Ignoring answers typed after time runs out
        if (System.currentTimeMillis() >= deadline)
        {
            endGame();
            return;
        }

        // Moving to the next problem as soon as the correct answer is typed
        if (current.isCorrect(answerField.getText()))
        {
            score++;
            scoreLabel.setText("Score: " + score);
            showNextProblem();
        }
    }

    private Problem nextProblem()
    {
        // Picking random operations until an enabled one is found (0 add, 1 sub, 2 mul, 3 div)
        int op;
        do
        {
            op = (int)(Math.random() * operations.length);
        } while (!operations[op]);

        // Subtraction and division are the inverted versions of addition and multiplication
        if (op < 2)
        {
            return new AdditiveProblem(addA.pick(), addB.pick(), op == 1);
        }
        else
        {
            return new MultiplicativeProblem(mulA.pick(), mulB.pick(), op == 3);
        }
    }

    private void showNextProblem()
    {
        current = nextProblem();
        problemLabel.setText(current.getPrompt() + " = ?");
        answerField.setText("");
    }

    public int getScore()
    {
        return score;
    }

    public static void main(String[] args)
    {
        // Opening the settings screen first
        SwingUtilities.invokeLater(() -> new ZetamacSettings());
    }
}
