package mchorse.metamorph.api.morphs;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;

import mchorse.blockbuster.mixin.EntityStepSoundAccessor;
import mchorse.blockbuster.mixin.LivingEntityAccessor;
import mchorse.metamorph.mixin.SkullBlockEntityProfileInvoker;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import mchorse.mclib.utils.NBTUtils;
import mchorse.mclib.utils.resources.RLUtils;
import mchorse.mclib.utils.resources.ResourceLocation;
import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.EntityUtils;
import mchorse.metamorph.api.MorphSettings;
import mchorse.metamorph.bodypart.BodyPartManager;
import mchorse.metamorph.bodypart.IBodyPartProvider;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;

public class EntityMorph extends AbstractMorph implements IBodyPartProvider
{
    public static final String PLAYER_ID = "minecraft:player";

    public static final GameProfile DEFAULT_PLAYER_PROFILE = UUIDUtil.createOfflineProfile("Steve");

    public interface IClientPlayerFactory
    {
        LivingEntity create(Level world, GameProfile profile);

        void applySkinType(LivingEntity entity, String skinType);
    }

    public static IClientPlayerFactory clientPlayerFactory;

    /**
     * Body part manager
     */
    public BodyPartManager parts = new BodyPartManager();

    public volatile GameProfile profile;

    public boolean slim;

    /**
     * Entity used by this morph to power morphing
     */
    protected LivingEntity entity;

    /**
     * Used for constructing an entity during the loop
     */
    protected CompoundTag entityData;

    /**
     * If the associated entity is being updated
     */
    protected boolean updatingEntity = false;

    public ResourceLocation userTexture;

    public float scale = 1F;

    protected MorphSettings entitySettings = null;

    @Override
    public BodyPartManager getBodyPart()
    {
        return this.parts;
    }

    /** A player disguise shows its username rather than the raw entity id. */
    @Override
    protected String getSubclassDisplayName()
    {
        return this.profile == null ? super.getSubclassDisplayName() : this.profile.getName();
    }

    /* Three-tier settings layering */

    protected void setEntitySettings(MorphSettings entitySettings)
    {
        this.entitySettings = entitySettings;
        this.needSettingsUpdate = true;
    }

    @Override
    public void initializeSettings()
    {
        if (!this.needSettingsUpdate)
        {
            return;
        }

        this.settings = MorphSettings.DEFAULT_MORPHED.copy();

        if (this.entitySettings != null)
        {
            this.settings.applyOverrides(this.entitySettings);
        }

        if (this.activeSettings != null)
        {
            this.settings.applyOverrides(this.activeSettings);
        }

        finishInitializingSettings();
    }

    /* Entity lifecycle */

    /**
     * Set entity for this morph and derive its entity settings.
     */
    public void setEntity(LivingEntity entity)
    {
        this.entity = entity;

        entity.setHealth(entity.getMaxHealth());
        entity.noPhysics = true;
        entity.setCustomNameVisible(true);

        if (entity instanceof Mob)
        {
            ((Mob) entity).setLeftHanded(false);
        }

        MorphSettings entitySettings = new MorphSettings();
        entitySettings.health = (int) entity.getMaxHealth();
        entitySettings.hostile = entity instanceof Monster || entity instanceof Animal;

        AttributeInstance speedAttribute = entity.getAttribute(Attributes.MOVEMENT_SPEED);

        if (speedAttribute != null)
        {
            /* By vanilla convention, mob movement speeds tend to be 2.5x what
             * the equivalent player speed would be. Squids and players being
             * the major exceptions. */
            if (entity instanceof WaterAnimal)
            {
                entitySettings.speed = 0.1F;
            }
            else if (entity instanceof Player)
            {
                entitySettings.speed = (float) speedAttribute.getBaseValue();
            }
            else
            {
                entitySettings.speed = 0.4F * (float) speedAttribute.getBaseValue();
            }
        }

        setEntitySettings(entitySettings);

        if (entity instanceof Mob && !(entity instanceof EnderDragon))
        {
            ((Mob) entity).setNoAi(true);
        }

        if (this.entityData == null)
        {
            CompoundTag serialized = new CompoundTag();
            this.entity.saveWithoutId(serialized);
            this.entityData = EntityUtils.stripEntityNBT(serialized);
        }
    }

    public LivingEntity getEntity()
    {
        return this.entity;
    }

