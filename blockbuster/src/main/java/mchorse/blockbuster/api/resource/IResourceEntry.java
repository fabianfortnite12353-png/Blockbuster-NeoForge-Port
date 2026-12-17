package mchorse.blockbuster.api.resource;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public interface IResourceEntry
{
    public String getName();

    public static IResourceEntry createEntry(Object object)
    {
        if (object instanceof File)
        {
            return new FileEntry((File) object);
        }
        else if (object instanceof String)
        {
            return new StreamEntry((String) object, System.currentTimeMillis());
        }

        return new StreamEntry(null, 0);
    }

    public InputStream getStream() throws IOException;

    public boolean exists();

    public boolean hasChanged();

    public long lastModified();

    public boolean copyTo(File file);
}
