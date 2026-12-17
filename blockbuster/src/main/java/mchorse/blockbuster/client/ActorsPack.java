package mchorse.blockbuster.client;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import mchorse.blockbuster.utils.BlockbusterPaths;
import mchorse.blockbuster.utils.mclib.GifFrameFile;
import mchorse.mclib.utils.resources.VerbatimPaths;

public class ActorsPack
{
    private static final Pattern GifFrameNSPattern = Pattern.compile("^(.*)\\.gif>\\/frame(\\d+)(_n|_s)\\.png$");

    public static final String DOMAIN = "b.a";
    public static final String HTTP = "http";
    public static final String HTTPS = "https";

    /** Shared resolver instance the resource-manager mixin routes through. */
    public static final ActorsPack INSTANCE = new ActorsPack();

    public static Supplier<List<File>> folders = () -> Collections.singletonList(BlockbusterPaths.models().toFile());

    public static GifFileFactory gifFileFactory;

    public static GifHandler gifHandler;

    public static UrlSkinResolver urlSkinResolver;

    private File lastFile;

    @FunctionalInterface
    public interface GifFileFactory
    {
        /** @return a {@code GifFrameFile} (a {@link File} subclass) or {@code null} if it can't exist. */
        File create(File folder, String verbatimChild);
    }

    @FunctionalInterface
    public interface UrlSkinResolver
    {
        /** @return a skin stream, or {@code null} to fall back. */
        InputStream open(String domain, String path);
    }

    @FunctionalInterface
    public interface GifHandler
    {
        InputStream handle(String domain, String gifPath, File file);
    }

    public static String unsanitizeGifPath(String path)
    {
        return path.indexOf(".gif_/") == -1 ? path : path.replace(".gif_/", ".gif>/");
    }

    private static List<File> folderList()
    {
        List<File> list = folders.get();

        return list == null ? Collections.emptyList() : list;
    }

    public static boolean handles(String domain, String path)
    {
        if (domain.equals(DOMAIN))
        {
            return true;
        }

        return isUrl(domain, path) && urlSkinResolver != null;
    }

    private static boolean isUrl(String domain, String path)
    {
        return (domain.equals(HTTP) || domain.equals(HTTPS)) && path.startsWith("//") && !path.endsWith(".mcmeta");
    }

    public File findFile(String path)
    {
        return this.findFile(DOMAIN, path);
    }

    public File findFile(String domain, String path)
    {
        for (String verbatim : VerbatimPaths.candidates(domain, path))
        {
            File file = this.walk(verbatim);

            if (file != null)
            {
                return file;
            }
        }

        return this.walk(path);
    }

    private File walk(String path)
    {
        String verbatim = unsanitizeGifPath(path);

        for (File folder : folderList())
        {
            File packFile = this.buildPackFile(folder, verbatim);

            if (packFile != null && packFile.exists())
            {
                return packFile;
            }
        }

        return null;
    }

    private File buildPackFile(File folder, String path)
    {
        if (path.contains(".gif>/"))
        {
            Matcher matcher = GifFrameNSPattern.matcher(path);

            if (matcher.find())
            {
                String pathPart = matcher.group(1);
                String index = matcher.group(2);
                String type = matcher.group(3);

                File gifNS = new File(folder, pathPart + type + ".gif");

                if (gifNS.exists())
                {
                    GifFileFactory factory = gifFileFactory;

                    return factory == null ? null : factory.create(folder, pathPart + type + ".gif>/frame" + index + ".png");
                }
                else
                {
                    /* This is what Optifine will do without this mod. */
                    return new File(folder, pathPart + ".gif" + type + ".png");
                }
            }
            else
            {
                GifFileFactory factory = gifFileFactory;

                return factory == null ? null : factory.create(folder, path);
            }
        }

        return new File(folder, path);
    }

    public boolean has(String domain, String path)
    {
        if (isUrl(domain, path))
        {
            return urlSkinResolver != null;
        }

        if (!domain.equals(DOMAIN))
        {
            return false;
        }

        File file = this.findFile(domain, path);

        this.lastFile = file;

        return file != null;
    }

    public InputStream open(String domain, String path) throws IOException
    {
        if (isUrl(domain, path))
        {
            UrlSkinResolver resolver = urlSkinResolver;

            if (resolver != null)
            {
                InputStream stream = resolver.open(domain, path);

                if (stream != null)
                {
                    return stream;
                }
            }

            throw new FileNotFoundException(domain + ":" + path);
        }

        File file = this.lastFile;

        if (file == null)
        {
            file = this.findFile(domain, path);
        }

        if (file != null)
        {
            this.lastFile = null;

            return this.openFile(domain, path, file);
        }

        throw new FileNotFoundException(domain + ":" + path);
    }

    public InputStream openFile(String domain, String path, File file) throws IOException
    {
        GifHandler handler = gifHandler;

        if (handler != null)
        {
            String verbatim = unsanitizeGifPath(path);
            String gifPath = null;

            if (file instanceof GifFrameFile)
            {
                int index = verbatim.lastIndexOf('>');

                gifPath = index == -1 ? null : verbatim.substring(0, index);
            }
            else if (verbatim.toLowerCase().endsWith(".gif"))
            {
                gifPath = verbatim;
            }

            if (gifPath != null)
            {
                InputStream stream = handler.handle(domain, gifPath, file);

                if (stream != null)
                {
                    return stream;
                }
            }
        }

        return new FileInputStream(file);
    }
}
