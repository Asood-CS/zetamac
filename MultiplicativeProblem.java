
public class MultiplicativeProblem extends Problem
{
    public MultiplicativeProblem(int a, int b, boolean inv)
    {
        super(inv ? a * b : a, b, inv ? a : a * b, inv);
    }
 
    @Override
    public String getPrompt()
    {
        if (inverted)
        {
            return operandA + " / " + operandB;
        }
        return operandA + " * " + operandB;
    }
}
 