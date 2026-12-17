package mchorse.blockbuster.common.block;

import java.util.List;
import java.util.Objects;
import java.util.function.IntFunction;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.common.GuiHandler;
import mchorse.blockbuster.common.tileentity.TileEntityModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BlockModel extends Block implements EntityBlock, LiquidBlockContainer
{
    @Override
    public String getDescriptionId()
    {
        return "tile.blockbuster.model.name";
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip, TooltipFlag options)
    {
        tooltip.add(Component.translatable("blockbuster.info.model_block"));
    }

    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);

    public static IntFunction<ItemStack> itemStackProvider;

    public BlockModel(Properties settings)
    {
        super(settings);

        this.registerDefaultState(this.getStateDefinition().any().setValue(LIGHT, 0));
    }

    @SuppressWarnings("unchecked")
    public static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> validateTicker(BlockEntityType<A> givenType, BlockEntityType<E> expectedType, BlockEntityTicker<? super E> ticker)
    {
        return expectedType == givenType ? (BlockEntityTicker<A>) ticker : null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(LIGHT);
    }

    public static ItemStack getItemStack(int meta)
    {
        int light = (meta >= 0 && meta <= 15) ? meta : 0;

        if (itemStackProvider != null)
        {
            return itemStackProvider.apply(light);
        }

        /* Only reachable in tests that boot without registerContent(). */
        return ItemStack.EMPTY;
    }

    public ItemStack getItemStack(BlockState state)
    {
        return getItemStack(state.getValue(LIGHT));
    }

    public ItemStack setTENBTtoStack(ItemStack stack, TileEntityModel teModel)
    {
        CompoundTag tag = teModel.saveWithFullMetadata(teModel.getLevel() == null ? net.minecraft.core.RegistryAccess.EMPTY : teModel.getLevel().registryAccess());
        CompoundTag block = new CompoundTag();

        tag.remove("x");
        tag.remove("y");
        tag.remove("z");

        block.put("BlockEntityTag", tag);

        CompoundTag defaultMorph = TileEntityModel.getDefaultMorph() == null
            ? null : TileEntityModel.getDefaultMorph().toNBT();

        boolean cleanDefault = tag.size() == 2 && tag.contains("id") && tag.contains("Morph")
            && Objects.equals(tag.get("Morph"), defaultMorph);

        if (!cleanDefault)
        {
            stack.set(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA, net.minecraft.world.item.component.CustomData.of(tag));
        }

        return stack;
    }

    /* Pick-block + drops */

    @Override
    public ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state)
    {
        ItemStack stack = getItemStack(state);

        if (stack.isEmpty())
        {
            return super.getCloneItemStack(world, pos, state);
        }

        TileEntityModel model = new TileEntityModel();

        model.getSettings().setLightValue(state.getValue(LIGHT));
        this.setTENBTtoStack(stack, model);

        return stack;
    }

    @Override
    public void playerDestroy(Level world, Player player, BlockPos pos, BlockState state, BlockEntity be, ItemStack tool)
    {
        if (!world.isClientSide && !player.getAbilities().instabuild)
        {
            ItemStack stack = getItemStack(state);

            if (!stack.isEmpty() && be instanceof TileEntityModel model)
            {
                this.setTENBTtoStack(stack, model);
                Containers.dropContents(world, pos, NonNullList.withSize(1, stack));
            }
        }

        super.playerDestroy(world, player, pos, state, be, tool);
    }

    /* Placement */

    public static float placementYaw(boolean sneaking, float yaw)
    {
        return sneaking ? Mth.wrapDegrees(180 - yaw) : 0;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx)
    {
        return this.defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
    {
        super.setPlacedBy(world, pos, state, placer, stack);

        boolean hasTag = stack.has(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA);

        if (placer != null && placer.isShiftKeyDown() && !hasTag)
        {
            BlockEntity be = world.getBlockEntity(pos);

            if (be instanceof TileEntityModel model)
            {
                model.getSettings().setRy(placementYaw(true, placer.getYRot()));
                model.setChanged();
            }
        }
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit)
    {
        if (world.isClientSide)
        {
            GuiHandler.openModelBlock(player, pos.getX(), pos.getY(), pos.getZ());
        }

        return InteractionResult.SUCCESS;
    }

    /* Block entity */

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityModel(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type)
    {
        return validateTicker(type, Blockbuster.MODEL_BLOCK_TILE,
            (theWorld, blockPos, blockState, blockEntity) -> ((TileEntityModel) blockEntity).update(theWorld));
    }

    /* Visual / collision properties */

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.INVISIBLE;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context)
    {
        return Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context)
    {
        BlockEntity te = world.getBlockEntity(pos);

        if (te instanceof TileEntityModel model && model.getSettings().isBlockHitbox())
        {
            return Shapes.block();
        }

        return Shapes.empty();
    }

    @Override
    public boolean canPlaceLiquid(@Nullable Player player, BlockGetter world, BlockPos pos, BlockState state, Fluid fluid)
    {
        return false;
    }

    @Override
    public boolean placeLiquid(LevelAccessor world, BlockPos pos, BlockState state, FluidState fluidState)
    {
        return false;
    }

    @Override
    public boolean canBeReplaced(BlockState state, Fluid fluid)
    {
        return false;
    }
}
