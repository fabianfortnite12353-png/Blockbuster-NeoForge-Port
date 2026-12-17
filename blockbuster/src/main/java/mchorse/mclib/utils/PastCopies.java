package mchorse.mclib.utils;

import org.apache.commons.io.FilenameUtils;

import java.io.File;

public final class PastCopies
{
    public static final int COPIES = 5;

    private PastCopies()
    {}

    public static void rotate(File file, String extension)
    {
        if (file == null || !file.exists())
        {
            return;
        }

        int counter = COPIES;
        String name = FilenameUtils.removeExtension(file.getName());

        while (counter >= 0 && file.exists())
        {
            File current = pastFile(file, name, extension, counter);

            if (current.exists())
            {
                if (counter == COPIES)
                {
                    current.delete();
                }
                else
                {
                    current.renameTo(pastFile(file, name, extension, counter + 1));
                }
            }

            counter--;
        }
    }

    public static File pastFile(File file, String name, String extension, int iteration)
    {
        return new File(file.getParentFile(), name + (iteration == 0 ? extension : extension + "~" + iteration));
    }
}
