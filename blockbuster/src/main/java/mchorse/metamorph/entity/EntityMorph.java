package mchorse.metamorph.entity;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.models.IMorphProvider;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.network.Dispatcher;
import mchorse.metamorph.network.common.PacketMorphSpawnData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EntityMorph extends LivingEntity implements IMorphProvider
{
    public static final int GRACE = 30;

    public static final int DEFAULT_LIFETIME = 2400;

    public static final float MAX_WIDTH = 1.5F;
    public static final float MAX_HEIGHT = 2.0F;

    public static final EntityDimensions DEFAULT_SIZE = EntityDimensions.scalable(0.6F, 1.8F);

    public static final String NAME_TAG = "Morph";

    private String username;
    private UUID owner;
    private boolean ownerless = true;

    private Player player;

    public int timer = GRACE;
    public int lifetime = DEFAULT_LIFETIME;
    public AbstractMorph morph;

    private EntityDimensions size = DEFAULT_SIZE;

    public EntityMorph(EntityType<? extends LivingEntity> type, Level world)
    {
        super(type, world);

        this.setInvulnerable(true);
        this.setCustomName(Component.literal(NAME_TAG));
    }

    public EntityMorph initialize(UUID owner, AbstractMorph morph)
    {
        this.owner = owner;
        this.morph = morph;
        this.ownerless = false;

        this.setSize(morph);

        return this;
    }

    @Override
    public AbstractMorph getMorph()
    {
        return this.morph;
    }

    public UUID getOwner()
    {
        return this.owner;
    }

    public String getUsername()
    {
        return this.username;
    }

    public boolean isOwnerless()
    {
        return this.ownerless;
    }

    @Override
    public Component getDisplayName()
    {
        if (this.morph != null)
        {
            return Component.translatable("entity." + this.morph.name + ".name");
        }

        return super.getDisplayName();
    }

    public void setSize(AbstractMorph morph)
    {
        if (morph != null)
        {
            this.size = clampSize(morph.getWidth(this), morph.getHeight(this));

            if (this.level() != null)
            {
                this.refreshDimensions();
            }
        }
    }

    public static EntityDimensions clampSize(float width, float height)
    {
        return EntityDimensions.scalable(
            Mth.clamp(width, 0F, MAX_WIDTH),
            Mth.clamp(height, 0F, MAX_HEIGHT));
    }

    /* 1.21: LivingEntity#getDimensions(Pose) is final (sleeping box or default x scale);
     * the per-morph box is therefore served through getDefaultDimensions. */
    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose)
    {
        return this.size == null ? super.getDefaultDimensions(pose) : this.size;
    }

    @Override
    public boolean canBeCollidedWith()
    {
        return false;
    }

    @Override
    public boolean isPushable()
    {
        return false;
    }

    @Override
    public boolean isPickable()
    {
        return false;
    }

    @Override
    protected void pushEntities()
    {}

    @Override
    protected void doPush(Entity entity)
    {}

    @Override
    public void tick()
    {
        this.setDeltaMovement(0, this.getDeltaMovement().y, 0);

        super.tick();

        if (this.timer > 0)
        {
            this.timer--;

            return;
        }

        if (!this.level().isClientSide && !this.isRemoved())
        {
            if (this.tickLifetime())
            {
                this.discard();
            }

            this.updateMorph();
        }
    }

    public boolean tickLifetime()
    {
        if (this.lifetime > 0)
        {
            this.lifetime--;
        }
        else if (this.lifetime == 0)
        {
            return true;
        }

        return false;
    }

    private void updateMorph()
    {
        if (this.ownerless)
        {
            for (Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox()))
            {
                this.grantMorph(player);

                break;
            }
        }
        else
        {
            if (this.player == null || this.player.isRemoved())
            {
                this.player = resolveOwner(this.level().players(),
                    Player::getUUID, p -> p.getName().getString(), this.owner, this.username);
            }

            if (this.player != null && this.getBoundingBox().intersects(this.player.getBoundingBox()))
            {
                this.grantMorph(this.player);
            }
        }
    }

    public static <T> T resolveOwner(List<? extends T> players, Function<T, UUID> uuid, Function<T, String> name, UUID owner, String username)
    {
        if (players == null)
        {
            return null;
        }

        if (owner != null)
        {
            for (T player : players)
            {
                if (owner.equals(uuid.apply(player)))
                {
                    return player;
                }
            }
        }
        else if (username != null)
        {
            for (T player : players)
            {
                if (username.equals(name.apply(player)))
                {
                    return player;
                }
            }
        }

        return null;
    }

    protected void grantMorph(Player player)
    {
        if (this.level().isClientSide)
        {
            return;
        }

        if (MorphAPI.acquire(player, this.morph))
        {
            this.level().playSound(player, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ITEM_PICKUP, SoundSource.AMBIENT, 1.0F, 1.0F);

            /* Make the pickup animation */
            if (this.level() instanceof ServerLevel world)
            {
                world.getChunkSource().broadcast(this,
                    new ClientboundTakeItemEntityPacket(this.getId(), player.getId(), 1));
            }
        }

        this.discard();
    }

    /* Read / write */

    @Override
    public void addAdditionalSaveData(CompoundTag compound)
    {
        super.addAdditionalSaveData(compound);

        compound.putInt("LifeTime", this.lifetime);
        compound.putBoolean("Ownerless", this.ownerless);

        if (this.username != null && !this.username.isEmpty())
        {
            compound.putString("Username", this.username);
        }

        if (this.owner != null)
        {
            compound.putString("Owner", this.owner.toString());
        }

        if (this.morph != null)
        {
            CompoundTag tag = new CompoundTag();

            this.morph.toNBT(tag);
            compound.put("Morph", tag);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound)
    {
        super.readAdditionalSaveData(compound);

        this.owner = parseOwner(compound.getString("Owner"));

        if (compound.contains("LifeTime", Tag.TAG_ANY_NUMERIC))
        {
            this.lifetime = compound.getInt("LifeTime");
        }

        if (this.owner != null)
        {
            this.ownerless = false;
        }

        if (compound.contains("Username", Tag.TAG_STRING))
        {
            this.username = compound.getString("Username");
            this.ownerless = false;
        }
        else if (compound.contains("Ownerless"))
        {
            this.ownerless = compound.getBoolean("Ownerless");
        }

        if (compound.contains("Morph", Tag.TAG_COMPOUND))
        {
            this.morph = MorphManager.INSTANCE.morphFromNBT(compound.getCompound("Morph"));
        }

        this.setSize(this.morph);
    }

    public static UUID parseOwner(String owner)
    {
        if (owner == null || owner.isEmpty())
        {
            return null;
        }

        try
        {
            return UUID.fromString(owner);
        }
        catch (IllegalArgumentException e)
        {
            Metamorph.LOGGER.warn("Morph ghost carries a malformed Owner UUID '{}'; treating it as ownerless", owner);

            return null;
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player)
    {
        super.startSeenByPlayer(player);

        Dispatcher.sendTo(new PacketMorphSpawnData(this.getId(), this.owner, this.morph), player);
    }

    public void applySpawnData(PacketMorphSpawnData message)
    {
        this.owner = message.owner;
        this.morph = message.morph;

        this.setSize(this.morph);
    }

    @Override
    public Iterable<ItemStack> getArmorSlots()
    {
        return Collections.emptyList();
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot)
    {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack)
    {}

    @Override
    public HumanoidArm getMainArm()
    {
        return HumanoidArm.RIGHT;
    }
}
