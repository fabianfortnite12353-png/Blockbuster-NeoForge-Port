package mchorse.blockbuster.common.block;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;

public class BlockDimGreen extends BlockGreen
{
    @Override
    public String getDescriptionId()
    {
        return "tile.blockbuster.dim_green.name";
    }

    public BlockDimGreen(Properties settings)
    {
        super(settings);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext world, List<Component> tooltip, TooltipFlag options)
    {
        super.appendHoverText(stack, world, tooltip, options);

        tooltip.add(Component.translatable("blockbuster.info.dim_green_block"));
    }
}
