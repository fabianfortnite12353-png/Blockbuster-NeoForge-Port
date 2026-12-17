package mchorse.aperture.client;

import mchorse.aperture.Aperture;
import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.CameraControl;
import mchorse.aperture.camera.CameraProfile;
import mchorse.aperture.camera.destination.ClientDestination;
import mchorse.aperture.client.gui.GuiCameraEditor;
import mchorse.blockbuster.aperture.CameraHandler;

public final class CameraProfileWiring
{
    private CameraProfileWiring()
    {}

    public static void install()
    {
        CameraControl.dirtyProfilesSaver = CameraProfileWiring::saveDirtyProfiles;
        ClientDestination.loadedProfileConsumer = CameraProfileWiring::addLoadedProfile;
        ClientDestination.renamedCallback = CameraProfileWiring::onRenamed;

        CameraHandler.cameraEditorOpen = RenderingHandler::isCameraEditorOpen;
    }

    public static void saveDirtyProfiles()
    {
        GuiCameraEditor editor = ClientProxy.cameraEditor;

        if (editor == null)
        {
            return;
        }

        for (CameraProfile profile : editor.profiles.profiles.list.getList())
        {
            if (!profile.dirty)
            {
                continue;
            }

            try
            {
                profile.save();
            }
            catch (Exception e)
            {
                Aperture.LOGGER.error("Couldn't auto-save camera profile '" + profile.getDestination() + "' on disconnect", e);
            }
        }
    }

    public static void addLoadedProfile(CameraProfile profile)
    {
        if (profile == null)
        {
            return;
        }

        try
        {
            ClientProxy.getCameraEditor().profiles.addProfile(profile);
        }
        catch (Exception e)
        {
            /* Total-reader rule: a broken/absent editor must not turn a disk
             * read into a crash. */
            Aperture.LOGGER.error("Couldn't hand a loaded camera profile to the editor", e);
        }
    }

    public static void onRenamed(ClientDestination destination, String name)
    {
        try
        {
            ClientProxy.getCameraEditor().profiles.rename(destination, name);
        }
        catch (Exception e)
        {
            Aperture.LOGGER.error("Couldn't rename camera profile '" + name + "' in the editor", e);
        }
    }
}
