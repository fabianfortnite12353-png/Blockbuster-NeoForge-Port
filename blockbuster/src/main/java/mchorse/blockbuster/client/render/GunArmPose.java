package mchorse.blockbuster.client.render;

public final class GunArmPose
{
    private GunArmPose()
    {}

    public static boolean shouldUseShootingPose(boolean alwaysArmsShootingPose, boolean enableArmsShootingPose, boolean shootKeyDown)
    {
        if (alwaysArmsShootingPose)
        {
            return true;
        }

        return enableArmsShootingPose && shootKeyDown;
    }
}
