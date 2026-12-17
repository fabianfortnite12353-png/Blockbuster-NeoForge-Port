package mchorse.mclib.utils.resources;

import java.awt.image.BufferedImage;
import java.util.Stack;

public class MultiskinThread implements Runnable
{
    private static MultiskinThread instance;
    private static Thread thread;

    public static IUploader uploader;

    public static ILocationReady ready = (location) -> true;

    public Stack<MultiResourceLocation> locations = new Stack<MultiResourceLocation>();

    public static synchronized void add(MultiResourceLocation location)
    {
        if (instance != null && (thread == null || !thread.isAlive()))
        {
            instance = null;
        }

        if (instance == null)
        {
            instance = new MultiskinThread();
            instance.addLocation(location);

            /* Only spin the worker up when there's a GL sink to upload to */
            if (uploader != null)
            {
                thread = new Thread(instance, "mclib-multiskin");
                thread.start();
            }
        }
        else
        {
            instance.addLocation(location);
        }
    }

    public static void clear()
    {
        instance = null;
    }

    public static MultiskinThread getInstance()
    {
        return instance;
    }

    public synchronized void addLocation(MultiResourceLocation location)
    {
        if (this.locations.contains(location))
        {
            return;
        }

        this.locations.add(location);
    }

    @Override
    public void run()
    {
        while (!this.locations.isEmpty() && instance != null)
        {
            MultiResourceLocation location = this.locations.peek();

            try
            {
                if (ready.isReady(location))
                {
                    this.locations.pop();

                    BufferedImage image = TextureProcessor.postProcess(location);

                    if (uploader != null)
                    {
                        uploader.upload(location, image);
                    }
                }

                Thread.sleep(100);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }

        instance = null;
        thread = null;
    }

    public interface IUploader
    {
        void upload(MultiResourceLocation location, BufferedImage image);
    }

    public interface ILocationReady
    {
        boolean isReady(MultiResourceLocation location);
    }
}
