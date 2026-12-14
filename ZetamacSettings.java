import java.awt.*;
import javax.swing.*;

public class ZetamacSettings
{
    // Declaring constants
    // A duration of 0 means practice mode, which has no timer
    private static final int[] DURATIONS = {30, 60, 120, 300, 600, 0};

    private JFrame frame;
    private JCheckBox addBox, subBox, mulBox, divBox;
    private JTextField addAMin, addAMax, addBMin, addBMax;
    private JTextField mulAMin, mulAMax, mulBMin, mulBMax;
    private JComboBox<String> durationBox;
    private JLabel errorLabel;

    public ZetamacSettings()
    {
        frame = new JFrame("Zetamac");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(7, 1, 5, 5));
        ((JComponent) frame.getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Creating one checkbox per operation, all ticked by default like real Zetamac
        addBox = checkBox("Addition");
        subBox = checkBox("Subtraction");
        mulBox = checkBox("Multiplication");
        divBox = checkBox("Division");

        // Filling in the standard Zetamac ranges
        addAMin = numberField(2);
        addAMax = numberField(100);
        addBMin = numberField(2);
        addBMax = numberField(100);
        mulAMin = numberField(2);
        mulAMax = numberField(100);
        mulBMin = numberField(2);
        mulBMax = numberField(12);

        // Building the duration dropdown with 120 seconds selected
        durationBox = new JComboBox<>();
        for (int d : DURATIONS)
        {
            durationBox.addItem(d == 0 ? "Practice (no timer)" : d + " seconds");
        }
        durationBox.setSelectedItem("120 seconds");
        durationBox.setFont(new Font("SansSerif", Font.PLAIN, 16));

        JPanel durationRow = row();
        durationRow.add(textLabel("Duration:"));
        durationRow.add(durationBox);

        JButton startButton = new JButton("Start");
        startButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        startButton.addActionListener(e -> start());

        // Creating the button that opens the score history for the chosen round length
        JButton historyButton = new JButton("History");
        historyButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        historyButton.addActionListener(e -> showHistory());

        JPanel startRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        startRow.add(startButton);
        startRow.add(historyButton);

        errorLabel = new JLabel("", SwingConstants.CENTER);
        errorLabel.setForeground(Color.RED);
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));

        frame.add(rangeRow(addBox, addAMin, addAMax, "+", addBMin, addBMax));
        frame.add(reverseRow(subBox, "Addition problems in reverse."));
        frame.add(rangeRow(mulBox, mulAMin, mulAMax, "×", mulBMin, mulBMax));
        frame.add(reverseRow(divBox, "Multiplication problems in reverse."));
        frame.add(durationRow);
        frame.add(startRow);
        frame.add(errorLabel);

        // Letting Enter press the Start button
        frame.getRootPane().setDefaultButton(startButton);
        frame.setSize(640, 400);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // Bringing the settings screen back with the previous choices still filled in
    public void showSettings()
    {
        frame.setVisible(true);
    }

    private JCheckBox checkBox(String text)
    {
        JCheckBox box = new JCheckBox(text, true);
        box.setFont(new Font("SansSerif", Font.BOLD, 16));
        box.setPreferredSize(new Dimension(150, 30));
        return box;
    }

    private JTextField numberField(int value)
    {
        JTextField field = new JTextField(String.valueOf(value), 3);
        field.setFont(new Font("SansSerif", Font.PLAIN, 16));
        field.setHorizontalAlignment(JTextField.CENTER);
        return field;
    }

    private JLabel textLabel(String text)
    {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 16));
        return label;
    }

    private JPanel row()
    {
        return new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 5));
    }

    // Laying out a row in the form "Range: (a to b) op (c to d)"
    private JPanel rangeRow(JCheckBox box, JTextField aMin, JTextField aMax, String op,
                            JTextField bMin, JTextField bMax)
    {
        JPanel row = row();
        row.add(box);
        row.add(textLabel("Range: ("));
        row.add(aMin);
        row.add(textLabel("to"));
        row.add(aMax);
        row.add(textLabel(") " + op + " ("));
        row.add(bMin);
        row.add(textLabel("to"));
        row.add(bMax);
        row.add(textLabel(")"));
        return row;
    }

    // Laying out a row for an operation that reuses another operation's ranges
    private JPanel reverseRow(JCheckBox box, String text)
    {
        JPanel row = row();
        row.add(box);
        row.add(textLabel(text));
        return row;
    }

    private void showHistory()
    {
        int seconds = DURATIONS[durationBox.getSelectedIndex()];

        // Practice rounds are not saved, so they have no history
        if (seconds == 0)
        {
            errorLabel.setText("Practice rounds aren't saved. Pick a timed round length to see its history.");
            return;
        }

        errorLabel.setText("");
        ScoreHistory.showHistory(seconds);
    }

    private void start()
    {
        boolean[] operations = {addBox.isSelected(), subBox.isSelected(),
                                mulBox.isSelected(), divBox.isSelected()};

        // Checking that at least one operation is ticked
        if (!operations[0] && !operations[1] && !operations[2] && !operations[3])
        {
            errorLabel.setText("Select at least one operation.");
            return;
        }

        JTextField[] fields = {addAMin, addAMax, addBMin, addBMax, mulAMin, mulAMax, mulBMin, mulBMax};
        int[] v = new int[fields.length];

        // Reading every range box as a whole number
        for (int i = 0; i < fields.length; i++)
        {
            try
            {
                v[i] = Integer.parseInt(fields[i].getText().trim());
            }
            catch (NumberFormatException e)
            {
                errorLabel.setText("Ranges must be whole numbers.");
                return;
            }
        }

        // Checking that each range goes from low to high
        for (int i = 0; i < v.length; i += 2)
        {
            if (v[i] > v[i + 1])
            {
                errorLabel.setText("The first number of a range can't be bigger than the second.");
                return;
            }
        }

        // Preventing division by zero when division is ticked
        if (operations[3] && v[6] <= 0 && v[7] >= 0)
        {
            errorLabel.setText("The second multiplication range can't include 0 when division is on.");
            return;
        }

        // Hiding the settings screen so its choices are kept for the next round
        errorLabel.setText("");
        int seconds = DURATIONS[durationBox.getSelectedIndex()];
        new ZetamacGUI(seconds,
            new OperandRange(v[0], v[1]),
            new OperandRange(v[2], v[3]),
            new OperandRange(v[4], v[5]),
            new OperandRange(v[6], v[7]),
            operations, this);
        frame.setVisible(false);
    }
}
