package mchorse.aperture.camera;

import mchorse.aperture.Aperture;
import mchorse.aperture.camera.destination.AbstractDestination;
import mchorse.aperture.camera.destination.ServerDestination;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import java.io.File;
import java.io.FileFilter;
import java.util.ArrayList;
import java.util.List;

public class CameraAPI
{
    /**
     * Server side code to start playing camera by providing a resource location
     */
    public static void playCameraProfile(ServerPlayer player, ResourceLocation resource)
    {
        playCameraProfile(player, AbstractDestination.fromResourceLocation(resource));
    }

    /**
     * Server side code to start playing camera by providing an abstract destination
     */
    public static void playCameraProfile(ServerPlayer player, AbstractDestination destination)
    {
        if (destination instanceof ServerDestination)
        {
            CameraUtils.sendProfileToPlayer(destination.getFilename(), player, true, false);
        }
        else if (CameraUtils.sender != null)
        {
            CameraUtils.sender.sendPlayState(destination.getFilename(), player);
        }
        else
        {
            Aperture.LOGGER.warn("playCameraProfile('" + destination.getFilename() + "') called before mchorse.aperture.CommonProxy.load() installed CameraUtils.sender - ignored");
        }
    }

    public static void playCurrentProfile(ServerPlayer player)
    {
        if (CameraUtils.sender != null)
        {
            CameraUtils.sender.sendPlayState(null, player);
        }
        else
        {
            /* See playCameraProfile: not reachable once the mod initializer has
             * run; the guard only keeps a broken init from crashing. */
            Aperture.LOGGER.warn("playCurrentProfile() called before mchorse.aperture.CommonProxy.load() installed CameraUtils.sender - ignored");
        }
    }

    /**
     * Get a list of camera profile names on the client side (from the config)
     */
    public static List<String> getClientProfiles()
    {
        List<String> files = new ArrayList<String>();
        File folder = AbstractDestination.clientCameras.get();
        File[] profiles = null;

        if (folder != null)
        {
            profiles = folder.listFiles(new JSONFileFilter());
        }

        if (profiles != null)
        {
            for (File file : profiles)
            {
                String filename = file.getName();

                filename = filename.substring(0, filename.lastIndexOf(".json"));
                files.add(filename);
            }
        }

        return files;
    }

    public static List<String> getServerProfiles()
    {
        File file = new File(CameraUtils.serverDirectory, "aperture/cameras");
        List<String> files = new ArrayList<String>();

        file.mkdirs();

        for (File profile : file.listFiles(new JSONFileFilter()))
        {
            String filename = profile.getName();

            files.add(filename.substring(0, filename.lastIndexOf(".json")));
        }

        return files;
    }

    /**
     * JSON file filter
     */
    public static class JSONFileFilter implements FileFilter
    {
        @Override
        public boolean accept(File file)
        {
            return file.isFile() && file.getName().endsWith(".json");
        }
    }
}
