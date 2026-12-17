package mchorse.blockbuster.client.render.tileentity;

public final class ModelBlockRenderGate
{
    private ModelBlockRenderGate()
    {}

    public static boolean shouldRender(boolean morphEmpty, boolean disableRendering, boolean renderAlways, boolean enabled, boolean deferred)
    {
        return !morphEmpty && (!disableRendering || renderAlways) && enabled && !deferred;
    }
}
