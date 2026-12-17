package mchorse.blockbuster.client.video;

import mchorse.blockbuster.Blockbuster;

public final class ScreenshotConfig
{
    private ScreenshotConfig()
    {}

    /* ---------------------------------------------------------------- */
    /* ---------------------------------------------------------------- */

    public static boolean transparent()
    {
        return Blockbuster.screenshotTransparent.get();
    }

    public static boolean replacesVanillaScreenshot()
    {
        return Blockbuster.screenshotReplaceVanilla.get();
    }

    public static String exportPath()
    {
        return Blockbuster.screenshotExportPath.get();
    }

    public static boolean interceptsVanillaScreenshot(boolean hasWorld, boolean screenOpen)
    {
        return transparent() && replacesVanillaScreenshot() && hasWorld && !screenOpen;
    }

    /* ---------------------------------------------------------------- */
    /* ---------------------------------------------------------------- */

    public static final boolean DEFAULT_TRANSPARENT = true;

    public static final boolean DEFAULT_REPLACE_VANILLA = false;

    /** Default for {@code screenshot.export_path}: empty = {@code screenshots/blockbuster}. */
    public static final String DEFAULT_EXPORT_PATH = "";
}
