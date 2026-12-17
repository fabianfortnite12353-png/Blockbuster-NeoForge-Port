package mchorse.blockbuster.client.render;

import mchorse.mclib.utils.Interpolations;

public final class GunProjectileRenderMath
{
    private GunProjectileRenderMath()
    {}

    public static float envelopeScale(int ticksExisted, float partialTicks, int lifeSpan, int fadeIn, int fadeOut, boolean vanish, int vanishDelay)
    {
        float timer = ticksExisted + partialTicks;
        float clamped = timer > lifeSpan ? lifeSpan : timer;
        float scale = Interpolations.envelope(clamped, 0, fadeIn, lifeSpan - fadeOut, lifeSpan);

        if (vanish && vanishDelay > 0)
        {
            scale = Interpolations.envelope(vanishDelay - partialTicks, 0, fadeOut, vanishDelay, vanishDelay);
        }

        return scale;
    }

    public static float jitter(int entityId)
    {
        return (entityId % 100) / 10000F;
    }

    public static float scale(int entityId, int ticksExisted, float partialTicks, int lifeSpan, int fadeIn, int fadeOut, boolean vanish, int vanishDelay)
    {
        return envelopeScale(ticksExisted, partialTicks, lifeSpan, fadeIn, fadeOut, vanish, vanishDelay) + jitter(entityId);
    }

    public static float interpolate(float prev, float cur, float partialTicks)
    {
        return prev + (cur - prev) * partialTicks;
    }

    public static float yawAngle(float prevYaw, float yaw, float partialTicks)
    {
        return interpolate(prevYaw, yaw, partialTicks);
    }

    public static float pitchAngle(float prevPitch, float pitch, float partialTicks)
    {
        return -interpolate(prevPitch, pitch, partialTicks) + 90;
    }
}
