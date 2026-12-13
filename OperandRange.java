public class OperandRange
{
    private int min;
    private int max;
 
    public OperandRange(int min, int max)
    {
        this.min = min;
        this.max = max;
    }
 
    // Picking a random whole number between min and max, inclusive
    public int pick()
    {
        return min + (int)(Math.random() * (max - min + 1));
    }
}
