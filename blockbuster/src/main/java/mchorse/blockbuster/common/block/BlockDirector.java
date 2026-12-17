package mchorse.blockbuster.common.block;

import mchorse.blockbuster.common.tileentity.TileEntityDirector;
import mchorse.blockbuster.utils.EntityUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BlockDirector extends Block implements EntityBlock
{
    /** The playing-state property of the director block. */
    public static final BooleanProperty PLAYING = BooleanProperty.create("playing");

    /** The hidden-state property of the director block. */
    public static final BooleanProperty HIDDEN = BooleanProperty.create("hidden");

    public static final String YOUTUBE_URL = "https://youtu.be/nMOb8RnuyuE";
    public static final String BILIBILI_URL = "https://bilibili.com/video/BV1SV41117Pm";

    public BlockDirector(Properties settings)
    {
        super(settings);

        this.registerDefaultState(this.getStateDefinition().any().setValue(PLAYING, false).setValue(HIDDEN, false));
    }

    @Override
    public String getDescriptionId()
    {
        return "tile.blockbuster.director.name";
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(PLAYING, HIDDEN);
    }

    /* Hidden ghost mode */

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return state.getValue(HIDDEN) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter world, BlockPos pos)
    {
        return state.getValue(HIDDEN) ? Shapes.empty() : Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context)
    {
        return state.getValue(HIDDEN) ? Shapes.empty() : Shapes.block();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context)
    {
        return Shapes.block();
    }

    /* Redstone */

    @Override
    public boolean isSignalSource(BlockState state)
    {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter world, BlockPos pos, Direction direction)
    {
        return weakPower(state.getValue(PLAYING), direction);
    }

    public static int weakPower(boolean playing, Direction direction)
    {
        return (playing && direction == Direction.WEST) || (!playing && direction == Direction.EAST) ? 15 : 0;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit)
    {
        if (!world.isClientSide && player instanceof ServerPlayer serverPlayer)
        {
            EntityUtils.sendStatusMessage(serverPlayer, Component.translatable("blockbuster.bye_director_block"));

            MutableComponent link = Component.translatable("blockbuster.bye_director_block_guide");
            MutableComponent youtube = Component.translatable("blockbuster.bye_director_block_guide_watch");
            String url = getUrl(serverPlayer);

            youtube.setStyle(Style.EMPTY
                .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(url)))
                .withColor(ChatFormatting.GRAY)
                .withUnderlined(true));

            serverPlayer.sendSystemMessage(link.append(youtube).append(Component.literal(".")));
        }

        return InteractionResult.SUCCESS;
    }

    public static String getUrl(ServerPlayer player)
    {
        String language = player.clientInformation().language();

        return chinese(language) ? BILIBILI_URL : YOUTUBE_URL;
    }

    public static boolean chinese(String language)
    {
        return language != null && language.startsWith("zh_");
    }

    /* Block entity */

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityDirector(pos, state);
    }
}
