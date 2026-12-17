package mchorse.blockbuster.common.item;

import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.aperture.CameraHandler;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.PacketPlaybackButton;
import mchorse.blockbuster.recording.scene.SceneLocation;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.nbt.CompoundTag;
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

public class ItemPlayback extends Item
{
    @Override
    public String getDescriptionId()
    {
        return "item.blockbuster.playback.name";
    }

    public ItemPlayback()
    {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext world, List<Component> tooltip, TooltipFlag context)
    {
        tooltip.add(Component.translatable("blockbuster.info.playback_button"));

        CompoundTag tag = mchorse.blockbuster.utils.StackNBT.get(stack);

        if (tag == null)
        {
            return;
        }

        if (tag.contains("CameraProfile"))
        {
            tooltip.add(Component.translatable("blockbuster.info.playback_profile", tag.getString("CameraProfile")));
        }
        else if (tag.contains("CameraPlay"))
        {
            tooltip.add(Component.translatable("blockbuster.info.playback_play"));
        }

        if (tag.contains("Scene"))
        {
            tooltip.add(Component.translatable("blockbuster.info.playback_scene", tag.getString("Scene")));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);

        if (!world.isClientSide)
        {
            CompoundTag tag = mchorse.blockbuster.utils.StackNBT.get(stack);

            if (player.isShiftKeyDown() && OpHelper.isPlayerOp((ServerPlayer) player))
            {
                if (tag == null)
                {
                    tag = new CompoundTag();
                }

                String profile = tag.getString("CameraProfile");
                String scene = tag.getString("Scene");

                Dispatcher.sendTo(new PacketPlaybackButton(new SceneLocation(scene),
                    CameraHandler.getModeFromNBT(tag), profile)
                    .withScenes(CommonProxy.scenes.sceneFiles()), (ServerPlayer) player);

                return InteractionResultHolder.success(stack);
            }

            if (tag == null)
            {
                return InteractionResultHolder.pass(stack);
            }

            String scene = tag.getString("Scene");

            if (!scene.isEmpty() && CommonProxy.scenes.toggle(scene, world) && CameraHandler.isApertureLoaded())
            {
                CameraHandler.handlePlaybackItem(player, tag);
            }
        }

        return InteractionResultHolder.success(stack);
    }
}
