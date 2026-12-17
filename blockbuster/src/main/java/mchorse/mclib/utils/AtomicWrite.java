package mchorse.mclib.utils;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class AtomicWrite
{
    /** Suffix of the scratch file. Sibling of the destination, same filesystem. */
    public static final String TEMP_SUFFIX = ".bbtmp";

    private AtomicWrite()
    {}

    public interface Writer
    {
        void write(OutputStream stream) throws IOException;
    }

    public static void write(File file, Writer writer) throws IOException
    {
        if (file == null)
        {
            throw new IOException("Cannot write to a null file");
        }

        File parent = file.getParentFile();

        if (parent != null && !parent.isDirectory())
        {
            parent.mkdirs();
        }

        File temp = new File(parent, file.getName() + TEMP_SUFFIX);

        try
        {
            try (OutputStream stream = Files.newOutputStream(temp.toPath()))
            {
                writer.write(stream);
            }

            move(temp.toPath(), file.toPath());
        }
        finally
        {
            /* A failed write leaves a stale scratch file next to the user's
             * data; drop it. Deleting after a *successful* move is a no-op. */
            temp.delete();
        }
    }

    public static void writeString(File file, String content) throws IOException
    {
        write(file, stream -> stream.write(content.getBytes(StandardCharsets.UTF_8)));
    }

    /** {@link #writeString(File, String)} against a {@link Path}. */
    public static void writeString(Path path, String content) throws IOException
    {
        writeString(path.toFile(), content);
    }

    private static void move(Path from, Path to) throws IOException
    {
        try
        {
            Files.move(from, to, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (AtomicMoveNotSupportedException e)
        {
            Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