    public LivingEntity getEntity(Level world)
    {
        if (this.entity == null)
        {
            this.setupEntity(world);
        }

        return this.entity;
    }

    public void setupEntity(Level world)
    {
        LivingEntity living = this.isPlayer() ? this.createPlayer(world) : this.createRegistryEntity(world);

        if (living == null)
        {
            return;
        }

        try
        {
            if (this.entityData != null)
            {
                living.load(this.entityData);
            }
        }
        catch (Exception e)
        {
            Metamorph.LOGGER.warn("EntityMorph: failed to deserialize entity data for '" + this.name + "'", e);
        }

        living.deathTime = 0;
        living.hurtTime = 0;
        living.setRemainingFireTicks(0);

        if (this.isPlayer() && world.isClientSide() && clientPlayerFactory != null)
        {
            clientPlayerFactory.applySkinType(living, this.skinTypeOverride());
        }

        this.setEntity(living);
    }

    /** The ordinary path: resolve {@link #name} against the entity registry. */
    private LivingEntity createRegistryEntity(Level world)
    {
        EntityType<?> type = null;

        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(this.name);

        if (id != null && BuiltInRegistries.ENTITY_TYPE.containsKey(id))
        {
            type = BuiltInRegistries.ENTITY_TYPE.get(id);
        }

        if (type == null)
        {
            Metamorph.log("EntityMorph: unknown entity id '" + this.name + "', skipping inner entity setup");

            return null;
        }

        Entity created = EntityUtils.createEntity(world, type);

        if (!(created instanceof LivingEntity living))
        {
            Metamorph.log("EntityMorph: entity id '" + this.name + "' is not a LivingEntity, skipping");

            return null;
        }

        return living;
    }

    private LivingEntity createPlayer(Level world)
    {
        GameProfile profile = this.resolveProfile();

        if (world.isClientSide())
        {
            if (clientPlayerFactory == null)
            {
                Metamorph.log("EntityMorph: no client player factory installed, skipping inner entity setup");

                return null;
            }

            return clientPlayerFactory.create(world, profile);
        }

        return new Player(world, BlockPos.ZERO, 0F, profile)
        {
            @Override
            public boolean isSpectator()
            {
                return true;
            }

            @Override
            public boolean isCreative()
            {
                return false;
            }
        };
    }

    /** Whether this morph disguises the wearer as a player. */
    public boolean isPlayer()
    {
        return PLAYER_ID.equals(this.name);
    }

    public GameProfile resolveProfile()
    {
        return this.profile == null ? DEFAULT_PLAYER_PROFILE : this.profile;
    }

    public String skinTypeOverride()
    {
        return this.slim ? "alex" : "default";
    }

    public void setProfile(String username)
    {
        this.profile = UUIDUtil.createOfflineProfile(username);

        this.resolveProfileAsync(username, true);
    }

    private void resolveProfileAsync(String username, boolean seedSlim)
    {
        SkullBlockEntityProfileInvoker.metamorph$fetchProfile(username).thenAccept((resolved) ->
        {
            if (resolved.isEmpty())
            {
                return;
            }

            this.profile = resolved.get();

            if (seedSlim)
            {
                this.slim = isSlimProfile(this.profile);
            }

            this.resetEntity();
        });
    }

    /** Whether a profile carries the {@code textures} property a skin needs. */
    public static boolean hasTextures(GameProfile profile)
    {
        return profile != null && profile.getProperties().containsKey("textures");
    }

    public static boolean isSlimProfile(GameProfile profile)
    {
        if (profile == null)
        {
            return false;
        }

        for (Property property : profile.getProperties().get("textures"))
        {
            /* The value is base64 JSON; "slim" only ever appears in it as the
             * SKIN metadata model, so the substring test is enough and needs no
             * JSON parse of an attacker-supplied blob. */
            try
            {
                if (new String(Base64.getDecoder().decode(property.value()), StandardCharsets.UTF_8).contains("\"model\":\"slim\""))
                {
                    return true;
                }
            }
            catch (Exception e)
            {
            }
        }

        return false;
    }

