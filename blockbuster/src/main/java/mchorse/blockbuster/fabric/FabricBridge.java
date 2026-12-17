package mchorse.blockbuster.fabric;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class FabricBridge
{
    private FabricBridge()
    {}

    public static void init(IEventBus modBus)
    {
        modBus.addListener(FabricNetworking::register);
        modBus.addListener(FabricBridge::onAttributes);

        IEventBus bus = NeoForge.EVENT_BUS;

        bus.addListener((ServerTickEvent.Pre e) -> ServerTickEvents.START_SERVER_TICK.invoker().onStartTick(e.getServer()));
        bus.addListener((ServerTickEvent.Post e) -> ServerTickEvents.END_SERVER_TICK.invoker().onEndTick(e.getServer()));
        bus.addListener((LevelTickEvent.Pre e) ->
        {
            if (e.getLevel() instanceof ServerLevel level) ServerTickEvents.START_WORLD_TICK.invoker().onStartTick(level);
        });
        bus.addListener((LevelTickEvent.Post e) ->
        {
            if (e.getLevel() instanceof ServerLevel level) ServerTickEvents.END_WORLD_TICK.invoker().onEndTick(level);
        });

        bus.addListener((ServerStartingEvent e) -> ServerLifecycleEvents.SERVER_STARTING.invoker().onServerStarting(e.getServer()));
        bus.addListener((ServerStartedEvent e) -> ServerLifecycleEvents.SERVER_STARTED.invoker().onServerStarted(e.getServer()));
        bus.addListener((ServerStoppingEvent e) -> ServerLifecycleEvents.SERVER_STOPPING.invoker().onServerStopping(e.getServer()));
        bus.addListener((ServerStoppedEvent e) -> ServerLifecycleEvents.SERVER_STOPPED.invoker().onServerStopped(e.getServer()));

        bus.addListener((LevelEvent.Load e) ->
        {
            if (e.getLevel() instanceof ServerLevel level) ServerWorldEvents.LOAD.invoker().onWorldLoad(level.getServer(), level);
        });
        bus.addListener((LevelEvent.Unload e) ->
        {
            if (e.getLevel() instanceof ServerLevel level) ServerWorldEvents.UNLOAD.invoker().onWorldUnload(level.getServer(), level);
        });

        bus.addListener((EntityJoinLevelEvent e) ->
        {
            if (e.getLevel() instanceof ServerLevel level) ServerEntityEvents.ENTITY_LOAD.invoker().onLoad(e.getEntity(), level);
        });

        bus.addListener((PlayerEvent.PlayerLoggedInEvent e) ->
        {
            if (e.getEntity() instanceof ServerPlayer player)
            {
                ServerPlayConnectionEvents.JOIN.invoker().onPlayReady(player.connection,
                    (channel, buf) -> ServerPlayNetworking.send(player, channel, buf), player.server);
            }
        });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) ->
        {
            if (e.getEntity() instanceof ServerPlayer player)
            {
                ServerPlayConnectionEvents.DISCONNECT.invoker().onPlayDisconnect(player.connection, player.server);
            }
        });
        bus.addListener((PlayerEvent.StartTracking e) ->
        {
            if (e.getEntity() instanceof ServerPlayer player) EntityTrackingEvents.START_TRACKING.invoker().onStartTracking(e.getTarget(), player);
        });
        bus.addListener((PlayerEvent.StopTracking e) ->
        {
            if (e.getEntity() instanceof ServerPlayer player) EntityTrackingEvents.STOP_TRACKING.invoker().onStopTracking(e.getTarget(), player);
        });
        bus.addListener((PlayerEvent.Clone e) ->
        {
            if (e.getOriginal() instanceof ServerPlayer old && e.getEntity() instanceof ServerPlayer neu)
            {
                ServerPlayerEvents.COPY_FROM.invoker().copyFromPlayer(old, neu, !e.isWasDeath());
            }
        });
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent e) ->
        {
            if (e.getEntity() instanceof ServerPlayer player)
            {
                ServerLevel from = player.server.getLevel(e.getFrom());
                ServerLevel to = player.server.getLevel(e.getTo());

                ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.invoker().afterChangeWorld(player, from, to);
            }
        });
        bus.addListener((ServerChatEvent e) ->
        {
            ServerPlayer player = e.getPlayer();

            ServerMessageEvents.CHAT_MESSAGE.invoker().onChatMessage(PlayerChatMessage.unsigned(player.getUUID(), e.getRawText()), player,
                ChatType.bind(ChatType.CHAT, player));
        });
        bus.addListener((LivingDeathEvent e) ->
        {
            if (!e.getEntity().level().isClientSide) ServerLivingEntityEvents.AFTER_DEATH.invoker().afterDeath(e.getEntity(), e.getSource());
        });
        bus.addListener((BlockEvent.BreakEvent e) ->
        {
            if (e.getLevel() instanceof ServerLevel level)
            {
                PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(level, e.getPlayer(), e.getPos(), e.getState(), level.getBlockEntity(e.getPos()));
            }
        });

        /* Interaction callbacks */
        bus.addListener((AttackEntityEvent e) ->
        {
            InteractionResult result = AttackEntityCallback.EVENT.invoker().interact(e.getEntity(), e.getEntity().level(), net.minecraft.world.InteractionHand.MAIN_HAND, e.getTarget(), null);

            if (result != InteractionResult.PASS) e.setCanceled(true);
        });
        bus.addListener((PlayerInteractEvent.EntityInteract e) ->
        {
            InteractionResult result = UseEntityCallback.EVENT.invoker().interact(e.getEntity(), e.getLevel(), e.getHand(), e.getTarget(), null);

            if (result != InteractionResult.PASS)
            {
                e.setCancellationResult(result);
                e.setCanceled(true);
            }
        });
        bus.addListener((PlayerInteractEvent.RightClickBlock e) ->
        {
            InteractionResult result = UseBlockCallback.EVENT.invoker().interact(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec());

            if (result != InteractionResult.PASS)
            {
                e.setCancellationResult(result);
                e.setCanceled(true);
            }
        });
        bus.addListener((PlayerInteractEvent.LeftClickBlock e) ->
        {
            InteractionResult result = AttackBlockCallback.EVENT.invoker().interact(e.getEntity(), e.getLevel(), e.getHand(), e.getPos(), e.getFace());

            if (result != InteractionResult.PASS) e.setCanceled(true);
        });
        bus.addListener((PlayerInteractEvent.RightClickItem e) ->
        {
            InteractionResultHolder<net.minecraft.world.item.ItemStack> result = UseItemCallback.EVENT.invoker().interact(e.getEntity(), e.getLevel(), e.getHand());

            if (result != null && result.getResult() != InteractionResult.PASS)
            {
                e.setCancellationResult(result.getResult());
                e.setCanceled(true);
            }
        });

        bus.addListener((AddReloadListenerEvent e) ->
        {
            for (PreparableReloadListener listener : ResourceManagerHelper.SERVER) e.addListener(listener);
        });
    }

    private static void onAttributes(EntityAttributeCreationEvent event)
    {
        FabricDefaultAttributeRegistry.QUEUE.forEach(event::put);
    }
}
