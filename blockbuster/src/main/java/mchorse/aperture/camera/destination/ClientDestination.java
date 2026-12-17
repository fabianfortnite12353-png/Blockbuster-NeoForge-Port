package mchorse.aperture.camera.destination;

import mchorse.aperture.Aperture;
import mchorse.aperture.camera.CameraProfile;
import mchorse.aperture.camera.CameraUtils;
import mchorse.mclib.utils.AtomicWrite;
import mchorse.mclib.utils.resources.RLUtils;
import mchorse.mclib.utils.resources.ResourceLocation;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ClientDestination extends AbstractDestination
{
    public static Consumer<CameraProfile> loadedProfileConsumer = profile -> {};

    public static BiConsumer<ClientDestination, String> renamedCallback = (destination, name) -> {};

    public ClientDestination(String filename)
    {
        super(filename);
    }

    @Override
    public boolean equals(Object obj)
    {
        return super.equals(obj) && obj instanceof ClientDestination;
    }

    @Override
    public void rename(String name)
    {
        File from = new File(clientCameras.get(), this.filename + ".json");
        File to = new File(clientCameras.get(), name + ".json");

        if (from.renameTo(to))
        {
            renamedCallback.accept(this, name);
        }
    }

    @Override
    public void save(CameraProfile profile)
    {
        try
        {
            File file = new File(clientCameras.get(), this.filename + ".json");

            AtomicWrite.writeString(file, CameraUtils.toJSON(profile));
        }
        catch (Exception e)
        {
            Aperture.LOGGER.error("Couldn't save client camera profile '" + this.filename + "'", e);
        }
    }

    @Override
    public void load()
    {
        try
        {
            File file = new File(clientCameras.get(), this.filename + ".json");
            String json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            CameraProfile newProfile = CameraUtils.readProfileFromJSON(json);

            newProfile.setDestination(this);
            newProfile.dirty = false;

            loadedProfileConsumer.accept(newProfile);
        }
        catch (Exception e)
        {
            Aperture.LOGGER.error("Couldn't load client camera profile '" + this.filename + "'", e);
        }
    }

    @Override
    public void remove()
    {
        new File(clientCameras.get(), this.filename + ".json").delete();
    }

    @Override
    public ResourceLocation toResourceLocation()
    {
        return RLUtils.create("client", this.filename);
    }
}
