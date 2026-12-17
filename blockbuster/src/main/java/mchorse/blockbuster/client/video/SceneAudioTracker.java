package mchorse.blockbuster.client.video;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.utils.BlockbusterPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.function.Supplier;

public final class SceneAudioTracker
{
    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster-video");

    public static Supplier<File> audioFolder = SceneAudioTracker::defaultFolder;

    private static volatile String name = "";
    private static volatile int shift;

    private SceneAudioTracker()
    {}

    /** Record the audio track a {@code PacketAudio} just referenced. */
    public static void accept(String audio, int shift)
    {
        if (audio == null || audio.isEmpty())
        {
            return;
        }

        name = audio;
        SceneAudioTracker.shift = shift;
    }

    /** Forget the tracked track (disconnect / world unload). */
    public static void reset()
    {
        name = "";
        shift = 0;
    }

    /** The last audio track name the client was told about ({@code ""} if none). */
    public static String name()
    {
        return name;
    }

    /** The last audio shift in ticks (0 = start-aligned). */
    public static int shift()
    {
        return shift;
    }

    private static File defaultFolder()
    {
        if (ClientProxy.audio != null && ClientProxy.audio.folder != null)
        {
            return ClientProxy.audio.folder;
        }

        return BlockbusterPaths.audio().toFile();
    }

    public static File resolve()
    {
        if (!VideoConfig.audio())
        {
            return null;
        }

        String track = name;

        if (track == null || track.isEmpty())
        {
            return null;
        }

        File folder = audioFolder.get();

        if (folder == null)
        {
            return null;
        }

        File file = new File(folder, track + ".wav");

        if (!file.isFile())
        {
            LOGGER.warn("Scene audio '{}' is not on disk ({}); recording without audio", track, file);

            return null;
        }

        if (shift != 0)
        {
            LOGGER.warn("Scene audio '{}' has a shift of {} ticks; v1 muxes start-aligned audio only - the track will not be offset in the exported video",
                track, shift);
        }

        return file;
    }
}
