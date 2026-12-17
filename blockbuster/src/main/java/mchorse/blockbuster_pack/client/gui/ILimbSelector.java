package mchorse.blockbuster_pack.client.gui;

public interface ILimbSelector
{
    public void setLimb(String limb);

    public static void select(Object delegate, String limb)
    {
        if (delegate instanceof ILimbSelector)
        {
            try
            {
                ((ILimbSelector) delegate).setLimb(limb);
            }
            catch (Exception e)
            {
            }
        }
    }
}
