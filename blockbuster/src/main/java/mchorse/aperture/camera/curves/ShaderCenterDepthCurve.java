package mchorse.aperture.camera.curves;

import java.util.function.IntSupplier;

public class ShaderCenterDepthCurve extends ShaderUniform1fCurve
{
    public static IntSupplier renderDistance = () -> 12;

    public ShaderCenterDepthCurve()
    {
        super("centerDepthSmooth");
    }

    @Override
    public void apply(double value)
    {
        double near = 0.05;
        double far = renderDistance.getAsInt() * 32;

        far *= 0.95F;

        if (far < 173F)
        {
            far = 173F;
        }

        double depth = ((far + near) * value - 2 * near * far) / value / (far - near) * 0.5 + 0.5;

        super.apply(depth);
    }
}
