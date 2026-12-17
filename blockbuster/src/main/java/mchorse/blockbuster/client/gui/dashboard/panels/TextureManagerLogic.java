package mchorse.blockbuster.client.gui.dashboard.panels;

import mchorse.mclib.client.gui.framework.elements.list.GuiListElement;
import mchorse.mclib.utils.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Collection;
import java.util.Map;

public final class TextureManagerLogic
{
    private TextureManagerLogic()
    {}

    public static int minFilter(boolean linear, boolean mipmap)
    {
        return linear
            ? (mipmap ? GL11.GL_LINEAR_MIPMAP_LINEAR : GL11.GL_LINEAR)
            : (mipmap ? GL11.GL_NEAREST_MIPMAP_LINEAR : GL11.GL_NEAREST);
    }

    public static int magFilter(boolean linear)
    {
        return linear ? GL11.GL_LINEAR : GL11.GL_NEAREST;
    }

    public static boolean isLinear(int magFilter)
    {
        return magFilter == GL11.GL_LINEAR
            || magFilter == GL11.GL_LINEAR_MIPMAP_LINEAR
            || magFilter == GL11.GL_LINEAR_MIPMAP_NEAREST;
    }

    public static ResourceLocation toResourceLocation(net.minecraft.resources.ResourceLocation id)
    {
        return new ResourceLocation(id.getNamespace(), id.getPath());
    }

    public static net.minecraft.resources.ResourceLocation toIdentifier(ResourceLocation rl)
    {
        return rl.toIdentifier();
    }

    /* ------------------------------------------------------------------ *
     *  List and map operations                                            *
     * ------------------------------------------------------------------ */

    public static void fill(GuiListElement<ResourceLocation> list, Collection<net.minecraft.resources.ResourceLocation> keys)
    {
        list.clear();

        for (net.minecraft.resources.ResourceLocation id : keys)
        {
            list.getList().add(toResourceLocation(id));
        }

        list.sort();
        list.update();
    }

    public static <K, V> V alias(Map<K, V> map, K current, K other)
    {
        if (current.equals(other))
        {
            return null;
        }

        V texture = map.get(other);

        if (texture != null)
        {
            map.put(current, texture);
        }

        return texture;
    }

    public static ResourceLocation removeAndReindex(GuiListElement<ResourceLocation> list, ResourceLocation rl)
    {
        list.remove(rl);
        list.setIndex(list.getIndex() - 1);

        return list.getCurrentFirst();
    }
}
