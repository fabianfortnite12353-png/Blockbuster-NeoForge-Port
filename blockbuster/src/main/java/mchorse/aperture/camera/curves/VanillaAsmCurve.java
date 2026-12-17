package mchorse.aperture.camera.curves;

import mchorse.aperture.client.AsmRenderingHandler;
import mchorse.aperture.client.AsmRenderingHandler.Curve;
import mchorse.mclib.client.gui.utils.keys.IKey;

public class VanillaAsmCurve extends AbstractCurve
{
    public final Curve curve;

    public VanillaAsmCurve(Curve curve)
    {
        this.curve = curve;
    }

    @Override
    public String getTranslatedName()
    {
        return IKey.lang("aperture.gui.curves." + this.convertTranslateKey(this.curve.name())).get();
    }

    @Override
    public void apply(double value)
    {
        AsmRenderingHandler.values.put(this.curve, value);
    }

    @Override
    public void reset()
    {
        AsmRenderingHandler.values.remove(this.curve);
    }
}
