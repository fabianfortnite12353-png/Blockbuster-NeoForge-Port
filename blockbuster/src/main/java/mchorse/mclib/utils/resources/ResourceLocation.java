package mchorse.mclib.utils.resources;

import java.util.Locale;

public class ResourceLocation implements Comparable<ResourceLocation>
{
    protected String domain;
    protected String path;

    protected ResourceLocation(int unused, String... resourceName)
    {
        this.domain = resourceName[0] == null || resourceName[0].isEmpty() ? "minecraft" : resourceName[0];
        this.path = resourceName[1] == null ? "" : resourceName[1];
    }

    public ResourceLocation(String resourceName)
    {
        this(0, splitObjectName(resourceName));
    }

    public ResourceLocation(String resourceDomainIn, String resourcePathIn)
    {
        this(0, resourceDomainIn, resourcePathIn);
    }

    protected static String[] splitObjectName(String toSplit)
    {
        String[] result = new String[] {"minecraft", toSplit};
        int i = toSplit.indexOf(':');

        if (i >= 0)
        {
            result[1] = toSplit.substring(i + 1);

            if (i >= 1)
            {
                result[0] = toSplit.substring(0, i);
            }
        }

        return result;
    }

    public String getResourceDomain()
    {
        return this.domain;
    }

    public String getResourcePath()
    {
        return this.path;
    }

    @Override
    public String toString()
    {
        return this.domain + ":" + this.path;
    }

    @Override
    public boolean equals(Object obj)
    {
        if (this == obj)
        {
            return true;
        }

        if (!(obj instanceof ResourceLocation))
        {
            return false;
        }

        ResourceLocation location = (ResourceLocation) obj;

        return this.domain.equals(location.domain) && this.path.equals(location.path);
    }

    @Override
    public int hashCode()
    {
        return 31 * this.domain.hashCode() + this.path.hashCode();
    }

    @Override
    public int compareTo(ResourceLocation location)
    {
        int i = this.path.compareTo(location.path);

        if (i == 0)
        {
            i = this.domain.compareTo(location.domain);
        }

        return i;
    }

    public net.minecraft.resources.ResourceLocation toIdentifier()
    {
        String domain = sanitizeDomain(this.domain);
        String verbatim = VanillaTextureMoves.translate(domain, this.path);
        String path = sanitizePath(verbatim);

        VerbatimPaths.record(domain, path, verbatim);

        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(domain, path);
    }

    public static String sanitizeDomain(String domain)
    {
        return sanitize(domain, false);
    }

    public static String sanitizePath(String path)
    {
        return sanitize(path, true);
    }

    private static String sanitize(String string, boolean isPath)
    {
        StringBuilder builder = new StringBuilder(string.length());

        for (char c : string.toLowerCase(Locale.ROOT).toCharArray())
        {
            boolean valid = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '.' || c == '-' || (isPath && c == '/');

            builder.append(valid ? c : '_');
        }

        if (!isPath && builder.length() == 0)
        {
            return "minecraft";
        }

        return builder.toString();
    }
}
