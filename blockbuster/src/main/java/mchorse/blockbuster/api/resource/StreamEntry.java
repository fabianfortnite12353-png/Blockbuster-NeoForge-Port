package mchorse.blockbuster.api.resource;

import mchorse.blockbuster.Blockbuster;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;

public class StreamEntry implements IResourceEntry
{
    public String path;
    public long time;
    public ClassLoader loader = Blockbuster.class.getClassLoader();

    public StreamEntry(String path, long time)
    {
        this.path = path;
        this.time = time;
    }

    @Override
    public String getName()
    {
        return this.path == null ? "" : getFileName(this.path);
    }

    public StreamEntry(String path, long time, ClassLoader loader)
    {
        this(path, time);

        this.loader = loader;
    }

    private static String getFileName(String path)
    {
        int index = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));

        return index < 0 ? path : path.substring(index + 1);
    }

    @Override
    public InputStream getStream() throws IOException
    {
        return this.path == null ? null : this.loader.getResourceAsStream(this.path);
    }

    @Override
    public boolean exists()
    {
        return this.path != null && this.loader.getResource(this.path) != null;
    }

    @Override
    public boolean hasChanged()
    {
        return false;
    }

    @Override
    public long lastModified()
    {
        return this.time;
    }

    @Override
    public boolean copyTo(File file)
    {
        /* Mirror FileUtils.copyInputStreamToFile: create parent directories,
         * copy the stream, close it. */
        try (InputStream in = this.getStream())
        {
            if (in == null)
            {
                return false;
            }

            File parent = file.getParentFile();

            if (parent != null)
            {
                Files.createDirectories(parent.toPath());
            }

            try (OutputStream out = Files.newOutputStream(file.toPath()))
            {
                byte[] buffer = new byte[8192];
                int read;

                while ((read = in.read(buffer)) != -1)
                {
                    out.write(buffer, 0, read);
                }
            }

            return true;
        }
        catch (IOException e)
        {}
        catch (NullPointerException e)
        {}

        return false;
    }
}
