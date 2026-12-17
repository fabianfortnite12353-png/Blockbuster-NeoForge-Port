package mchorse.blockbuster.recording.data;

import mchorse.blockbuster.aperture.CameraHandler;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.recording.scene.Replay;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public class Frame
{
    /* Position */
    public double x;
    public double y;
    public double z;

    /* Rotation */
    public float yaw;
    public float yawHead;
    public float pitch;

    public boolean hasBodyYaw;
    public float bodyYaw;

    /* Mount's data */
    public float mountYaw;
    public float mountPitch;

    public boolean isMounted;

    /* Motion */
    public double motionX;
    public double motionY;
    public double motionZ;

    /* Fall distance */
    public float fallDistance;

    /* Entity flags */
    public boolean isAirBorne;
    public boolean isSneaking;
    public boolean isSprinting;
    public boolean onGround;
    public boolean flyingElytra;

    /* Client data */
    public float roll;

    /* Active hand */
    public int activeHands;

    private int hotbarSlot;
    private int foodLevel;
    private int totalExperience;

    /* Methods for retrieving/applying state data */

    /**
     * Set frame fields from player entity.
     */
    public void fromPlayer(Player player)
    {
        Entity mount = player.isPassenger() ? player.getVehicle() : player;

        /* Position and rotation */
        this.x = mount.getX();
        this.y = player.isPassenger() && player.getVehicle().getY() > player.getY() ? player.getY() : mount.getY();
        this.z = mount.getZ();

        this.yaw = player.getYRot();
        this.yawHead = player.getYHeadRot();
        this.pitch = player.getXRot();

        this.hasBodyYaw = true;
        this.bodyYaw = player.yBodyRot;

        /* Mount information */
        this.isMounted = mount != player;

        if (this.isMounted)
        {
            this.mountYaw = mount.getYRot();
            this.mountPitch = mount.getXRot();
        }

        /* Motion and fall distance */
        this.motionX = mount.getDeltaMovement().x;
        this.motionY = mount.getDeltaMovement().y;
        this.motionZ = mount.getDeltaMovement().z;

        this.fallDistance = mount.fallDistance;

        /* States */
        this.isSprinting = mount.isSprinting();
        this.isSneaking = player.isShiftKeyDown();
        this.flyingElytra = player.isFallFlying();

        this.isAirBorne = mount.hasImpulse;
        this.onGround = mount.onGround();

        /* Active hands */
        this.activeHands = player.isUsingItem() ? (player.getUsedItemHand() == InteractionHand.OFF_HAND ? 2 : 1) : 0;

        if (player.level().isClientSide)
        {
            this.fromPlayerClient(player);
        }

        this.hotbarSlot = player.getInventory().selected;
        this.foodLevel = player.getFoodData().getFoodLevel();
        this.totalExperience = player.totalExperience;
    }

    private void fromPlayerClient(Player player)
    {
        this.roll = CameraHandler.getRoll();
    }

    public void apply(LivingEntity actor, boolean force)
    {
        this.apply(actor, null, force);
    }

    public void apply(LivingEntity actor, @Nullable Replay replay, boolean force)
    {
        boolean isRemote = actor.level().isClientSide;

        Entity mount = actor.isPassenger() ? actor.getVehicle() : actor;

        if (mount instanceof EntityActor)
        {
            mount = actor;
        }

        if (actor instanceof EntityActor)
        {
            EntityActor theActor = (EntityActor) actor;

            theActor.isMounted = this.isMounted;
            theActor.roll = this.roll;
        }

        if (this.isMounted)
        {
            mount.yRotO = mount.getYRot();
            mount.xRotO = mount.getXRot();
        }

        actor.yRotO = actor.getYRot();
        actor.xRotO = actor.getXRot();
        actor.yHeadRotO = actor.getYHeadRot();

        /* Inject frame's values into actor */
        if (!isRemote || force)
        {
            mount.setPos(this.x, this.y, this.z);
        }

        /* Rotation */
        if (isRemote || force)
        {
            if (this.isMounted)
            {
                mount.setYRot(this.mountYaw);
                mount.setXRot(this.mountPitch);

                if (actor == mount)
                {
                    actor.setPos(this.x, this.y, this.z);
                }
            }

            actor.setYRot(this.yaw);
            actor.setXRot(this.pitch);
            actor.setYHeadRot(this.yawHead);

            if (isRemote)
            {
                actor.lerpYRot = this.yaw;
                actor.lerpXRot = this.pitch;
                actor.lerpYHeadRot = this.yawHead;
            }
        }

        /* Motion and fall distance */
        mount.setDeltaMovement(this.motionX, this.motionY, this.motionZ);

        mount.fallDistance = this.fallDistance;

        /* Booleans */
        if (!isRemote || force)
        {
            mount.setSprinting(this.isSprinting);
            actor.setShiftKeyDown(this.isSneaking);

            this.setFlag(actor, Entity.FLAG_FALL_FLYING, this.flyingElytra);
        }

        mount.hasImpulse = this.isAirBorne;
        mount.setOnGround(this.onGround);

        if (!isRemote)
        {
            if (this.activeHands > 0 && !actor.isUsingItem())
            {
                actor.startUsingItem(this.activeHands == 1 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
            }
            else if (this.activeHands == 0 && actor.isUsingItem())
            {
                actor.releaseUsingItem();
            }
        }

        if (actor instanceof Player)
        {
            Player player = (Player) actor;
            player.getInventory().selected = this.hotbarSlot;

            if (replay != null && replay.playBackXPFood)
            {
                player.getFoodData().setFoodLevel(this.foodLevel);
                player.giveExperiencePoints(this.totalExperience - player.totalExperience);
            }
        }
    }

    private void setFlag(LivingEntity actor, int i, boolean flag)
    {
        actor.setSharedFlag(i, flag);
    }

    /**
     * Create a copy of this frame
     */
    public Frame copy()
    {
        Frame frame = new Frame();

        frame.x = this.x;
        frame.y = this.y;
        frame.z = this.z;

        frame.yaw = this.yaw;
        frame.yawHead = this.yawHead;
        frame.pitch = this.pitch;

        frame.hasBodyYaw = this.hasBodyYaw;
        frame.bodyYaw = this.bodyYaw;

        frame.isMounted = this.isMounted;

        if (frame.isMounted)
        {
            frame.mountYaw = this.mountYaw;
            frame.mountPitch = this.mountPitch;
        }

        frame.motionX = this.motionX;
        frame.motionY = this.motionY;
        frame.motionZ = this.motionZ;

        frame.fallDistance = this.fallDistance;

        frame.isAirBorne = this.isAirBorne;
        frame.isSneaking = this.isSneaking;
        frame.isSprinting = this.isSprinting;
        frame.onGround = this.onGround;
        frame.flyingElytra = this.flyingElytra;

        frame.activeHands = this.activeHands;

        frame.roll = this.roll;

        frame.hotbarSlot = this.hotbarSlot;
        frame.foodLevel = this.foodLevel;
        frame.totalExperience = this.totalExperience;

        return frame;
    }

    /* Save/load frame instance */
    public void toBytes(FriendlyByteBuf buf)
    {
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);

        buf.writeFloat(this.yaw);
        buf.writeFloat(this.yawHead);
        buf.writeFloat(this.pitch);

        buf.writeBoolean(this.hasBodyYaw);

        if (this.hasBodyYaw)
        {
            buf.writeFloat(this.bodyYaw);
        }

        buf.writeBoolean(this.isMounted);

        if (this.isMounted)
        {
            buf.writeFloat(this.mountYaw);
            buf.writeFloat(this.mountPitch);
        }

        buf.writeFloat((float) this.motionX);
        buf.writeFloat((float) this.motionY);
        buf.writeFloat((float) this.motionZ);

        buf.writeFloat(this.fallDistance);

        buf.writeBoolean(this.isAirBorne);
        buf.writeBoolean(this.isSneaking);
        buf.writeBoolean(this.isSprinting);
        buf.writeBoolean(this.onGround);
        buf.writeBoolean(this.flyingElytra);

        buf.writeByte(this.activeHands);

        buf.writeFloat(this.roll);

        buf.writeInt(this.hotbarSlot);
        buf.writeInt(this.foodLevel);
        buf.writeInt(this.totalExperience);
    }

    public void fromBytes(FriendlyByteBuf buf)
    {
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();

        this.yaw = buf.readFloat();
        this.yawHead = buf.readFloat();
        this.pitch = buf.readFloat();

        if (buf.readBoolean())
        {
            this.hasBodyYaw = true;
            this.bodyYaw = buf.readFloat();
        }

        this.isMounted = buf.readBoolean();

        if (this.isMounted)
        {
            this.mountYaw = buf.readFloat();
            this.mountPitch = buf.readFloat();
        }

        this.motionX = buf.readFloat();
        this.motionY = buf.readFloat();
        this.motionZ = buf.readFloat();

        this.fallDistance = buf.readFloat();

        this.isAirBorne = buf.readBoolean();
        this.isSneaking = buf.readBoolean();
        this.isSprinting = buf.readBoolean();
        this.onGround = buf.readBoolean();
        this.flyingElytra = buf.readBoolean();

        this.activeHands = buf.readByte();

        this.roll = buf.readFloat();
        this.hotbarSlot = buf.readInt();
        this.foodLevel = buf.readInt();
        this.totalExperience = buf.readInt();
    }

    public void toNBT(CompoundTag tag)
    {
        tag.putDouble("X", this.x);
        tag.putDouble("Y", this.y);
        tag.putDouble("Z", this.z);

        tag.putFloat("MX", (float) this.motionX);
        tag.putFloat("MY", (float) this.motionX);
        tag.putFloat("MZ", (float) this.motionX);

        tag.putFloat("RX", this.yaw);
        tag.putFloat("RY", this.pitch);
        tag.putFloat("RZ", this.yawHead);

        if (this.hasBodyYaw)
        {
            tag.putFloat("RW", this.bodyYaw);
        }

        if (this.isMounted)
        {
            tag.putFloat("MRX", this.mountYaw);
            tag.putFloat("MRY", this.mountPitch);
        }

        tag.putFloat("Fall", this.fallDistance);

        tag.putBoolean("Airborne", this.isAirBorne);
        tag.putBoolean("Elytra", this.flyingElytra);
        tag.putBoolean("Sneaking", this.isSneaking);
        tag.putBoolean("Sprinting", this.isSprinting);
        tag.putBoolean("Ground", this.onGround);

        if (this.activeHands > 0)
        {
            tag.putByte("Hands", (byte) this.activeHands);
        }

        if (this.roll != 0)
        {
            tag.putFloat("Roll", this.roll);
        }

        tag.putInt("HotbarSlot", this.hotbarSlot);
        tag.putInt("FoodLevel", this.foodLevel);
        tag.putInt("TotalExperience", this.totalExperience);
    }

    /**
     * Read frame data from NBT tag. Used for loading frame from disk.
     */
    public void fromNBT(CompoundTag tag)
    {
        this.x = tag.getDouble("X");
        this.y = tag.getDouble("Y");
        this.z = tag.getDouble("Z");

        this.motionX = tag.getFloat("MX");
        this.motionY = tag.getFloat("MY");
        this.motionZ = tag.getFloat("MZ");

        this.yaw = tag.getFloat("RX");
        this.pitch = tag.getFloat("RY");
        this.yawHead = tag.getFloat("RZ");

        if (tag.contains("RW"))
        {
            this.hasBodyYaw = true;
            this.bodyYaw = tag.getFloat("RW");
        }

        if (tag.contains("MRX") && tag.contains("MRY"))
        {
            this.isMounted = true;
            this.mountYaw = tag.getFloat("MRX");
            this.mountPitch = tag.getFloat("MRY");
        }

        this.fallDistance = tag.getFloat("Fall");

        this.isAirBorne = tag.getBoolean("Airborne");
        this.flyingElytra = tag.getBoolean("Elytra");
        this.isSneaking = tag.getBoolean("Sneaking");
        this.isSprinting = tag.getBoolean("Sprinting");
        this.onGround = tag.getBoolean("Ground");

        if (tag.contains("Hands"))
        {
            this.activeHands = tag.getByte("Hands");
        }

        if (tag.contains("Roll"))
        {
            this.roll = tag.getFloat("Roll");
        }

        this.hotbarSlot = tag.contains("HotbarSlot") ? tag.getInt("HotbarSlot") : this.hotbarSlot;
        this.foodLevel = tag.contains("FoodLevel") ? tag.getInt("FoodLevel") : this.foodLevel;
        this.totalExperience = tag.contains("TotalExperience") ? tag.getInt("TotalExperience") : this.totalExperience;
    }

    public enum RotationChannel
    {
        HEAD_YAW,
        HEAD_PITCH,
        BODY_YAW
    }
}
