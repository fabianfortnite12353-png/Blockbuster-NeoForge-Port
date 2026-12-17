package mchorse.blockbuster.common.entity;

import com.mojang.authlib.GameProfile;
import javax.vecmath.Vector3d;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.render.IRenderLast;
import mchorse.blockbuster.client.render.RenderLastSort;
import mchorse.blockbuster.common.GuiHandler;
import mchorse.blockbuster.common.item.ItemActorConfig;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.PacketActorSpawnData;
import mchorse.blockbuster.network.common.PacketModifyActor;
import mchorse.blockbuster.network.common.recording.PacketSyncTick;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.recording.data.Record;
import mchorse.metamorph.api.Morph;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.models.IMorphProvider;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.Queue;

public class EntityActor extends PathfinderMob implements IMorphProvider, IRenderLast
{
    public boolean invisible = false;

    public boolean enableBurning = true;

    /** Whether this actor was attached to a director block / scene. */
    public boolean wasAttached = false;

    public boolean renderLast = false;

    @Override
    public Vector3d getRenderLastPos(float partialTicks)
    {
        return RenderLastSort.lerpPos(
            this.xo, this.getX(), this.yo, this.getY(), this.zo, this.getZ(), partialTicks);
    }

    public Morph morph = new Morph();

    public int pauseOffset = -1;
    public AbstractMorph pausePreviousMorph;
    public int pausePreviousOffset = -1;
    public boolean forceMorph;

    public final Queue<PacketModifyActor> modify = new ArrayDeque<PacketModifyActor>();

    public RecordPlayer playback;

    public boolean manual = false;

    public boolean isMounted;

    public float roll;
    public float prevRoll;

    public EntityFakePlayer fakePlayer;

    public EntityActor(EntityType<? extends EntityActor> type, Level world)
    {
        super(type, world);

        this.setPersistenceRequired();

        this.createFakePlayer(world);
    }

    private void createFakePlayer(Level world)
    {
        try
        {
            this.fakePlayer = new EntityFakePlayer(world, this, EntityFakePlayer.profile());
            this.fakePlayer.getAbilities().instabuild = true;
        }
        catch (Exception e)
        {
            this.fakePlayer = null;

            Blockbuster.LOGGER.warn("Failed to create an actor's fake player - actor interaction actions will be skipped", e);
        }
    }

    public EntityActor(Level world)
    {
        this(Blockbuster.ACTOR, world);
    }

    @Override
    public AbstractMorph getMorph()
    {
        return this.morph.get();
    }

    public void applyModifyPacket(PacketModifyActor message)
    {
        this.forceMorph = message.forceMorph;

        if (message.offset >= 0)
        {
            this.invisible = message.invisible;
            this.applyPause(message.morph, message.offset, message.previous, message.previousOffset, this.forceMorph);

            if (this.forceMorph)
            {
                this.pauseOffset = -1;
                this.pausePreviousMorph = null;
                this.pausePreviousOffset = -1;
                this.forceMorph = false;
            }
        }
        else
        {
            this.modify(message.morph, message.invisible, false);
        }
    }

    public void modify(AbstractMorph morph, boolean invisible, boolean notify)
    {
        if (this.forceMorph)
        {
            this.morph.setDirect(morph);
        }
        else
        {
            this.morph.set(morph);
        }

        this.invisible = invisible;

        if (!this.level().isClientSide && notify)
        {
            this.notifyPlayers();
        }
    }

    public void morph(AbstractMorph morph, boolean force)
    {
        this.pauseOffset = -1;
        this.pausePreviousMorph = null;
        this.pausePreviousOffset = -1;
        this.forceMorph = force;

        this.morph.set(morph);
    }

    public void morphPause(AbstractMorph morph, int offset, AbstractMorph previous, int previousOffset, boolean resume)
    {
        this.pauseOffset = offset;
        this.pausePreviousMorph = previous;
        this.pausePreviousOffset = previousOffset;
        this.forceMorph = resume;

        this.morph.setDirect(morph);
    }

    public void applyPause(AbstractMorph morph, int offset, AbstractMorph previous, int previousOffset, boolean resume)
    {
        this.morphPause(morph, offset, previous, previousOffset, resume);

        MorphUtils.pause(previous, null, previousOffset);
        MorphUtils.pause(morph, previous, offset);

        if (resume)
        {
            MorphUtils.resume(morph);
        }
    }

