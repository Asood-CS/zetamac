import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
import javax.swing.*;

public class ScoreHistory
{
    // Declaring constants
    private static final String FILE_NAME = "scores.csv";
    private static final int CHART_ROUNDS = 20;

    // Adding one line to the file in the form date,seconds,score
    public static void saveScore(int seconds, int score)
    {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME, true)))
        {
            out.println(LocalDate.now() + "," + seconds + "," + score);
        }
        catch (IOException e)
        {
            System.out.println("Could not save the score: " + e.getMessage());
        }
    }

    // Reading every saved round of the given length, oldest first
    // Each entry holds {day number, score}, where the day number counts days since 1970
    private static ArrayList<long[]> readRounds(int seconds)
    {
        ArrayList<long[]> rounds = new ArrayList<>();
        File file = new File(FILE_NAME);

        if (!file.exists())
        {
            return rounds;
        }

        try (Scanner in = new Scanner(file))
        {
            while (in.hasNextLine())
            {
                String[] parts = in.nextLine().split(",");

                // Skipping any line that is damaged or for a different round length
                try
                {
                    if (parts.length == 3 && Integer.parseInt(parts[1]) == seconds)
                    {
                        long day = LocalDate.parse(parts[0]).toEpochDay();
                        rounds.add(new long[] {day, Integer.parseInt(parts[2])});
                    }
                }
                catch (Exception e)
                {
                }
            }
        }
        catch (IOException e)
        {
            System.out.println("Could not read the scores: " + e.getMessage());
        }

        return rounds;
    }

    // Finding the best score for a round length, or 0 if there are no rounds yet
    public static int bestScore(int seconds)
    {
        int best = 0;
        for (long[] round : readRounds(seconds))
        {
            best = Math.max(best, (int) round[1]);
        }
        return best;
    }

    // Working out the average score between two days, or -1 if there were no rounds
    private static double average(ArrayList<long[]> rounds, long fromDay, long toDay)
    {
        long total = 0;
        int count = 0;
        for (long[] round : rounds)
        {
            if (round[0] >= fromDay && round[0] <= toDay)
            {
                total += round[1];
                count++;
            }
        }
        return (count == 0) ? -1 : (double) total / count;
    }

    // Opening a window with the chart and weekly averages for one round length
    public static void showHistory(int seconds)
    {
        ArrayList<long[]> rounds = readRounds(seconds);

        JFrame frame = new JFrame("Score history");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Last " + CHART_ROUNDS + " rounds of " + seconds + " seconds",
                                  SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));

        // Keeping only the most recent rounds for the chart
        int start = Math.max(0, rounds.size() - CHART_ROUNDS);
        int[] recent = new int[rounds.size() - start];
        for (int i = 0; i < recent.length; i++)
        {
            recent[i] = (int) rounds.get(start + i)[1];
        }

        // Comparing the last 7 days with the 7 days before that
        long today = LocalDate.now().toEpochDay();
        double thisWeek = average(rounds, today - 6, today);
        double lastWeek = average(rounds, today - 13, today - 7);

        String summary;
        if (rounds.isEmpty())
        {
            summary = "No rounds of this length yet. Play one to start your history!";
        }
        else if (thisWeek < 0)
        {
            summary = "No rounds in the last 7 days.  Best ever: " + bestScore(seconds);
        }
        else if (lastWeek < 0)
        {
            summary = String.format("Average this week: %.0f  ·  Best ever: %d",
                                    thisWeek, bestScore(seconds));
        }
        else
        {
            String direction = (thisWeek >= lastWeek) ? "up" : "down";
            summary = String.format("Average this week: %.0f (%s from %.0f last week)",
                                    thisWeek, direction, lastWeek);
        }

        JLabel summaryLabel = new JLabel(summary, SwingConstants.CENTER);
        summaryLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

        frame.add(title, BorderLayout.NORTH);
        frame.add(new ChartPanel(recent), BorderLayout.CENTER);
        frame.add(summaryLabel, BorderLayout.SOUTH);
        ((JComponent) frame.getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 15, 10));
        frame.setSize(560, 400);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // Drawing a simple line chart of scores, one point per round
    private static class ChartPanel extends JPanel
    {
        private int[] scores;

        public ChartPanel(int[] scores)
        {
            this.scores = scores;
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g)
        {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int left = 45, right = 20, top = 15, bottom = 30;
            int w = getWidth() - left - right;
            int h = getHeight() - top - bottom;

            // Drawing the two axes
            g2.setColor(Color.GRAY);
            g2.drawLine(left, top, left, top + h);
            g2.drawLine(left, top + h, left + w, top + h);

            if (scores.length == 0)
            {
                return;
            }

            // Scaling the y-axis from 0 up to the highest score shown
            int max = 1;
            for (int s : scores)
            {
                max = Math.max(max, s);
            }

            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString("0", left - 20, top + h + 4);
            g2.drawString(String.valueOf(max), left - 35, top + 10);
            g2.drawString("oldest", left, top + h + 20);
            g2.drawString("newest", left + w - 40, top + h + 20);

            // Working out where each round's point goes
            int[] xs = new int[scores.length];
            int[] ys = new int[scores.length];
            for (int i = 0; i < scores.length; i++)
            {
                xs[i] = (scores.length == 1) ? left + w / 2 : left + i * w / (scores.length - 1);
                ys[i] = top + h - scores[i] * h / max;
            }

            // Joining the points with a line, then drawing a dot on each one
            g2.setColor(new Color(40, 100, 200));
            g2.setStroke(new BasicStroke(2));
            g2.drawPolyline(xs, ys, scores.length);
            for (int i = 0; i < scores.length; i++)
            {
                g2.fillOval(xs[i] - 4, ys[i] - 4, 8, 8);
            }
        }
    }
}