    @Override
    public void update(LivingEntity target)
    {
        if (this.entity == null)
        {
            this.setupEntity(target.level());
        }

        if (this.entity == null)
        {
            super.update(target);
            this.parts.updateBodyLimbs(this, target);
            return;
        }

        /* Update entity */
        this.updatingEntity = true;
        this.entity.setInvulnerable(true);
        this.updateEntity(target);
        this.updatingEntity = false;
        this.entity.deathTime = target.deathTime;
        this.entity.hurtTime = target.hurtTime;

        /* Update player */
        super.update(target);

        /* Update entity's inventory (client-side only) */
        if (target.level().isClientSide())
        {
            for (int i = 0; i < 6; i++)
            {
                EquipmentSlot slot = EntityUtils.slotForIndex(i);

                this.entity.setItemSlot(slot, target.getItemBySlot(slot));
            }

            this.entity.setInvisible(target.isInvisible());
        }

        /* Injecting player's properties */
        this.entity.setPos(target.getX(), target.getY(), target.getZ());

        this.entity.xOld = target.xOld;
        this.entity.yOld = target.yOld;
        this.entity.zOld = target.zOld;

        this.entity.xo = target.xo;
        this.entity.yo = target.yo;
        this.entity.zo = target.zo;

        this.entity.setYRot(target.getYRot());
        this.entity.setXRot(target.getXRot());
        this.entity.setYHeadRot(target.getYHeadRot());
        this.entity.setYBodyRot(target.yBodyRot);

        this.entity.setDeltaMovement(target.getDeltaMovement());

        this.entity.yRotO = target.yRotO;
        this.entity.xRotO = target.xRotO;
        this.entity.yHeadRotO = target.yHeadRotO;
        this.entity.yBodyRotO = target.yBodyRotO;

        if (this.entity instanceof Mob)
        {
            ((Mob) this.entity).setLeftHanded(target.getMainArm() == HumanoidArm.LEFT);
        }

        if (target instanceof Player && ((Player) target).getAbilities().instabuild)
        {
            this.entity.fallDistance = 0;
        }
        else
        {
            this.entity.fallDistance = target.fallDistance;
        }

        this.entity.setShiftKeyDown(target.isShiftKeyDown());
        this.entity.setSprinting(target.isSprinting());
        this.entity.setOnGround(target.onGround());
        this.entity.tickCount = target.tickCount;

        /* Fighting with the death of entities like zombies */
        this.entity.setHealth(target.getHealth());

        /* Somewhat-riding support: mount the inner entity on an invisible pig */
        boolean targetRiding = target.isPassenger();
        boolean entityRiding = this.entity.isPassenger();

        if (targetRiding && !entityRiding)
        {
            this.entity.startRiding(new Pig(EntityType.PIG, this.entity.level()), true);
        }
        else if (!targetRiding && entityRiding)
        {
            this.entity.stopRiding();
        }

        if (targetRiding)
        {
            /* One day, this cast is going to backfire, I'll wait for it... */
            Entity ride = this.entity.getVehicle();
            Entity targetRide = target.getVehicle();

            if (ride != null && targetRide != null)
            {
                ride.setYRot(targetRide.getYRot());
                ride.setXRot(targetRide.getXRot());
                ride.yRotO = targetRide.yRotO;
                ride.xRotO = targetRide.xRotO;

                if (ride instanceof LivingEntity rideLiving)
                {
                    if (targetRide instanceof LivingEntity trr)
                    {
                        rideLiving.setYHeadRot(trr.getYHeadRot());
                        rideLiving.setYBodyRot(trr.yBodyRot);
                        rideLiving.yHeadRotO = trr.yHeadRotO;
                        rideLiving.yBodyRotO = trr.yBodyRotO;
                    }
                    else
                    {
                        rideLiving.setYHeadRot(target.getYHeadRot());
                        rideLiving.setYBodyRot(target.yBodyRot);
                        rideLiving.yHeadRotO = target.yHeadRotO;
                        rideLiving.yBodyRotO = target.yBodyRotO;
                    }
                }
            }
        }

        this.parts.updateBodyLimbs(this, target);
    }

    protected void updateEntity(LivingEntity target)
    {
        if (this.entity instanceof Player player)
        {
            updatePlayerEntity(player, target);

            return;
        }

        if (getSettings().updates)
        {
            if (!Metamorph.showMorphIdleSounds.get())
            {
                this.entity.setSilent(true);
            }

            this.entity.tick();
            this.entity.setSilent(false);
        }
    }

