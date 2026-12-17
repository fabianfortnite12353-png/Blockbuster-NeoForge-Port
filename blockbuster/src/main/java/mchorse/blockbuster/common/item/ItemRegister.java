package mchorse.blockbuster.common.item;

import mchorse.blockbuster.utils.EntityUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;

public class ItemRegister extends Item
{
    @Override
    public String getDescriptionId()
    {
        return "item.blockbuster.register.name";
    }

    public ItemRegister()
    {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext world, List<Component> tooltip, TooltipFlag context)
    {
        tooltip.add(Component.translatable("blockbuster.info.register"));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand)
    {
        if (!world.isClientSide)
        {
            EntityUtils.sendStatusMessage((ServerPlayer) player, Component.translatable("blockbuster.bye_register_item"));
        }

        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }
}
