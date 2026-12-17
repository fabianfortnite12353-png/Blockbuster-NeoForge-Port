package mchorse.blockbuster.recording.capturing;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.recording.RecordManager;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.RecordRecorder;
import mchorse.blockbuster.recording.RecordUtils;
import mchorse.blockbuster.recording.actions.Action;
import mchorse.blockbuster.recording.actions.AttackAction;
import mchorse.blockbuster.recording.actions.BreakBlockAction;
import mchorse.blockbuster.recording.actions.ChatAction;
import mchorse.blockbuster.recording.actions.CommandAction;
import mchorse.blockbuster.recording.actions.DropAction;
import mchorse.blockbuster.recording.actions.InteractBlockAction;
import mchorse.blockbuster.recording.actions.InteractEntityAction;
import mchorse.blockbuster.recording.actions.ItemUseAction;
import mchorse.blockbuster.recording.actions.ItemUseBlockAction;
import mchorse.blockbuster.recording.actions.MorphAction;
import mchorse.blockbuster.recording.actions.MorphActionAction;
import mchorse.blockbuster.recording.actions.MountingAction;
import mchorse.blockbuster.recording.actions.PlaceBlockAction;
import mchorse.blockbuster.recording.actions.ShootArrowAction;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.metamorph.api.MetamorphEvents;
import mchorse.metamorph.api.events.MorphActionEvent;
import mchorse.metamorph.api.events.MorphEvent;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.blockbuster.fabric.ServerEntityEvents;
import mchorse.blockbuster.fabric.ServerLifecycleEvents;
import mchorse.blockbuster.fabric.ServerWorldEvents;
import mchorse.blockbuster.fabric.AttackEntityCallback;
import mchorse.blockbuster.fabric.PlayerBlockBreakEvents;
import mchorse.blockbuster.fabric.UseBlockCallback;
import mchorse.blockbuster.fabric.UseEntityCallback;
import mchorse.blockbuster.fabric.UseItemCallback;
import mchorse.blockbuster.fabric.ServerMessageEvents;
import mchorse.blockbuster.fabric.ServerPlayConnectionEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import java.util.List;

public class ActionHandler
{
    public static BlockEntity lastTE;

