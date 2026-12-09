
public class AdditiveProblem extends Problem
{
    public AdditiveProblem(int a, int b, boolean inv)
    {
        super(inv ? a + b : a, b, inv ? a : a + b, inv);
    }
 
    @Override
    public String getPrompt()
    {
        if (inverted)
        {
            return operandA + " - " + operandB;
        }
        return operandA + " + " + operandB;
    }
}
 