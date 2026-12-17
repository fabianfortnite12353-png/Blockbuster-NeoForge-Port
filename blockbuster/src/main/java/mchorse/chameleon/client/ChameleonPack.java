package mchorse.chameleon.client;

import mchorse.chameleon.mclib.ChameleonTree;
import mchorse.mclib.utils.resources.VerbatimPaths;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public class ChameleonPack
{
    /** Shared resolver instance the resource-manager mixin routes through. */
    public static ChameleonPack INSTANCE;

    public File file;

    public ChameleonPack(File file)
    {
        this.file = file;
    }

    public static boolean handles(String domain, String path)
    {
        return INSTANCE != null && ChameleonTree.DOMAIN.equals(domain) && !path.endsWith(".mcmeta");
    }

    public File findFile(String path)
    {
        if (this.file == null)
        {
            return null;
        }

        for (String verbatim : VerbatimPaths.candidates(ChameleonTree.DOMAIN, path))
        {
            File file = this.resolve(verbatim);

            if (file != null)
            {
                return file;
            }
        }

        return this.resolve(path);
    }

    private File resolve(String path)
    {
        File target = new File(this.file, path);

        try
        {
            File root = this.file.getCanonicalFile();
            File canonical = target.getCanonicalFile();

            if (!canonical.toPath().startsWith(root.toPath()))
            {
                return null;
            }

            return canonical.isFile() ? canonical : null;
        }
        catch (Exception e)
        {
            return null;
        }
    }

    public InputStream open(File file) throws IOException
    {
        return Files.newInputStream(file.toPath());
    }

    public String getPackName()
    {
        return "Chameleon's skin pack";
    }
}
