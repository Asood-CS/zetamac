public class MultiplicativeProblem extends Problem
{
    public MultiplicativeProblem(int a, int b, boolean inv)
    {
        // Turning a * b into (a * b) / b when inverted, so the answer is a whole number
        super(inv ? a * b : a, b, inv ? a : a * b, inv);
    }
 
    @Override
    public String getPrompt()
    {
        // Showing a division sign for division and a times sign for multiplication
        if (inverted)
        {
            return operandA + " / " + operandB;
        }
        return operandA + " * " + operandB;
    }
}
