package mchorse.blockbuster.fabric;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BuiltinItemRendererRegistry
{
    public static final BuiltinItemRendererRegistry INSTANCE = new BuiltinItemRendererRegistry();

    static final Map<Item, DynamicItemRenderer> RENDERERS = new LinkedHashMap<>();

    private BuiltinItemRendererRegistry()
    {}

    public void register(Item item, DynamicItemRenderer renderer)
    {
        RENDERERS.put(item, renderer);
    }

    public DynamicItemRenderer get(Item item)
    {
        return RENDERERS.get(item);
    }

    @FunctionalInterface
    public interface DynamicItemRenderer
    {
        void render(ItemStack stack, ItemDisplayContext mode, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay);
    }
}
