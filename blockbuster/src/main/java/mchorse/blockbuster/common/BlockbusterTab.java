package mchorse.blockbuster.common;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.common.block.BlockGreen;
import mchorse.blockbuster.common.block.ChromaColor;
import mchorse.blockbuster.common.item.BlockbusterItems;
import mchorse.blockbuster.fabric.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

public final class BlockbusterTab
{
    /** The registered {@code blockbuster:blockbuster} item group. */
    public static CreativeModeTab GROUP;

    private BlockbusterTab()
    {}

    public static synchronized void register()
    {
        if (GROUP != null)
        {
            return;
        }

        GROUP = FabricItemGroup.builder()
            .icon(BlockbusterTab::icon)
            .title(Component.translatable("itemGroup.blockbuster"))
            .displayItems(BlockbusterTab::collect)
            .build();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath(Blockbuster.MOD_ID, "blockbuster"), GROUP);
    }

    private static ItemStack icon()
    {
        if (Blockbuster.DIRECTOR_BLOCK != null)
        {
            return new ItemStack(Blockbuster.DIRECTOR_BLOCK);
        }

        return new ItemStack(BlockbusterItems.PLAYBACK);
    }

    public static void collect(CreativeModeTab.ItemDisplayParameters context, CreativeModeTab.Output entries)
    {
        addChromaColors(entries, Blockbuster.greenBlock);

        if (Blockbuster.modelBlockItems[0] != null)
        {
            entries.accept(Blockbuster.modelBlockItems[0]);
        }

        addChromaColors(entries, Blockbuster.dimGreenBlock);

        if (Blockbuster.DIRECTOR_BLOCK != null)
        {
            entries.accept(Blockbuster.DIRECTOR_BLOCK);
        }

        entries.accept(BlockbusterItems.REGISTER);
        entries.accept(BlockbusterItems.PLAYBACK);
        entries.accept(BlockbusterItems.ACTOR_CONFIG);
        entries.accept(BlockbusterItems.GUN);

        if (Blockbuster.ACTOR_SPAWN_EGG != null)
        {
            entries.accept(Blockbuster.ACTOR_SPAWN_EGG);
        }

        if (Blockbuster.addUtilityBlocks != null && Blockbuster.addUtilityBlocks.get())
        {
            entries.accept(Items.COMMAND_BLOCK);
            entries.accept(Items.STRUCTURE_BLOCK);
            entries.accept(Items.BARRIER);
        }
    }

    private static void addChromaColors(CreativeModeTab.Output entries, Block block)
    {
        if (block == null)
        {
            return;
        }

        for (ChromaColor color : ChromaColor.values())
        {
            entries.accept(BlockGreen.colorStack(block, color));
        }
    }
}
