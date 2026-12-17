package mchorse.blockbuster.client.video;

public final class AlphaSinkPolicy
{
    private AlphaSinkPolicy()
    {}

    public static boolean templateSupportsAlpha(String template)
    {
        if (template == null)
        {
            return false;
        }

        String[] tokens = template.split(" ");
        String outputFmt = null;

        for (int i = 0; i + 1 < tokens.length; i++)
        {
            if ("-pix_fmt".equals(tokens[i]))
            {
                outputFmt = tokens[i + 1];
            }
        }

        return isAlphaPixelFormat(outputFmt);
    }

    public static boolean isAlphaPixelFormat(String fmt)
    {
        if (fmt == null)
        {
            return false;
        }

        return fmt.startsWith("yuva")
            || fmt.startsWith("rgba")
            || fmt.startsWith("bgra")
            || fmt.startsWith("argb")
            || fmt.startsWith("abgr")
            || fmt.startsWith("ya")
            || fmt.startsWith("gbrap");
    }

    public static boolean shouldFallbackToPng(VideoParams params, String template)
    {
        return params.format().hasAlpha() && !templateSupportsAlpha(template);
    }
}