    protected static void updatePlayerEntity(Player entity, LivingEntity target)
    {
        entity.setMainArm(flipHand(target.getMainArm()));

        /* Update the cape */
        CapeChase x = chaseCape(entity.getX(), entity.xCloak);
        CapeChase y = chaseCape(entity.getY(), entity.yCloak);
        CapeChase z = chaseCape(entity.getZ(), entity.zCloak);

        entity.xCloak = x.chasing;
        entity.yCloak = y.chasing;
        entity.zCloak = z.chasing;

        entity.xCloakO = x.prevChasing;
        entity.yCloakO = y.prevChasing;
        entity.zCloakO = z.prevChasing;
    }

    public static HumanoidArm flipHand(HumanoidArm hand)
    {
        return hand == HumanoidArm.LEFT ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
    }

    public static CapeChase chaseCape(double pos, double chasing)
    {
        double prev = chasing;
        double d = pos - chasing;

        if (d > 10.0D || d < -10.0D)
        {
            chasing = pos;
            prev = chasing;
        }

        return new CapeChase(chasing + d * 0.25D, prev);
    }

    /** Result of {@link #chaseCape(double, double)}. */
    public static final class CapeChase
    {
        public final double chasing;
        public final double prevChasing;

        public CapeChase(double chasing, double prevChasing)
        {
            this.chasing = chasing;
            this.prevChasing = prevChasing;
        }
    }

    public boolean isUpdatingEntity()
    {
        return this.updatingEntity;
    }

    @Override
    protected void updateUserHitbox(LivingEntity target)
    {
        if (this.entity == null)
        {
            this.setupEntity(target.level());
        }

        if (this.entity == null)
        {
            return;
        }

        float width = this.entity.getBbWidth();
        float height = this.entity.getBbHeight();

        boolean isAnimalChild = this.entity instanceof AgeableMob
            && this.entityData != null && this.entityData.getInt("Age") < 0;

        /* Because Minecraft is shit at syncing data! The client changes to the
         * correct size of baby animals, but the server doesn't, so we rely on
         * the provided NBT data (Age < 0) to detect a baby, server-side only. */
        if (!target.level().isClientSide() && isAnimalChild)
        {
            width *= 0.5;
            height *= 0.5;
        }

        this.updateSize(target, width, height);
    }

    public void setEntityData(CompoundTag tag)
    {
        this.entityData = tag;
    }

    public CompoundTag getEntityData()
    {
        return this.entityData;
    }

    /* Sizes */

    @Override
    public float getWidth(LivingEntity target)
    {
        if (this.entity == null)
        {
            this.setupEntity(target.level());
        }

        return this.entity == null ? 0.6F : this.entity.getBbWidth();
    }

    @Override
    public float getHeight(LivingEntity target)
    {
        if (this.entity == null)
        {
            this.setupEntity(target.level());
        }

        return this.entity == null ? 1.8F : this.entity.getBbHeight();
    }

    @Override
    public SoundEvent getHurtSound(LivingEntity target, DamageSource damageSource)
    {
        LivingEntity entity = this.getEntity(target.level());

        if (entity == null)
        {
            return null;
        }

        try
        {
            return ((LivingEntityAccessor) (Object) entity).metamorph$invokeGetHurtSound(damageSource);
        }
        catch (Exception e)
        {
            Metamorph.LOGGER.warn("EntityMorph: failed to get hurt sound for '" + this.name + "'", e);
        }

        return null;
    }

    @Override
    public SoundEvent getDeathSound(LivingEntity target)
    {
        LivingEntity entity = this.getEntity(target.level());

        if (entity == null)
        {
            return null;
        }

        try
        {
            return ((LivingEntityAccessor) (Object) entity).metamorph$invokeGetDeathSound();
        }
        catch (Exception e)
        {
            Metamorph.LOGGER.warn("EntityMorph: failed to get death sound for '" + this.name + "'", e);
        }

        return null;
    }

    @Override
    public boolean hasCustomStepSound(LivingEntity target)
    {
        return true;
    }

    @Override
    public void playStepSound(LivingEntity target)
    {
        LivingEntity entity = this.getEntity(target.level());

        if (entity == null)
        {
            return;
        }

        try
        {
            int x = Mth.floor(entity.getX());
            int y = Mth.floor(entity.getY() - 0.20000000298023224D);
            int z = Mth.floor(entity.getZ());
            BlockPos pos = new BlockPos(x, y, z);
            BlockState state = entity.level().getBlockState(pos);

            ((EntityStepSoundAccessor) (Object) entity).metamorph$invokePlayStepSound(pos, state);
        }
        catch (Exception e)
        {
            Metamorph.LOGGER.warn("EntityMorph: failed to play step sound for '" + this.name + "'", e);
        }
    }

