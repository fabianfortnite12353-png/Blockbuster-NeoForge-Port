package mchorse.aperture.camera.destination;

import mchorse.aperture.Aperture;
import mchorse.aperture.camera.CameraProfile;
import mchorse.mclib.utils.resources.RLUtils;
import mchorse.mclib.utils.resources.ResourceLocation;

public class ServerDestination extends AbstractDestination
{
    public interface NetworkProxy
    {
        void saveProfile(String filename, CameraProfile profile);

        void loadProfile(String filename, boolean force);

        void renameProfile(String from, String to);

        void removeProfile(String filename);
    }

    public static NetworkProxy network;

    public ServerDestination(String filename)
    {
        super(filename);
    }

    @Override
    public boolean equals(Object obj)
    {
        return super.equals(obj) && obj instanceof ServerDestination;
    }

    @Override
    public void rename(String name)
    {
        if (network != null)
        {
            network.renameProfile(this.filename, name);
        }
        else
        {
            this.warn("rename");
        }
    }

    @Override
    public void save(CameraProfile profile)
    {
        if (network != null)
        {
            network.saveProfile(this.filename, profile);
        }
        else
        {
            this.warn("save");
        }
    }

    @Override
    public void load()
    {
        if (network != null)
        {
            network.loadProfile(this.filename, true);
        }
        else
        {
            this.warn("load");
        }
    }

    @Override
    public void remove()
    {
        if (network != null)
        {
            network.removeProfile(this.filename);
        }
        else
        {
            this.warn("remove");
        }
    }

    private void warn(String operation)
    {
        Aperture.LOGGER.warn("ServerDestination." + operation + "('" + this.filename + "') called before mchorse.aperture.CommonProxy.load() installed ServerDestination.network - ignored");
    }

    @Override
    public ResourceLocation toResourceLocation()
    {
        return RLUtils.create("server", this.filename);
    }
}
