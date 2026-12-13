public abstract class Problem
{
    protected int operandA;
    protected int operandB;
    protected int answer;
    protected boolean inverted;
 
    protected Problem(int a, int b, int answer, boolean inv)
    {
        operandA = a;
        operandB = b;
        this.answer = answer;
        inverted = inv;
    }
 
    // Each subclass decides how its problem is displayed
    public abstract String getPrompt();
 
    public int getAnswer()
    {
        return answer;
    }
 
    public boolean isCorrect(String input)
    {
        // Treating anything that isn't a whole number as a wrong answer
        try
        {
            return Integer.parseInt(input.trim()) == answer;
        }
        catch (Exception e)
        {
            return false;
        }
    }
}
