package mchorse.blockbuster.client.video;

public final class ChromaSky
{
    private ChromaSky()
    {}

    public interface Gl
    {
        void clearColor(float r, float g, float b, float a);

        void clearColorBuffer();

        void setShaderFogColor(float r, float g, float b, float a);
    }

    public static float red(int argb)
    {
        return (argb >> 16 & 0xff) / 255F;
    }

    public static float green(int argb)
    {
        return (argb >> 8 & 0xff) / 255F;
    }

    public static float blue(int argb)
    {
        return (argb & 0xff) / 255F;
    }

    public static float alpha(int argb)
    {
        return (argb >> 24 & 0xff) / 255F;
    }

    public static void render(Gl gl, int argb)
    {
        float r = red(argb);
        float g = green(argb);
        float b = blue(argb);
        float a = alpha(argb);

        gl.clearColor(r, g, b, a);
        gl.clearColorBuffer();
        gl.setShaderFogColor(r, g, b, a);
    }
}
