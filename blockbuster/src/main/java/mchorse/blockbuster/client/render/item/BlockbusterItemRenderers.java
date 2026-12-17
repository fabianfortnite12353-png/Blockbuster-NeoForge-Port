package mchorse.blockbuster.client.render.item;

import mchorse.blockbuster.client.render.tileentity.TileEntityModelItemStackRenderer;
import mchorse.blockbuster.common.item.BlockbusterItems;
import mchorse.blockbuster.fabric.BuiltinItemRendererRegistry;
import net.minecraft.world.item.Item;

public final class BlockbusterItemRenderers
{
    /** The single shared model-block item renderer (all 16 variants use it). */
    public static final TileEntityModelItemStackRenderer MODEL = new TileEntityModelItemStackRenderer();

    /** The gun item renderer. */
    public static final TileEntityGunItemStackRenderer GUN = new TileEntityGunItemStackRenderer();

    private BlockbusterItemRenderers()
    {}

    public static void register()
    {
        /* Ensure the plain hand items (incl. the gun) exist before wiring. */
        BlockbusterItems.register();

        registerIfAbsent(BlockbusterItems.GUN, GUN);
    }

    public static void registerModelBlockItem(Item item)
    {
        registerIfAbsent(item, MODEL);
    }

    private static void registerIfAbsent(Item item, BuiltinItemRendererRegistry.DynamicItemRenderer renderer)
    {
        if (item != null && BuiltinItemRendererRegistry.INSTANCE.get(item) == null)
        {
            BuiltinItemRendererRegistry.INSTANCE.register(item, renderer);
        }
    }
}
