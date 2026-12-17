package mchorse.mclib.utils.resources;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

public class MultiskinResources
{
    /** Whether {@code namespace:path} names a multiskin composite. */
    public static boolean handles(String namespace, String path)
    {
        return MultiResourceLocation.NAMESPACE.equals(namespace)
            && path != null && path.startsWith(MultiResourceLocation.PREFIX);
    }

    public static MultiResourceLocation resolve(String namespace, String path)
    {
        if (!handles(namespace, path))
        {
            return null;
        }

        try
        {
            return MultiResourceLocationManager.byId(
                Integer.parseInt(path.substring(MultiResourceLocation.PREFIX.length())));
        }
        catch (NumberFormatException e)
        {
            return null;
        }
    }

    public static InputStream open(String namespace, String path) throws IOException
    {
        MultiResourceLocation multi = resolve(namespace, path);

        if (multi == null)
        {
            throw new FileNotFoundException(namespace + ":" + path);
        }

        return RLUtils.getStreamForMultiskin(multi);
    }
}
