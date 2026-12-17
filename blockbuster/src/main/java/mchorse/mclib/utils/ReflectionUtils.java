package mchorse.mclib.utils;

import mchorse.blockbuster.mixin.client.TextureManagerAccessor;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import java.util.Map;

public class ReflectionUtils
{
    public static Map<ResourceLocation, AbstractTexture> getTextures(TextureManager manager)
    {
        return ((TextureManagerAccessor) (Object) manager).blockbuster$getTextures();
    }
}
