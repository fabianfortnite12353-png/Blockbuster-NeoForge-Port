package mchorse.aperture.camera.curves;

import mchorse.aperture.client.AsmShaderHandler;

public class ShaderSunPathRotationCurve extends ShaderUniform1fCurve
{
    public ShaderSunPathRotationCurve()
    {
        super("sunPathRotation");
    }

    @Override
    public void apply(double value)
    {
        super.apply(value);

        AsmShaderHandler.sunPathRotationSink.accept((float) value);
    }

    @Override
    public void reset()
    {
        super.reset();

        AsmShaderHandler.sunPathRotationSink.accept(AsmShaderHandler.sunPathRotation);
    }
}
