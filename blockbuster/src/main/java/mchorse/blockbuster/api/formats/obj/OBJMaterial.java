package mchorse.blockbuster.api.formats.obj;

import mchorse.mclib.utils.resources.ResourceLocation;

public class OBJMaterial
{
    public String name;

    public float r = 1;
    public float g = 1;
    public float b = 1;

    public boolean useTexture;
    public boolean linear = false;
    public ResourceLocation texture;

    public OBJMaterial(String name)
    {
        this.name = name;
    }
}
