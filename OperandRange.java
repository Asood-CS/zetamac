
public class OperandRange
{
    private int min;
    private int max;
 
    public OperandRange(int min, int max)
    {
        this.min = min;
        this.max = max;
    }
 
    public int pick()
    {
        return min + (int)(Math.random() * (max - min + 1));
    }
}
 