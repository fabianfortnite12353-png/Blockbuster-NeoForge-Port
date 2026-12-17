package mchorse.aperture.camera.curves;

import mchorse.mclib.client.gui.utils.keys.IKey;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

public class BrightnessCurve extends AbstractCurve
{
    public static DoubleSupplier gammaGetter = () -> 1.0;

    public static DoubleConsumer gammaSetter = (value) -> {};

    public float brightness = (float) gammaGetter.getAsDouble();

    @Override
    public String getTranslatedName()
    {
        return IKey.lang("options.gamma").get();
    }

    @Override
    public void apply(double value)
    {
        gammaSetter.accept(value);
    }

    @Override
    public void reset()
    {
        gammaSetter.accept(this.brightness);
    }
}
