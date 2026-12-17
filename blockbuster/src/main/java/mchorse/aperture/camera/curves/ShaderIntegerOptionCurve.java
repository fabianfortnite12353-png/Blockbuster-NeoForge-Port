package mchorse.aperture.camera.curves;

import mchorse.aperture.camera.CurveManager;
import mchorse.aperture.client.AsmShaderHandler;

public class ShaderIntegerOptionCurve extends ShaderUniform1iCurve
{
    public final String id;

    public ShaderIntegerOptionCurve(String id)
    {
        super(AsmShaderHandler.uniformPrefix + id);
        this.id = id;
    }

    @Override
    public String getTranslatedName()
    {
        CurveManager.ShaderOption option = CurveManager.findOption(this.id);

        if (option != null && !this.id.equals(option.displayName()))
        {
            return option.displayName() + "/" + this.id;
        }

        return this.id;
    }
}