    public static void register()
    {
        UseItemCallback.EVENT.register((player, world, hand) ->
        {
            onItemUse(player, hand);

            return InteractionResultHolder.pass(player.getItemInHand(hand));
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) ->
        {
            onItemUseBlock(player, hand, hitResult);

            return InteractionResult.PASS;
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) ->
        {
            onRightClickEntity(player, hand);

            return InteractionResult.PASS;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) ->
        {
            onPlayerAttack(player);

            return InteractionResult.PASS;
        });

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> onPlayerBreaksBlock(player, pos));

        ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> onServerChatEvent(sender, message.signedContent()));

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> CommonProxy.manager.abort(handler.getPlayer()));

        MetamorphEvents.MORPH_POST.register(ActionHandler::onPlayerMorph);
        MetamorphEvents.MORPH_ACTION.register(ActionHandler::onPlayerMorphAction);

        ServerWorldEvents.LOAD.register((server, world) ->
        {
            if (world.dimension() == Level.OVERWORLD)
            {
                Blockbuster.reloadServerModels(true);
            }
        });

        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> WorldEventListener.onEntityAdded(entity));

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> CommonProxy.damage.reset());
    }

    public static void onItemUse(Player player, InteractionHand hand)
    {
        List<Action> events = CommonProxy.manager.getActions(player);

        if (!player.level().isClientSide() && events != null)
        {
            events.add(new ItemUseAction(hand));
        }
    }

    public static void onItemUseBlock(Player player, InteractionHand hand, BlockHitResult hit)
    {
        List<Action> events = CommonProxy.manager.getActions(player);

        if (!player.level().isClientSide() && events != null)
        {
            captureUseBlock(events, hit.getBlockPos(), hand, hit.getDirection(), hit.getLocation());
        }
    }

    public static void onRightClickEntity(Player player, InteractionHand hand)
    {
        List<Action> events = CommonProxy.manager.getActions(player);

        if (!player.level().isClientSide() && events != null)
        {
            events.add(new InteractEntityAction(hand));
        }
    }

    public static void onPlayerBreaksBlock(Player player, BlockPos pos)
    {
        List<Action> events = CommonProxy.manager.getActions(player);

        if (!player.level().isClientSide() && events != null)
        {
            events.add(new BreakBlockAction(pos, !player.isCreative()));
        }
    }

    public static void onPlayerAttack(Player player)
    {
        List<Action> events = CommonProxy.manager.getActions(player);

        if (!player.level().isClientSide() && events != null)
        {
            captureAttack(events);
        }
    }

    public static void onBlockPlaced(BlockPlaceContext context)
    {
        Player player = context.getPlayer();

        if (player == null || context.getLevel().isClientSide())
        {
            return;
        }

        List<Action> events = CommonProxy.manager.getActions(player);

        if (events != null)
        {
            BlockPos pos = context.getClickedPos();
            BlockState state = context.getLevel().getBlockState(pos);

            capturePlaceBlock(events, pos, state);
        }
    }

    public static void onPlayerUseBucket(Player player, ItemStack stack, BlockHitResult target)
    {
        List<Action> events = CommonProxy.manager.getActions(player);

        if (!player.level().isClientSide() && events != null)
        {
            captureBucket(events, stack, target);
        }
    }

    public static void onPlayerMountsSomething(Player player, Entity mounted, boolean isMounting)
    {
        List<Action> events = CommonProxy.manager.getActions(player);

        if (!player.level().isClientSide() && events != null)
        {
            events.add(new MountingAction(mounted.getUUID(), isMounting));
        }
    }

    public static void onArrowLoose(Player player, int charge)
    {
        List<Action> events = CommonProxy.manager.getActions(player);

        if (!player.level().isClientSide() && events != null)
        {
            events.add(new ShootArrowAction(charge));
        }
    }

    public static void onItemToss(ServerPlayer player, ItemStack stack)
    {
        List<Action> events = CommonProxy.manager.getActions(player);

        if (events != null)
        {
            events.add(new DropAction(stack));
        }
    }

    public static void onServerChatEvent(ServerPlayer player, String message)
    {
        List<Action> events = CommonProxy.manager.getActions(player);

        if (events != null)
        {
            events.add(new ChatAction(message));
        }
    }

    public static void onPlayerCommand(CommandSourceStack source, String command)
    {
        ServerPlayer player = source.getPlayer();

        if (player == null)
        {
            return;
        }

        List<Action> events = CommonProxy.manager.getActions(player);

        if (events != null)
        {
            captureCommand(events, command);
        }
    }

    public static void onPlayerMorph(MorphEvent.Post event)
    {
        Player player = event.player;
        List<Action> events = CommonProxy.manager.getActions(player);

        if (!player.level().isClientSide() && events != null)
        {
            captureMorph(events, event.morph);
        }
    }

    public static void onPlayerMorphAction(MorphActionEvent event)
    {
        Player player = event.player;
        List<Action> events = CommonProxy.manager.getActions(player);

        if (!player.level().isClientSide() && events != null)
        {
            captureMorphAction(events, event.isValid());
        }
    }

    static void captureUseBlock(List<Action> events, BlockPos pos, InteractionHand hand, Direction facing, Vec3 hit)
    {
        if (hit == null)
        {
            events.add(new ItemUseBlockAction(pos, hand, facing));
        }
        else
        {
            events.add(new ItemUseBlockAction(pos, hand, facing, (float) hit.x - pos.getX(), (float) hit.y - pos.getY(), (float) hit.z - pos.getZ()));
        }

        events.add(new InteractBlockAction(pos));
    }

    static void captureAttack(List<Action> events)
    {
        if (!Blockbuster.recordAttackOnSwipe.get())
        {
            events.add(new AttackAction());
        }
    }

    static void captureBucket(List<Action> events, ItemStack stack, BlockHitResult target)
    {
        if (target == null || target.getType() != HitResult.Type.BLOCK)
        {
            return;
        }

        BlockPos pos = target.getBlockPos().relative(target.getDirection());

        if (stack.is(Items.LAVA_BUCKET))
        {
            capturePlaceBlock(events, pos, (byte) 0, "minecraft:flowing_lava");
        }
        else if (stack.is(Items.WATER_BUCKET))
        {
            capturePlaceBlock(events, pos, (byte) 0, "minecraft:flowing_water");
        }
    }

    static void capturePlaceBlock(List<Action> events, BlockPos pos, BlockState state)
    {
        capturePlaceBlock(events, pos, (byte) 0, BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), PlaceBlockAction.stringify(state));
    }

    static void capturePlaceBlock(List<Action> events, BlockPos pos, byte metadata, String block)
    {
        capturePlaceBlock(events, pos, metadata, block, "");
    }

    static void capturePlaceBlock(List<Action> events, BlockPos pos, byte metadata, String block, String state)
    {
        events.add(new PlaceBlockAction(pos, metadata, block, state));
    }

    static void captureCommand(List<Action> events, String command)
    {
        if (!Blockbuster.recordCommands.get())
        {
            return;
        }

        events.add(new CommandAction("/" + command));
    }

    static void captureMorph(List<Action> events, AbstractMorph morph)
    {
        events.add(new MorphAction(morph));
    }

    static void captureMorphAction(List<Action> events, boolean valid)
    {
        if (valid)
        {
            events.add(new MorphActionAction());
        }
    }

    /* Tick drivers */

    public static void onServerTick(MinecraftServer server)
    {
        CommonProxy.manager.tick();
        CommonProxy.scenes.tick();
    }

    public static void onWorldTick(ServerLevel world)
    {
        CommonProxy.scenes.worldTick(world);
    }

    public static void onPlayerTick(ServerPlayer player)
    {
        RecordManager manager = CommonProxy.manager;

        if (manager.recorders.containsKey(player))
        {
            RecordRecorder recorder = manager.recorders.get(player);

            if (player.isRemoved())
            {
                manager.halt(player, true, true);
                RecordUtils.broadcastInfo("recording.dead", recorder.record.filename);
            }
            else
            {
                recorder.record(player);
            }
        }

        /* Advance a player-attached playback (real-player playback or the
         * offset re-record ACTIONS preview) */
        RecordPlayer record = EntityUtils.getRecordPlayer(player);

        if (record != null)
        {
            record.next();

            if (record.isFinished())
            {
                record.stopPlaying();
            }
        }
    }

    public static void onClientPlayerTick(Player player)
    {
        if (player == null || !player.level().isClientSide)
        {
            return;
        }

        RecordPlayer record = EntityUtils.getRecordPlayer(player);

        if (record != null)
        {
            record.next();
        }
    }
}
