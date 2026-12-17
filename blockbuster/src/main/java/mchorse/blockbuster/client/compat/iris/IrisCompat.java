package mchorse.blockbuster.client.compat.iris;

import java.lang.reflect.Method;
import java.util.function.BooleanSupplier;

import mchorse.blockbuster.fabric.FabricLoader;

public final class IrisCompat
{
    public static final String MOD_ID = "iris";

    /** Iris' stable public API entry point. */
    public static final String API_CLASS = "net.irisshaders.iris.api.v0.IrisApi";

    public static BooleanSupplier shadowPassOverride;

    public static BooleanSupplier shaderPackOverride;

    public static BooleanSupplier loadedOverride;

    public static final boolean SUPPORTED = true;

    private static boolean loadedChecked;
    private static boolean loaded;

    private static boolean apiChecked;
    private static Object instance;
    private static Method shadowPass;
    private static Method shaderPackInUse;

    private IrisCompat()
    {}

    /**
     * Whether Iris is installed at all. One-shot; a mod cannot appear mid-run.
     */
    public static boolean isLoaded()
    {
        if (loadedOverride != null)
        {
            return loadedOverride.getAsBoolean();
        }

        if (!loadedChecked)
        {
            try
            {
                loaded = SUPPORTED && FabricLoader.getInstance().isModLoaded(MOD_ID);
            }
            catch (Throwable t)
            {
            }

            loadedChecked = true;
        }

        return loaded;
    }

    public static boolean isShadowPass()
    {
        if (shadowPassOverride != null)
        {
            return shadowPassOverride.getAsBoolean();
        }

        return invoke(shadowPass());
    }

    public static boolean isShaderPackInUse()
    {
        if (shaderPackOverride != null)
        {
            return shaderPackOverride.getAsBoolean();
        }

        return invoke(shaderPackInUse());
    }

    public static void reset()
    {
        shadowPassOverride = null;
        shaderPackOverride = null;
        loadedOverride = null;

        loadedChecked = false;
        loaded = false;

        apiChecked = false;
        instance = null;
        shadowPass = null;
        shaderPackInUse = null;
    }

    /* --------------------------------------------------------------------- */
    /* Reflection                                                            */
    /* --------------------------------------------------------------------- */

    private static Method shadowPass()
    {
        bindApi();

        return shadowPass;
    }

    private static Method shaderPackInUse()
    {
        bindApi();

        return shaderPackInUse;
    }

    private static void bindApi()
    {
        if (apiChecked)
        {
            return;
        }

        apiChecked = true;

        if (!isLoaded())
        {
            return;
        }

        try
        {
            Class<?> api = Class.forName(API_CLASS);

            instance = api.getMethod("getInstance").invoke(null);

            if (instance != null)
            {
                shadowPass = api.getMethod("isRenderingShadowPass");
                shaderPackInUse = api.getMethod("isShaderPackInUse");
            }
        }
        catch (Throwable t)
        {
            instance = null;
            shadowPass = null;
            shaderPackInUse = null;
        }
    }

    private static boolean invoke(Method method)
    {
        if (method == null || instance == null)
        {
            return false;
        }

        try
        {
            return (Boolean) method.invoke(instance);
        }
        catch (Throwable t)
        {
            return false;
        }
    }
}
