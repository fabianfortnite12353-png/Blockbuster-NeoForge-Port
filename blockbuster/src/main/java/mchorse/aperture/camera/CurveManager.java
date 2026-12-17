package mchorse.aperture.camera;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import mchorse.aperture.Aperture;
import mchorse.aperture.camera.curves.AbstractCurve;
import mchorse.aperture.camera.curves.BrightnessCurve;
import mchorse.aperture.camera.curves.ShaderCenterDepthCurve;
import mchorse.aperture.camera.curves.ShaderFloatOptionCurve;
import mchorse.aperture.camera.curves.ShaderIntegerOptionCurve;
import mchorse.aperture.camera.curves.ShaderSunPathRotationCurve;
import mchorse.aperture.camera.curves.ShaderUniform1fCurve;
import mchorse.aperture.camera.curves.ShaderUniform1iCurve;
import mchorse.aperture.camera.curves.ShaderWorldTimeCurve;
import mchorse.aperture.camera.curves.VanillaAsmCurve;
import mchorse.aperture.camera.values.ValueCurves;
import mchorse.aperture.client.AsmRenderingHandler.Curve;
import mchorse.aperture.utils.OptifineHelper;
import mchorse.mclib.utils.keyframes.KeyframeChannel;

public class CurveManager
{
    private static ShaderOptionSource optionSource = ShaderOptionSource.EMPTY;

    public Map<String, AbstractCurve> curves = new LinkedHashMap<String, AbstractCurve>();

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    public record ShaderOption(String id, String displayName, boolean integer, boolean visible)
    {}

    public interface ShaderOptionSource
    {
        /** The shipped state: no Iris, no pack, no option curves. */
        ShaderOptionSource EMPTY = Collections::emptyList;

        List<ShaderOption> getOptions();
    }

    public static void setOptionSource(ShaderOptionSource source)
    {
        optionSource = source == null ? ShaderOptionSource.EMPTY : source;
    }

    /** Never null. */
    public static ShaderOptionSource getOptionSource()
    {
        return optionSource;
    }

    public static ShaderOption findOption(String id)
    {
        for (ShaderOption option : optionSource.getOptions())
        {
            if (option.id().equals(id))
            {
                return option;
            }
        }

        return null;
    }

    /* --------------------------------------------------------------------- */
    /* Registration                                                           */
    /* --------------------------------------------------------------------- */

    public void refreshCurves()
    {
        this.curves.clear();

        this.curves.put("brightness", new BrightnessCurve());

        for (Curve curve : Curve.values())
        {
            this.curves.put(curve.name().toLowerCase(), new VanillaAsmCurve(curve));
        }

        if (OptifineHelper.isShaderLoaded())
        {
            if (Aperture.optifineShaderOptionCurve.get())
            {
                this.curves.put("shader_sun_path_rotation", new ShaderSunPathRotationCurve());
            }

            this.curves.put("shader_center_depth", new ShaderCenterDepthCurve());
            this.curves.put("shader_rain_strength", new ShaderUniform1fCurve("rainStrength"));
            this.curves.put("shader_wetness", new ShaderUniform1fCurve("wetness"));
            this.curves.put("shader_frame_time", new ShaderUniform1fCurve("frameTimeCounter"));
            this.curves.put("shader_world_time", new ShaderWorldTimeCurve());
            this.curves.put("shader_in_water", new ShaderUniform1iCurve("isEyeInWater"));

            for (String id : this.getSortedOptions(true, false))
            {
                this.curves.put("shader_" + id, new ShaderFloatOptionCurve(id));
            }

            for (String id : this.getSortedOptions(true, true))
            {
                this.curves.put("shader_" + id, new ShaderIntegerOptionCurve(id));
            }

            for (String id : this.getSortedOptions(false, false))
            {
                this.curves.put("shader_" + id, new ShaderFloatOptionCurve(id));
            }

            for (String id : this.getSortedOptions(false, true))
            {
                this.curves.put("shader_" + id, new ShaderIntegerOptionCurve(id));
            }
        }
    }

    public void applyCurves(ValueCurves value, long progress, float partialTick)
    {
        float tick = progress + partialTick;

        for (String id : this.curves.keySet())
        {
            AbstractCurve curve = this.curves.get(id);
            KeyframeChannel channel = value.get(id);

            if (channel != null && !channel.isEmpty())
            {
                curve.apply(channel.interpolate(tick));
            }
            else
            {
                curve.reset();
            }
        }
    }

    public void resetAll()
    {
        for (AbstractCurve curve : this.curves.values())
        {
            curve.reset();
        }
    }

    public List<String> getSortedOptions(boolean visible, boolean integer)
    {
        List<ShaderOption> list = new ArrayList<ShaderOption>();

        for (ShaderOption option : optionSource.getOptions())
        {
            if (option != null
                && !"sunPathRotation".equals(option.id())
                && option.visible() == visible
                && option.integer() == integer)
            {
                list.add(option);
            }
        }

        list.sort((a, b) -> a.displayName().compareTo(b.displayName()));

        List<String> ids = new ArrayList<String>();

        for (ShaderOption option : list)
        {
            ids.add(option.id());
        }

        return ids;
    }
}