    @Override
    public void onChangeDimension(Player player, int oldDim, int currentDim)
    {
        if (this.entity != null)
        {
            this.entity.setLevel(player.level());
        }
    }

    /* Equality / copy / reset */

    @Override
    public boolean equals(Object obj)
    {
        boolean result = super.equals(obj);

        if (obj instanceof EntityMorph)
        {
            EntityMorph morph = (EntityMorph) obj;
            boolean theSame = EntityUtils.compareData(morph.entityData, this.entityData);

            result = result && theSame;
            result = result && Objects.equals(morph.parts, this.parts);
            result = result && morph.scale == this.scale;
            result = result && Objects.equals(morph.userTexture, this.userTexture);
            result = result && Objects.equals(morph.profile, this.profile);
            result = result && morph.slim == this.slim;
        }

        return result;
    }

    @Override
    public void reset()
    {
        this.parts.reset();
        this.resetEntity();
        this.entityData = null;
        this.scale = 1F;
        this.userTexture = null;
        this.profile = null;
        this.slim = false;

        super.reset();
    }

    public void resetEntity()
    {
        if (this.entity != null)
        {
            this.entity = null;
            setEntitySettings(null);
        }
    }

    @Override
    public AbstractMorph create()
    {
        return new EntityMorph();
    }

    @Override
    public void copy(AbstractMorph from)
    {
        super.copy(from);

        if (from instanceof EntityMorph)
        {
            EntityMorph morph = (EntityMorph) from;

            this.entitySettings = morph.entitySettings != null ? morph.entitySettings.copy() : null;
            this.entityData = morph.entityData != null ? NBTUtils.legacyCopy(morph.entityData) : null;
            this.parts.copy(morph.parts);
            this.scale = morph.scale;
            this.userTexture = RLUtils.clone(morph.userTexture);
            this.profile = morph.profile;
            this.slim = morph.slim;
        }
    }

    /* NBT */

    @Override
    public void toNBT(CompoundTag tag)
    {
        super.toNBT(tag);

        if (this.entityData != null)
        {
            tag.put("EntityData", this.entityData);
        }

        tag.putFloat("Scale", this.scale);

        if (this.userTexture != null)
        {
            Tag texture = RLUtils.writeNbt(this.userTexture);

            if (texture != null)
            {
                tag.put("Texture", texture);
            }
        }

        ListTag bodyParts = this.parts.toNBT();

        if (bodyParts != null)
        {
            tag.put("BodyParts", bodyParts);
        }

        /* Player disguise. Both keys are written only when they carry
         * something, so every non-player morph resaves byte-identically. */
        if (this.profile != null)
        {
            CompoundTag profileTag = new CompoundTag();

            mchorse.metamorph.util.GameProfileNbt.writeGameProfile(profileTag, this.profile);
            tag.put("PlayerProfile", profileTag);
        }

        if (this.slim)
        {
            tag.putBoolean("Slim", true);
        }
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);

        if ("player".equalsIgnoreCase(this.name))
        {
            this.name = PLAYER_ID;
        }

        if (tag.contains("PlayerProfile", Tag.TAG_COMPOUND))
        {
            this.profile = mchorse.metamorph.util.GameProfileNbt.readGameProfile(tag.getCompound("PlayerProfile"));
        }
        else if (tag.contains("Username"))
        {
            this.setProfile(tag.getString("Username"));
        }

        this.slim = tag.getBoolean("Slim");

        if (this.profile != null && !hasTextures(this.profile) && !this.profile.getName().isBlank())
        {
            this.resolveProfileAsync(this.profile.getName(), false);
        }

        this.entityData = tag.getCompound("EntityData");

        if (tag.contains("Scale"))
        {
            this.scale = tag.getFloat("Scale");
        }

        if (tag.contains("Texture"))
        {
            this.userTexture = RLUtils.create(tag.get("Texture"));
        }

        if (tag.contains("BodyParts", Tag.TAG_LIST))
        {
            this.parts.fromNBT(tag.getList("BodyParts", Tag.TAG_COMPOUND));

            EntityMorphLimbs.translate(this.parts);
        }
    }
}
