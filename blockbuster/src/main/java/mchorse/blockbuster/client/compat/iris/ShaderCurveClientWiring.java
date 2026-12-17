package mchorse.blockbuster.client.compat.iris;

import java.util.ArrayList;
import java.util.List;

import mchorse.aperture.Aperture;
import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.CurveManager;
import mchorse.aperture.utils.mclib.ValueShaderOption;
import mchorse.blockbuster.Blockbuster;

public final class ShaderCurveClientWiring
{
    private ShaderCurveClientWiring()
    {}

    public static void install()
    {
        CurveManager.setOptionSource(ShaderCurveClientWiring::describeOptions);

        ShaderCurveBridge.optionCurvesEnabled = () ->
            Aperture.optifineShaderOptionCurve == null || Aperture.optifineShaderOptionCurve.get();

        /* A pack (re)load discovers a different option set, so the curve table
         * has to be rebuilt or the editor keeps the previous pack's rows. */
        ShaderCurveBridge.curveRefresh = () -> ClientProxy.curveManager.refreshCurves();

        if (IrisCompat.isLoaded())
        {
            /* Iris is not supported on NeoForge 1.21.1: nothing to reload. */
            ValueShaderOption.reloadShaders = () -> {};
        }
    }

    static List<CurveManager.ShaderOption> describeOptions()
    {
        List<ShaderCurveBridge.ShaderOptionInfo> described = ShaderCurveBridge.describeOptions();
        List<CurveManager.ShaderOption> out = new ArrayList<CurveManager.ShaderOption>(described.size());

        for (ShaderCurveBridge.ShaderOptionInfo info : described)
        {
            out.add(new CurveManager.ShaderOption(info.id(), info.displayName(), info.integer(), info.visible()));
        }

        return out;
    }
}
