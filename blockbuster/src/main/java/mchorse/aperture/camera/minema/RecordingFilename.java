package mchorse.aperture.camera.minema;

import java.text.SimpleDateFormat;
import java.util.Date;

public final class RecordingFilename
{
    public static final String TIMESTAMP_PATTERN = "yyyy-MM-dd_HH.mm.ss";

    public static String get(String explicit, boolean defaultProfileName, String profileFilename,
        boolean fixtureMode, boolean fixturePresent, int fixtureIndexZeroBased)
    {
        if (explicit != null && !explicit.isEmpty())
        {
            return explicit;
        }

        if (!defaultProfileName)
        {
            return "";
        }

        String text = profileFilename == null ? "" : profileFilename;

        if (fixtureMode && fixturePresent)
        {
            text += "-" + (fixtureIndexZeroBased + 1);
        }

        return text;
    }

    /** The ghost-text / stop-time timestamp for the given epoch millis. */
    public static String timestamp(long millis)
    {
        return new SimpleDateFormat(TIMESTAMP_PATTERN).format(new Date(millis));
    }

    public static String exportJsonName(String filename, long millisAtStop)
    {
        String base = (filename == null || filename.isEmpty()) ? timestamp(millisAtStop) : filename;

        return base + ".json";
    }
}
