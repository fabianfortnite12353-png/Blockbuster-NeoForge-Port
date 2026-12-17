package mchorse.blockbuster.client;

import java.io.File;
import java.io.FileInputStream;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.apache.commons.io.FilenameUtils;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.utils.BlockbusterPaths;
import net.minecraft.client.Minecraft;

public class SkinHandler
{
    public static void checkSkinsFolder()
    {
        checkSkinsFolder(BlockbusterPaths.skins().toFile(), BlockbusterPaths.models().toFile());
    }

    public static void checkSkinsFolder(File skinsFolder, File modelsRoot)
    {
        if (skinsFolder == null || !skinsFolder.exists())
        {
            return;
        }

        File[] files = skinsFolder.listFiles();

        if (files == null)
        {
            return;
        }

        for (File file : files)
        {
            if (file.isFile())
            {
                tryReadingMovingSkinFile(file, modelsRoot);
            }
        }
    }

    private static void tryReadingMovingSkinFile(File file, File modelsRoot)
    {
        try
        {
            FileInputStream stream = new FileInputStream(file);

            try (ImageInputStream in = ImageIO.createImageInputStream(stream))
            {
                final Iterator<ImageReader> readers = ImageIO.getImageReaders(in);

                if (readers.hasNext())
                {
                    ImageReader reader = readers.next();

                    try
                    {
                        reader.setInput(in);
                        int w = reader.getWidth(0);
                        int h = reader.getHeight(0);
                        reader.dispose();
                        stream.close();

                        reader = null;
                        tryMovingSkin(file, w, h, modelsRoot);
                    }
                    finally
                    {
                        if (reader != null)
                        {
                            reader.dispose();
                            stream.close();
                        }
                    }
                }
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    private static void tryMovingSkin(File file, int w, int h, File modelsRoot)
    {
        float aspect = w / (float) h;

        /* Must be 1 to 1 or 2 to 1 aspect ratio */
        if (!(aspect == 2F || aspect == 1F))
        {
            return;
        }

        int hf = aspect == 1F ? 64 : 32;

        if (!(w % 64 == 0 || h % hf == 0))
        {
            return;
        }

        moveToDestination(hf == 64 ? "fred" : "steve", file, modelsRoot);
    }

    static File moveToDestination(String folder, File input, File modelsRoot)
    {
        String name = input.getName();
        File file = new File(modelsRoot, folder + "/skins/" + name);

        for (int i = 1; file.exists() && i < 1000; i++)
        {
            file = new File(modelsRoot, folder + "/skins/" + FilenameUtils.getBaseName(name) + "_" + i + "." + FilenameUtils.getExtension(name));
        }

        if (!file.exists())
        {
            boolean moved = input.renameTo(file);

            if (moved)
            {
                sendMovedMessage(name, folder, file.getName());

                return file;
            }
        }

        return null;
    }

    private static void sendMovedMessage(String name, String folder, String filename)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc != null && mc.player != null)
        {
            Blockbuster.l10n.success(mc.player, "model.skin_moved", name, "blockbuster." + folder, filename);
        }
    }
}
