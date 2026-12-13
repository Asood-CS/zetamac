public class AdditiveProblem extends Problem
{
    public AdditiveProblem(int a, int b, boolean inv)
    {
        // Turning a + b into (a + b) - b when inverted, so the answer is a
        super(inv ? a + b : a, b, inv ? a : a + b, inv);
    }
 
    @Override
    public String getPrompt()
    {
        // Showing a minus sign for subtraction and a plus sign for addition
        if (inverted)
        {
            return operandA + " - " + operandB;
        }
        return operandA + " + " + operandB;
    }
}
