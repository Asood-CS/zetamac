import java.util.*;

public class GameLauncher
{
    private OperandRange addA;
    private OperandRange addB;
    private OperandRange mulA;
    private OperandRange mulB;
    private int score;

    public GameLauncher(OperandRange addA, OperandRange addB,
                        OperandRange mulA, OperandRange mulB)
    {
        this.addA = addA;
        this.addB = addB;
        this.mulA = mulA;
        this.mulB = mulB;
        this.score = 0;
    }

    private Problem nextProblem()
    {
        boolean inv = (Math.random() < 0.5);

        if (Math.random() < 0.5)
        {
            return new AdditiveProblem(addA.pick(), addB.pick(), inv);
        }
        else
        {
            return new MultiplicativeProblem(mulA.pick(), mulB.pick(), inv);
        }
    }

    public void run(int seconds, Scanner input)
    {
        long deadline = System.currentTimeMillis() + seconds * 1000L;

        while (System.currentTimeMillis() < deadline)
        {
            Problem p = nextProblem();
            System.out.print(p.getPrompt() + " = ");

            if (p.isCorrect(input.nextLine()))
            {
                score++;
            }
            else
            {
                System.out.println("  answer was " + p.getAnswer());
            }
        }

        System.out.println("Time. Score: " + score);
    }

    public int getScore()
    {
        return score;
    }

    public static void main(String[] args)
    {
        Scanner input = new Scanner(System.in);

        System.out.print("Input range of first addition operand as x y: ");
        int minAddA = input.nextInt();
        int maxAddA = input.nextInt();

        System.out.print("Input range of second addition operand as x y: ");
        int minAddB = input.nextInt();
        int maxAddB = input.nextInt();

        System.out.print("Input range of first (wide) multiplication operand as x y: ");
        int minMulA = input.nextInt();
        int maxMulA = input.nextInt();

        System.out.print("Input range of second (narrow) multiplication operand as x y: ");
        int minMulB = input.nextInt();
        int maxMulB = input.nextInt();

        input.nextLine();

        GameLauncher game = new GameLauncher(
            new OperandRange(minAddA, maxAddA),
            new OperandRange(minAddB, maxAddB),
            new OperandRange(minMulA, maxMulA),
            new OperandRange(minMulB, maxMulB));

        game.run(120, input);
    }
}