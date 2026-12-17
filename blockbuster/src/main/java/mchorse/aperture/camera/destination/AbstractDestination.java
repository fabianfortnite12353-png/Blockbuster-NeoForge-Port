package mchorse.aperture.camera.destination;

import mchorse.aperture.camera.CameraProfile;
import mchorse.mclib.utils.resources.ResourceLocation;

import java.io.File;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public abstract class AbstractDestination
{
    public static BooleanSupplier serverDestinationCheck = () -> false;

    public static Supplier<File> clientCameras = () -> null;

    protected String filename;

    /**
     * Create destination from resource location
     */
    public static AbstractDestination fromResourceLocation(ResourceLocation resource)
    {
        if (resource.getResourceDomain().equals("client"))
        {
            return new ClientDestination(resource.getResourcePath());
        }

        return new ServerDestination(resource.getResourcePath());
    }

    public static AbstractDestination create(String filename)
    {
        return serverDestinationCheck.getAsBoolean() ? new ServerDestination(filename) : new ClientDestination(filename);
    }

    public AbstractDestination(String filename)
    {
        this.setFilename(filename);
    }

    public String getFilename()
    {
        return this.filename;
    }

    public void setFilename(String filename)
    {
        this.filename = filename;
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof AbstractDestination)
        {
            return this.filename.equals(((AbstractDestination) obj).getFilename());
        }

        return super.equals(obj);
    }

    /**
     * Rename camera profile
     */
    public abstract void rename(String name);

    /**
     * Save given camera profile
     */
    public abstract void save(CameraProfile profile);

    /**
     * Reload camera profile
     */
    public abstract void load();

    /**
     * Remove a camera profile
     */
    public abstract void remove();

    /**
     * Create a resource location out of destination
     */
    public abstract ResourceLocation toResourceLocation();
}
