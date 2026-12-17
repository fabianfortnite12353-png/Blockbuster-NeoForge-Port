package mchorse.aperture.camera;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mchorse.aperture.Aperture;
import mchorse.aperture.capabilities.camera.Camera;
import mchorse.aperture.capabilities.camera.ICamera;
import mchorse.mclib.utils.AtomicWrite;
import mchorse.mclib.utils.JsonUtils;
import net.minecraft.server.level.ServerPlayer;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class CameraUtils
{
    public interface ProfileSender
    {
        void sendProfile(String filename, CameraProfile profile, boolean play, ServerPlayer player);

        void sendPlayState(String filename, ServerPlayer player);
    }

    public static ProfileSender sender;

    public static File serverDirectory;

    /**
     * Get path to camera profile file (located in current world save's folder)
     */
    public static File cameraFile(String filename)
    {
        File file = new File(serverDirectory, "aperture/cameras");

        if (!file.exists())
        {
            file.mkdirs();
        }

        return new File(file, filename + ".json");
    }

    /**
     * Read CameraProfile instance from given file
     */
    public static String readCameraProfile(String filename) throws Exception
    {
        File file = cameraFile(filename);
        DataInputStream stream = new DataInputStream(new FileInputStream(file));
        Scanner scanner = new Scanner(stream, "UTF-8");
        String content = scanner.useDelimiter("\\A").next();

        scanner.close();

        return content;
    }

    public static void writeCameraProfile(String filename, String profile) throws IOException
    {
        AtomicWrite.writeString(cameraFile(filename), profile);
    }

    /* Commands */

    public static void sendProfileToPlayer(String filename, ServerPlayer player, boolean play, boolean force)
    {
        try
        {
            if (!force && playerHasProfile(player, filename, play))
            {
                return;
            }

            if (!cameraFile(filename).isFile())
            {
                Aperture.l10n.error(player, "profile.cant_load", filename);

                return;
            }

            CameraProfile profile = readProfile(filename);
            ICamera recording = Camera.get(player);

            recording.setCurrentProfile(filename);
            recording.setCurrentProfileTimestamp(System.currentTimeMillis());

            if (sender != null)
            {
                sender.sendProfile(filename, profile, play, player);
            }
            else
            {
                Aperture.LOGGER.warn("sendProfileToPlayer('" + filename + "') called before mchorse.aperture.CommonProxy.load() installed CameraUtils.sender - profile read and capability updated, send skipped");
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
            Aperture.l10n.error(player, "profile.cant_load", filename);
        }
    }

    public static CameraProfile readProfile(String filename) throws Exception
    {
        return readProfileFromJSON(readCameraProfile(filename));
    }

    public static CameraProfile readProfileFromJSON(String json) throws Exception
    {
        CameraProfile profile = new CameraProfile(null);
        JsonElement element = new JsonParser().parse(json);

        if (!element.isJsonObject())
        {
            Aperture.LOGGER.warn("Camera profile JSON is not an object - returning an empty placeholder profile. Saving it back will replace the file it came from.");

            return profile;
        }

        profile.fromJSON(element.getAsJsonObject());

        return profile;
    }

    /**
     * Checks whether player has older camera profile
     */
    static boolean playerHasProfile(ServerPlayer player, String filename, boolean play)
    {
        ICamera recording = Camera.get(player);
        File profile = cameraFile(filename);

        if (hasSameNewerProfile(recording, filename, profile))
        {
            if (play)
            {
                if (sender != null)
                {
                    sender.sendPlayState(filename, player);
                }
            }
            else
            {
                Aperture.l10n.info(player, "profile.loaded", filename);
            }

            return true;
        }

        return false;
    }

    public static boolean hasSameNewerProfile(ICamera recording, String filename, File profile)
    {
        boolean hasSame = recording.currentProfile().equals(filename);
        boolean isNewer = recording.currentProfileTimestamp() >= profile.lastModified();

        return hasSame && isNewer;
    }

    public static boolean saveCameraProfile(String filename, String profile, ServerPlayer player)
    {
        try
        {
            writeCameraProfile(filename, profile);
        }
        catch (IOException e)
        {
            e.printStackTrace();
            Aperture.l10n.error(player, "profile.cant_save", filename);

            return false;
        }

        return true;
    }

    public static String toJSON(CameraProfile profile)
    {
        JsonObject object = new JsonObject();

        profile.toJSON(object);

        return JsonUtils.jsonToPretty(object);
    }

    /**
     * Rename camera profile
     */
    public static boolean renameProfile(String from, String to)
    {
        File fromFile = cameraFile(from);
        File toFile = cameraFile(to);

        return fromFile.renameTo(toFile);
    }

    /**
     * Rename camera profile
     */
    public static boolean removeProfile(String profile)
    {
        File file = cameraFile(profile);

        return file.delete();
    }

    public static float parseAspectRation(String ratio, float old)
    {
        try
        {
            return Float.parseFloat(ratio);
        }
        catch (Exception e)
        {
            try
            {
                String[] strips = ratio.split(":");

                if (strips.length >= 2)
                {
                    return Float.parseFloat(strips[0]) / Float.parseFloat(strips[1]);
                }
            }
            catch (Exception ee)
            {}
        }

        return old;
    }
}
