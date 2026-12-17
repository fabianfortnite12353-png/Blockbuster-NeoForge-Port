package mchorse.metamorph.api;

import java.util.ArrayList;
import java.util.List;

import mchorse.metamorph.Metamorph;
import mchorse.metamorph.MetamorphCommon;
import mchorse.metamorph.api.events.SpawnGhostEvent;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.entity.EntityMorph;
import mchorse.metamorph.network.Dispatcher;
import mchorse.metamorph.network.common.PacketBlacklist;
import mchorse.metamorph.network.common.PacketSettings;
import mchorse.metamorph.network.common.creative.PacketMorph;
import mchorse.metamorph.network.common.survival.PacketAcquiredMorphs;
import mchorse.metamorph.network.common.survival.PacketMorphPlayer;
import mchorse.metamorph.network.common.survival.PacketMorphState;
import mchorse.blockbuster.fabric.ServerEntityWorldChangeEvents;
import mchorse.blockbuster.fabric.ServerLivingEntityEvents;
import mchorse.blockbuster.fabric.ServerPlayerEvents;
import mchorse.blockbuster.fabric.ServerEntityEvents;
import mchorse.blockbuster.fabric.ServerTickEvents;
import mchorse.blockbuster.fabric.AttackEntityCallback;
import mchorse.blockbuster.fabric.EntityTrackingEvents;
import mchorse.blockbuster.fabric.ServerPlayConnectionEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public class MorphHandler
{
    public static List<Runnable> FUTURE_TASKS_CLIENT = new ArrayList<Runnable>();
    public static List<Runnable> FUTURE_TASKS_SERVER = new ArrayList<Runnable>();

    private static final List<PendingMorphSync> PENDING_MORPH_SYNCS = new ArrayList<PendingMorphSync>();

    public static void register()
    {
        Dispatcher.register();

        ServerTickEvents.END_SERVER_TICK.register(server ->
        {
            for (ServerPlayer player : server.getPlayerList().getPlayers())
            {
                onPlayerTick(player);
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) ->
        {
            if (!world.isClientSide)
            {
                onPlayerAttack(player, entity);
            }

            return InteractionResult.PASS;
        });

        ServerLivingEntityEvents.AFTER_DEATH.register(MorphHandler::onPlayerKillEntity);

        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) ->
            onPlayerChangeDimension(player));

        ServerPlayerEvents.COPY_FROM.register(MorphHandler::onPlayerClone);

        ServerEntityEvents.ENTITY_LOAD.register((entity, world) ->
        {
            if (entity instanceof ServerPlayer)
            {
                onPlayerSpawn((ServerPlayer) entity);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> playerLogsIn(handler.getPlayer()));

        EntityTrackingEvents.START_TRACKING.register((trackedEntity, player) ->
        {
            if (trackedEntity instanceof Player)
            {
                PENDING_MORPH_SYNCS.add(new PendingMorphSync((Player) trackedEntity, player));
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> flushMorphSyncs());
    }

    /** Deliver the on-track morph resends queued this tick. */
    private static void flushMorphSyncs()
    {
        if (PENDING_MORPH_SYNCS.isEmpty())
        {
            return;
        }

        for (PendingMorphSync sync : PENDING_MORPH_SYNCS)
        {
            if (sync.viewer.hasDisconnected() || sync.tracked.isRemoved())
            {
                continue;
            }

            IMorphing cap = Morphing.get(sync.tracked);

            if (cap != null)
            {
                Dispatcher.sendTo(new PacketMorphPlayer(sync.tracked.getId(), cap.getCurrentMorph()), sync.viewer);
            }
        }

        PENDING_MORPH_SYNCS.clear();
    }

    /** One queued on-track resend: {@code viewer} began tracking {@code tracked}. */
    private static class PendingMorphSync
    {
        final Player tracked;
        final ServerPlayer viewer;

        PendingMorphSync(Player tracked, ServerPlayer viewer)
        {
            this.tracked = tracked;
            this.viewer = viewer;
        }
    }

    public static void onPlayerTick(Player player)
    {
        IMorphing capability = Morphing.get(player);

        runFutureTasks(player);

        if (capability != null)
        {
            float maxHealth = player.getMaxHealth();

            if (maxHealth > IMorphing.REASONABLE_HEALTH_VALUE)
            {
                capability.setLastHealthRatio(player.getHealth() / maxHealth);
            }
        }

        if (capability == null || !capability.isMorphed())
        {
        }

        try
        {
            if (capability != null)
            {
                capability.update(player);
            }
        }
        catch (Exception e)
        {
            Metamorph.LOGGER.error("Morph update threw; force-demorphing to contain the crash", e);

            if (!player.level().isClientSide && capability != null)
            {
                MorphAPI.demorph(player);
            }
        }
    }

    public static void onPlayerAttack(Player player, Entity target)
    {
        IMorphing capability = Morphing.get(player);

        if (capability == null || !capability.isMorphed())
        {
            return;
        }

        AbstractMorph morph = capability.getCurrentMorph();

        if (morph != null)
        {
            morph.attack(target, player);
        }
    }

    public static void onPlayerKillEntity(LivingEntity entity, DamageSource damageSource)
    {
        Entity source = damageSource.getEntity();
        Entity target = entity;

        /* AFTER_DEATH is server-only; the isRemote guard is implicit. */
        if (isFakePlayer(source))
        {
            return;
        }

        if (!(source instanceof Player) || target instanceof Player || Metamorph.preventKillAcquire.get())
        {
            return;
        }

        Player player = (Player) source;
        IMorphing capability = Morphing.get(player);

        if (capability == null)
        {
            return;
        }

        String name = MorphManager.INSTANCE.morphNameFromEntity(target);

        if (!MorphManager.INSTANCE.hasMorph(name))
        {
            Metamorph.log("Morph by key '" + name + "' doesn't exist!");

            return;
        }

        CompoundTag serialized = new CompoundTag();

        target.saveWithoutId(serialized);

        CompoundTag tag = new CompoundTag();

        tag.putString("Name", name);
        tag.put("EntityData", EntityUtils.stripEntityNBT(serialized));

        AbstractMorph morph = MorphManager.INSTANCE.morphFromNBT(tag);
        boolean acquired = capability.acquiredMorph(morph);

        KillReward reward = killReward(Metamorph.acquireImmediately.get(), Metamorph.preventGhosts.get(), acquired);

        if (reward == KillReward.GRANT)
        {
            MorphAPI.acquire(player, morph);

            return;
        }

        if (reward == KillReward.GHOST)
        {
            SpawnGhostEvent.Pre spawnGhostEvent = new SpawnGhostEvent.Pre(player, morph);

            if (MetamorphEvents.SPAWN_GHOST_PRE.invoker().onSpawnGhost(spawnGhostEvent) || spawnGhostEvent.morph == null)
            {
                return;
            }

            morph = spawnGhostEvent.morph;

            EntityMorph ghost =
                new EntityMorph(MetamorphCommon.MORPH, player.level());

            ghost.initialize(player.getUUID(), morph);

            ghost.moveTo(target.getX(), target.getY() + target.getBbHeight() / 2F, target.getZ(),
                target.getYRot(), target.getXRot());

            player.level().addFreshEntity(ghost);

            MetamorphEvents.SPAWN_GHOST_POST.invoker().accept(new SpawnGhostEvent.Post(player, morph));
        }
    }

    /** What a kill is worth, once the config gates have had their say. */
    public enum KillReward
    {
        /** {@code acquire_immediately}: the morph goes straight into the list. */
        GRANT,
        /** The default: a {@code metamorph:morph} ghost spawns on the corpse. */
        GHOST,
        /** {@code prevent_ghosts} + a morph the player already owns. */
        NOTHING
    }

    public static KillReward killReward(boolean acquireImmediately, boolean preventGhosts, boolean acquired)
    {
        if (acquireImmediately && !acquired)
        {
            return KillReward.GRANT;
        }

        if (!preventGhosts || !acquired)
        {
            return KillReward.GHOST;
        }

        return KillReward.NOTHING;
    }

    public static void onPlayerChangeDimension(Player player)
    {
        IMorphing capability = Morphing.get(player);

        if (capability != null && capability.getCurrentMorph() != null)
        {
            capability.getCurrentMorph().onChangeDimension(player, 0, 0);
        }
    }

    public static void onPlayerClone(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive)
    {
        IMorphing morphing = Morphing.get(newPlayer);
        IMorphing oldMorphing = Morphing.get(oldPlayer);

        if (morphing == null || oldMorphing == null)
        {
            return;
        }

        if (Metamorph.keepMorphs.get() || alive)
        {
            morphing.copy(oldMorphing, newPlayer);
        }
    }

    public static void onPlayerSpawn(ServerPlayer player)
    {
        IMorphing morphing = Morphing.get(player);

        if (morphing == null)
        {
            return;
        }

        sendAcquiredMorphs(morphing, player);
        Dispatcher.sendTo(new PacketMorphState(player, morphing), player);
    }

    public static void playerLogsIn(ServerPlayer player)
    {
        IMorphing capability = Morphing.get(player);

        if (capability == null)
        {
            return;
        }

        sendAcquiredMorphs(capability, player);

        /* Ensure the player is (re)morphed so its abilities are active. */
        if (capability.isMorphed())
        {
            capability.getCurrentMorph().morph(player);
        }

        Dispatcher.sendTo(new PacketBlacklist(MorphManager.INSTANCE.activeBlacklist), player);
        Dispatcher.sendTo(new PacketSettings(MorphManager.INSTANCE.activeSettings), player);
        Dispatcher.sendTo(new PacketMorphState(player, capability), player);
    }

    private static void sendAcquiredMorphs(IMorphing cap, ServerPlayer player)
    {
        Dispatcher.sendTo(new PacketMorph(cap.getCurrentMorph()), player);
        Dispatcher.sendTo(new PacketAcquiredMorphs(cap.getAcquiredMorphs()), player);
    }

    public static LivingEntity filterAttackTarget(Mob source, LivingEntity target)
    {
        if (Metamorph.disableMorphDisguise.get())
        {
            return target;
        }

        if (target instanceof Player player)
        {
            IMorphing morphing = Morphing.get(player);

            if (morphing == null || !morphing.isMorphed())
            {
                return target;
            }

            AbstractMorph currentMorph = morphing.getCurrentMorph();

            if (currentMorph != null && currentMorph.getSettings().hostile && source.getLastHurtByMob() != target)
            {
                return null;
            }
        }

        return target;
    }

    private static boolean isFakePlayer(Entity source)
    {
        return false;
    }

    private static void runFutureTasks(Player player)
    {
        drainFutureTasks(player.level().isClientSide);
    }

    public static void drainFutureTasks(boolean client)
    {
        if (client && !FUTURE_TASKS_CLIENT.isEmpty())
        {
            FUTURE_TASKS_CLIENT.remove(0).run();
        }

        if (!client && !FUTURE_TASKS_SERVER.isEmpty())
        {
            FUTURE_TASKS_SERVER.remove(0).run();
        }
    }
}
