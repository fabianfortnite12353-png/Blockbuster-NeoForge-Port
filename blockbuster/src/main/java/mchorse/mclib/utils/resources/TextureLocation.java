package mchorse.mclib.utils.resources;

public class TextureLocation extends ResourceLocation
{
    public TextureLocation(String domain, String path)
    {
        super(domain, path);

        this.set(domain, path);
    }

    public TextureLocation(String string)
    {
        super(string);

        this.set(string);
    }

    public void set(String location)
    {
        String[] split = location.split(":");
        String domain = split.length > 0 ? split[0] : "minecraft";
        String path = split.length > 1 ? split[1] : "";

        this.set(domain, path);
    }

    public void set(String domain, String path)
    {
        /* Guess what it does (without reflection these days) */
        this.domain = domain;
        this.path = path;
    }
}
