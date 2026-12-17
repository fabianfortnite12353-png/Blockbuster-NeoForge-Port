package mchorse.blockbuster.common.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;

public class BlockGreen extends Block
{
    @Override
    public String getDescriptionId()
    {
        return "tile.blockbuster.green.name";
    }

    public static final EnumProperty<ChromaColor> COLOR = EnumProperty.create("color", ChromaColor.class);

    public static Properties chromaSettings()
    {
        return Properties.of()
            .mapColor(MapColor.GRASS)
            .strength(0.0F, 6000000.0F)
            .sound(SoundType.STONE);
    }

    public BlockGreen(Properties settings)
    {
        super(settings);

        this.registerDefaultState(this.getStateDefinition().any().setValue(COLOR, ChromaColor.GREEN));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(COLOR);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state)
    {
        return colorStack(this, state.getValue(COLOR));
    }

    public static ItemStack colorStack(Block block, ChromaColor color)
    {
        ItemStack stack = new ItemStack(block);

        if (color != ChromaColor.GREEN)
        {
            /* 1.21: the vanilla BlockStateTag became the BLOCK_STATE data component ({color: "<name>"}) */
            stack.set(net.minecraft.core.component.DataComponents.BLOCK_STATE, new net.minecraft.world.item.component.BlockItemStateProperties(java.util.Map.of("color", color.getSerializedName())));
        }

        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext world, List<Component> tooltip, TooltipFlag options)
    {
        ChromaColor color = ChromaColor.fromStack(stack);

        tooltip.add(Component.translatable("blockbuster.info.green_block", Component.translatable("blockbuster.chroma_blocks." + color.ordinal())));
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter world, BlockPos pos)
    {
        return 1.0F;
    }
}