    public void notifyPlayers()
    {
        if (!this.manual && this.playback != null)
        {
            this.playback.sendToTracked(new PacketModifyActor(this));
        }
    }

    @Override
    protected void registerGoals()
    {}

    @Override
    public boolean removeWhenFarAway(double distanceSquared)
    {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance)
    {
        double edge = this.getBoundingBox().getSize();

        if (Double.isNaN(edge))
        {
            edge = 1.0D;
        }

        return inRenderRange(edge, Blockbuster.actorRenderingRange.get(), distance);
    }

    public static boolean inRenderRange(double averageEdge, int range, double distanceSquared)
    {
        double d = averageEdge * range;

        return distanceSquared < d * d;
    }

    @Override
    public boolean isOnFire()
    {
        return this.enableBurning && super.isOnFire();
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);

        if (stack.isEmpty())
        {
            if (shouldMount(this.level().isClientSide, Blockbuster.actorDisableRiding.get(), player.isShiftKeyDown()))
            {
                player.startRiding(this);
            }

            return InteractionResult.SUCCESS;
        }
        else if (stack.getItem() instanceof ItemActorConfig)
        {
            if (!this.level().isClientSide)
            {
                GuiHandler.open(player, GuiHandler.ACTOR, this.getId(), 0, 0);
            }

            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    public static boolean shouldMount(boolean client, boolean disableRiding, boolean sneaking)
    {
        return !client && !disableRiding && !sneaking;
    }

    @Override
    public void tick()
    {
        super.tick();

        if (this.fakePlayer != null)
        {
            this.fakePlayer.tick();
        }
    }

    @Override
    public void baseTick()
    {
        boolean spawn = this.level().isClientSide && this.tickCount < 2;
        Record record = this.playback == null ? null : this.playback.record;

        spawn &= record != null && record.getFrame(0) != null;

        if (spawn)
        {
            this.playback.applyFrame(this.playback.tick - 1, this, true);

            Frame frame = record.getFrameSafe(this.playback.tick - record.preDelay - 1);

            if (frame.hasBodyYaw)
            {
                this.yBodyRot = frame.bodyYaw;
            }
        }

        super.baseTick();

        if (spawn && this.playback.playing)
        {
            this.playback.applyFrame(this.playback.tick, this, true);

            Frame frame = record.getFrameSafe(this.playback.tick - record.preDelay);

            if (frame.hasBodyYaw)
            {
                this.yBodyRot = frame.bodyYaw;
            }
        }
    }

    @Override
    public void aiStep()
    {
        if (!this.level().isClientSide && this.playback != null && this.playback.playing && !this.manual)
        {
            int tick = this.playback.tick;

            if (this.playback.isFinished() && !this.noPhysics)
            {
                this.playback.stopPlaying();
            }
            else if (tick != 0 && tick % Blockbuster.recordSyncRate.get() == 0)
            {
                Dispatcher.sendToTracked(this, new PacketSyncTick(this.getId(), tick));
            }
        }

        if (this.noPhysics && !this.level().isClientSide)
        {
            if (this.playback != null)
            {
                this.playback.next();
            }

            return;
        }

        this.pickUpNearByItems();

        if (this.playback != null)
        {
            if (this.manual)
            {
                this.playback.applyFrame(this.playback.tick, this, true);
                this.playback.applyAction(this.playback.tick, this, true);
                this.playback.tick++;
            }
            else
            {
                this.playback.next();
            }
        }

        if (this.level().isClientSide && this.lerpSteps > 0)
        {
            double d0 = this.getX() + (this.lerpX - this.getX()) / this.lerpSteps;
            double d1 = this.getY() + (this.lerpY - this.getY()) / this.lerpSteps;
            double d2 = this.getZ() + (this.lerpZ - this.getZ()) / this.lerpSteps;

            this.lerpSteps--;
            this.setPos(d0, d1, d2);
        }
        else if (!this.isEffectiveAi())
        {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));
        }

        Vec3 velocity = this.getDeltaMovement();
        double motionX = Math.abs(velocity.x) < 0.005D ? 0.0D : velocity.x;
        double motionY = Math.abs(velocity.y) < 0.005D ? 0.0D : velocity.y;
        double motionZ = Math.abs(velocity.z) < 0.005D ? 0.0D : velocity.z;

