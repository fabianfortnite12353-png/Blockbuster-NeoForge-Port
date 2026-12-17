package mchorse.blockbuster.common.item;

import java.util.List;

import mchorse.blockbuster.common.block.BlockModel;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;

public class ItemBlockModel extends Item
{
    private final BlockModel block;
    private final int lightValue;
    private final String translationKey;

    public ItemBlockModel(BlockModel block, int lightValue)
    {
        super(new Item.Properties());

        this.block = block;
        this.lightValue = lightValue;

        this.translationKey = "item.blockbuster.model" + (lightValue != 0 ? String.valueOf(lightValue) : "") + ".name";
    }

    public BlockModel getBlock()
    {
        return this.block;
    }

    public int getLightValue()
    {
        return this.lightValue;
    }

    @Override
    public String getDescriptionId()
    {
        return this.translationKey;
    }

    @Override
    public String getDescriptionId(ItemStack stack)
    {
        return this.translationKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext world, List<Component> tooltip, TooltipFlag context)
    {
        this.block.appendHoverText(stack, world, tooltip, context);
    }

    public BlockState withLight(BlockState state)
    {
        return state.setValue(BlockModel.LIGHT, this.lightValue);
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        return this.place(new BlockPlaceContext(context));
    }

    public InteractionResult place(BlockPlaceContext context)
    {
        if (!context.canPlace())
        {
            return InteractionResult.FAIL;
        }

        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (stack.isEmpty() || (player != null && !player.mayUseItemAt(pos, context.getClickedFace(), stack)))
        {
            return InteractionResult.FAIL;
        }

        BlockState placement = this.block.getStateForPlacement(context);

        if (placement == null)
        {
            return InteractionResult.FAIL;
        }

        BlockState state = this.withLight(placement);

        if (!world.isUnobstructed(state, pos, CollisionContext.empty()))
        {
            return InteractionResult.FAIL;
        }

        if (!world.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE))
        {
            return InteractionResult.FAIL;
        }

        BlockState placed = world.getBlockState(pos);

        if (placed.is(this.block))
        {
            BlockItem.updateCustomBlockEntityTag(world, player, pos, stack);

            this.block.setPlacedBy(world, pos, placed, player, stack);

            if (player instanceof ServerPlayer serverPlayer)
            {
                CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, pos, stack);
            }
        }

        SoundType sounds = placed.getSoundType();

        world.playSound(player, pos, sounds.getPlaceSound(), SoundSource.BLOCKS,
            (sounds.getVolume() + 1.0F) / 2.0F, sounds.getPitch() * 0.8F);
        world.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, placed));

        if (player == null || !player.getAbilities().instabuild)
        {
            stack.shrink(1);
        }

        return InteractionResult.sidedSuccess(world.isClientSide);
    }
}
