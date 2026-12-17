package mchorse.blockbuster.client.video;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.concurrent.TimeUnit;

public final class FfmpegLocator
{
    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster-video");

    private FfmpegLocator()
    {}

    private static boolean isWindows()
    {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    public static File findFfmpeg(String path)
    {
        return findFfmpeg(path, isWindows());
    }

    /** OS-parameterized variant (testable per-platform without touching the JVM OS). */
    public static File findFfmpeg(String path, boolean windows)
    {
        File file = new File(path);
        String exe = windows ? "ffmpeg.exe" : "ffmpeg";

        if (file.isDirectory())
        {
            File bin = new File(file, exe);

            if (bin.isFile())
            {
                return bin;
            }

            bin = new File(file, "bin" + File.separator + exe);

            if (bin.isFile())
            {
                return bin;
            }
        }
        else if (windows && !file.exists())
        {
            File withExt = new File(path + ".exe");

            if (withExt.exists())
            {
                return withExt;
            }
        }

        return file;
    }

    public static String resolve(String configuredPath)
    {
        File file = findFfmpeg(configuredPath);

        return file.isFile() ? file.getAbsolutePath() : configuredPath;
    }

    public static boolean checkAvailable(String configuredPath)
    {
        String binary = resolve(configuredPath);

        try
        {
            ProcessBuilder builder = new ProcessBuilder(binary, "-version");

            builder.redirectErrorStream(true);
            builder.redirectOutput(ProcessBuilder.Redirect.DISCARD);

            Process process = builder.start();

            if (!process.waitFor(10, TimeUnit.SECONDS))
            {
                process.destroyForcibly();

                return false;
            }

            return process.exitValue() == 0;
        }
        catch (Exception e)
        {
            LOGGER.warn("ffmpeg not available at '{}' ({}); video capture will fall back to a PNG sequence", binary, e.getMessage());

            return false;
        }
    }
}
