package mchorse.blockbuster.common.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ItemActorConfig extends Item
{
    @Override
    public String getDescriptionId()
    {
        return "item.blockbuster.actor_config.name";
    }

    public ItemActorConfig()
    {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext world, List<Component> tooltip, TooltipFlag context)
    {
        tooltip.add(Component.translatable("blockbuster.info.actor_config"));
    }
}
