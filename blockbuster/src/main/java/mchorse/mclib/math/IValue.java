package mchorse.mclib.math;

public interface IValue
{
    /**
     * Get computed or stored value 
     */
    public IValue get();

    public boolean isNumber();

    public void set(double value);

    public void set(String value);

    public double doubleValue();

    public boolean booleanValue();

    public String stringValue();
}