        this.setDeltaMovement(motionX, motionY, motionZ);

        this.updateSwingTime();

        /* Make foot steps sound more player-like */
        if (!this.level().isClientSide && this.isPlaying() && this.playback.tick < this.playback.record.frames.size() - 1 && !this.isShiftKeyDown() && this.onGround())
        {
            Frame current = this.playback.record.frames.get(this.playback.tick);
            Frame next = this.playback.record.frames.get(this.playback.tick + 1);

            double dx = next.x - current.x;
            double dy = next.y - current.y;
            double dz = next.z - current.z;

            this.walkDist = this.walkDist + (float) Math.sqrt(dx * dx + dz * dz) * 0.32F;
            this.moveDist = this.moveDist + (float) Math.sqrt(dx * dx + dy * dy + dz * dz) * 0.32F;
        }

        if (this.playback != null)
        {
            double posX = this.getX();
            double posY = this.getY();
            double posZ = this.getZ();
            double prevPosX = this.xo;
            double prevPosY = this.yo;
            double prevPosZ = this.zo;

            /* Trigger pressure playback */
            this.travel(new Vec3(this.xxa, this.yya, this.zza));

            /* Restore the position from the playback which fixes weird sliding */
            this.setPos(posX, posY, posZ);
            this.xo = prevPosX;
            this.yo = prevPosY;
            this.zo = prevPosZ;
        }
        else
        {
            /* Trigger pressure playback */
            this.travel(new Vec3(this.xxa, this.yya, this.zza));
        }
    }

    private void pickUpNearByItems()
    {
        if (this.level().isClientSide || this.dead)
        {
            return;
        }

        for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class, pickupBox(this.getBoundingBox()), entity -> true))
        {
            if (!item.isRemoved() && !item.getItem().isEmpty() && !item.hasPickUpDelay())
            {
                this.take(item, 1);
                item.discard();
            }
        }
    }

    static AABB pickupBox(AABB bounds)
    {
        return bounds.expandTowards(1.0D, 0.0D, 1.0D);
    }

    @Override
    protected void checkFallDamage(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition)
    {
        if (!this.level().isClientSide && Blockbuster.actorFallDamage.get() && this.playback != null && this.playback.record != null)
        {
            int tick = this.playback.getTick();

            /* Override onGround field */
            if (tick >= 1 && tick < this.playback.record.frames.size())
            {
                onGround = this.playback.record.frames.get(tick - 1).onGround;
                this.setOnGround(onGround);
            }
        }

        super.checkFallDamage(heightDifference, onGround, state, landedPosition);
    }

    public boolean isPlaying()
    {
        return this.playback != null && this.playback.playing && !this.playback.isFinished();
    }

    @Override
    protected float tickHeadTurn(float bodyRotation, float distance)
    {
        boolean shouldAutoAlign = true;

        if (Blockbuster.actorPlaybackBodyYaw.get() && this.playback != null && this.playback.record != null)
        {
            Frame previous = this.playback.record.getFrame(this.playback.getTick() - 1);
            Frame frame = this.playback.getCurrentFrame();

            if (frame != null && frame.hasBodyYaw)
            {
                this.yBodyRot = frame.bodyYaw;
                this.yBodyRotO = previous == null || !this.playback.playing ? frame.bodyYaw : previous.bodyYaw;

                shouldAutoAlign = false;
            }
        }

        if (shouldAutoAlign)
        {
            float tempBodyYaw = Mth.wrapDegrees(bodyRotation - this.yBodyRot);
            this.yBodyRot += tempBodyYaw * 0.3F;
            tempBodyYaw = Mth.wrapDegrees(this.getYRot() - this.yBodyRot);
            boolean isBackwards = tempBodyYaw < -90.0F || tempBodyYaw >= 90.0F;

            if (tempBodyYaw < -75.0F)
            {
                tempBodyYaw = -75.0F;
            }

            if (tempBodyYaw >= 75.0F)
            {
                tempBodyYaw = 75.0F;
            }

            this.yBodyRot = this.getYRot() - tempBodyYaw;

            if (tempBodyYaw * tempBodyYaw > 2500.0F)
            {
                this.yBodyRot += tempBodyYaw * 0.2F;
            }

            if (isBackwards)
            {
                distance *= -1.0F;
            }
        }

        AbstractMorph morph = this.morph.get();

        if (morph != null)
        {
            morph.update(this);
        }

        while (!this.modify.isEmpty())
        {
            this.applyModifyPacket(this.modify.poll());
        }

        return distance;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData)
    {
        CompoundTag tag = new CompoundTag();

        tag.putString("Name", "blockbuster.steve");
        this.morph.setDirect(MorphManager.INSTANCE.morphFromNBT(tag));

        return super.finalizeSpawn(world, difficulty, spawnReason, entityData);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player)
    {
        super.startSeenByPlayer(player);

        if (this.wasAttached && this.playback == null)
        {
            this.discard();
        }

        Dispatcher.sendTo(new PacketActorSpawnData(this), player);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag)
    {
        super.readAdditionalSaveData(tag);

        this.morph.setDirect(MorphManager.INSTANCE.morphFromNBT(tag.getCompound("Morph")));
        this.invisible = tag.getBoolean("Invisible");
        this.enableBurning = tag.getBoolean("EnableBurning");
        this.wasAttached = tag.getBoolean("WasAttached");

        if (!this.level().isClientSide)
        {
            this.notifyPlayers();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag)
    {
        super.addAdditionalSaveData(tag);

        if (!this.morph.isEmpty())
        {
            tag.put("Morph", this.morph.get().toNBT());
        }

        tag.putBoolean("Invisible", this.invisible);
        tag.putBoolean("EnableBurning", this.enableBurning);
        tag.putBoolean("WasAttached", this.wasAttached);
    }

    public static class EntityFakePlayer extends Player
    {
        public static final String NAME = "xXx_Fake_Player_420_xXx";

        public static GameProfile profile()
        {
            return new GameProfile(UUIDUtil.createOfflinePlayerUUID(NAME), NAME);
        }

        public EntityActor actor;

        public EntityFakePlayer(Level world, EntityActor actor, GameProfile profile)
        {
            super(world, BlockPos.ZERO, 0.0F, profile);

            this.actor = actor;
        }

        @Override
        public boolean isSpectator()
        {
            return false;
        }

        @Override
        public boolean isCreative()
        {
            return false;
        }

        @Override
        public void tick()
        {
            if (this.actor == null)
            {
                return;
            }

            if (this.actor.isRemoved())
            {
                this.discard();

                return;
            }

            this.refreshDimensions();

            if (this.actor.getVehicle() != this)
            {
                this.setPos(this.actor.getX(), this.actor.getY(), this.actor.getZ());
            }

            this.setBoundingBox(this.actor.getBoundingBox());

            this.setYRot(this.actor.getYRot());
            this.setXRot(this.actor.getXRot());

            if (!Objects.equals(this.getItemBySlot(EquipmentSlot.MAINHAND), this.actor.getMainHandItem()))
            {
                this.setItemSlot(EquipmentSlot.MAINHAND, this.actor.getMainHandItem());
            }

            if (!Objects.equals(this.getItemBySlot(EquipmentSlot.OFFHAND), this.actor.getOffhandItem()))
            {
                this.setItemSlot(EquipmentSlot.OFFHAND, this.actor.getOffhandItem());
            }
        }

        @Override
        public EntityDimensions getDefaultDimensions(Pose pose)
        {
            return this.actor == null ? super.getDefaultDimensions(pose) : this.actor.getDefaultDimensions(pose);
        }

        @Override
        public OptionalInt openMenu(MenuProvider factory)
        {
            if (this.containerMenu != this.inventoryMenu)
            {
                this.closeContainer();
            }

            AbstractContainerMenu handler = factory == null ? null : factory.createMenu(0, this.getInventory(), this);

            if (handler != null)
            {
                this.containerMenu = handler;
            }

            return OptionalInt.empty();
        }

        @Override
        public void closeContainer()
        {
            if (this.containerMenu != null)
            {
                this.containerMenu.removed(this);
            }

            super.closeContainer();
        }

        @Override
        public void load(CompoundTag nbt)
        {
            this.discard();
        }

        @Override
        public CompoundTag saveWithoutId(CompoundTag nbt)
        {
            return nbt;
        }

        @Override
        public boolean shouldBeSaved()
        {
            return false;
        }
    }
}
