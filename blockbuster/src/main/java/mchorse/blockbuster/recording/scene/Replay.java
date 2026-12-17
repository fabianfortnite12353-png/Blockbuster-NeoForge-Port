package mchorse.blockbuster.recording.scene;

import java.util.Objects;

import io.netty.buffer.ByteBuf;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.utils.TextUtils;
import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.EntityMorph;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class Replay
{
    /* Meta data */
    public String id = "";
    public String name = "";
    public String target = "";
    public boolean invincible = false;
    public boolean enableBurning = true;
    public boolean teleportBack = true;
    /**
     * Whether the food and XP recording should be played back
     */
    public boolean playBackXPFood = false;

    /* Visual data */
    /** The morph this replay dresses its target in (NBT key {@code "Morph"}). */
    public AbstractMorph morph;
    public boolean invisible = false;
    public boolean enabled = true;
    public boolean fake = false;
    public float health = 20F;
    public boolean renderLast = false;
    public int foodLevel = 20;
    public int totalExperience = 0;

    public Replay()
    {}

    public Replay(String id)
    {
        this.id = id;
    }

    public void apply(LivingEntity entity)
    {
        if (entity instanceof EntityActor)
        {
            this.apply((EntityActor) entity);
        }
        else if (entity instanceof Player)
        {
            if (!this.isPlayerMorph())
            {
                this.apply((Player) entity);
            }
        }
    }

    public boolean isPlayerMorph()
    {
        return this.morph instanceof EntityMorph entity && entity.isPlayer();
    }

    public void apply(EntityActor actor)
    {
        String name = TextUtils.processColoredText(this.name);

        actor.setCustomName(name.isEmpty() ? null : Component.literal(name));
        actor.setInvulnerable(this.invincible);
        actor.morph(MorphUtils.copy(this.morph), false);
        actor.invisible = this.invisible;
        actor.enableBurning = this.enableBurning;

        if (this.health > 20)
        {
            AttributeInstance instance = actor.getAttribute(Attributes.MAX_HEALTH);

            if (instance != null)
            {
                instance.setBaseValue(this.health);
            }
        }

        actor.setHealth(this.health);
        actor.renderLast = this.renderLast;
        actor.notifyPlayers();
    }

    /**
     * Apply replay on a player (morph, health, food, XP-without-sound).
     */
    public void apply(Player player)
    {
        MorphAPI.morph(player, MorphUtils.copy(this.morph), true);

        player.setHealth(this.health);
        player.getFoodData().setFoodLevel(this.foodLevel);
        player.totalExperience = 0;
        player.experienceProgress = 0;
        player.experienceLevel = 0;
        this.setExperienceWithoutSound(player, this.totalExperience);
    }

    private void setExperienceWithoutSound(Player player, int amount)
    {
        player.increaseScore(amount);

        int i = Integer.MAX_VALUE - player.totalExperience;

        if (amount > i)
        {
            amount = i;
        }

        player.experienceProgress += (float) amount / (float) player.getXpNeededForNextLevel();

        for (player.totalExperience += amount; player.experienceProgress >= 1.0F; player.experienceProgress /= (float) player.getXpNeededForNextLevel())
        {
            player.experienceProgress = (player.experienceProgress - 1.0F) * (float) player.getXpNeededForNextLevel();

            player.experienceLevel += 1;
        }
    }

    public static ExperienceState computeExperienceWithoutSound(ExperienceState state, int amount)
    {
        int i = Integer.MAX_VALUE - state.total;

        if (amount > i)
        {
            amount = i;
        }

        state.progress += (float) amount / (float) xpBarCap(state.level);

        for (state.total += amount; state.progress >= 1.0F; state.progress /= (float) xpBarCap(state.level))
        {
            state.progress = (state.progress - 1.0F) * (float) xpBarCap(state.level);

            state.level += 1;
        }

        return state;
    }

    public static int xpBarCap(int level)
    {
        if (level >= 30)
        {
            return 112 + (level - 30) * 9;
        }
        else if (level >= 15)
        {
            return 37 + (level - 15) * 5;
        }

        return 7 + level * 2;
    }

    public static class ExperienceState
    {
        public int level;
        public float progress;
        public int total;
    }

    /* to / from NBT */

    public void toNBT(CompoundTag tag)
    {
        tag.putString("Id", this.id);
        tag.putString("Name", this.name);
        tag.putString("Target", this.target);

        if (this.morph != null)
        {
            tag.put("Morph", this.morph.toNBT());
        }

        tag.putBoolean("Invincible", this.invincible);
        tag.putBoolean("Invisible", this.invisible);
        tag.putBoolean("EnableBurning", this.enableBurning);
        tag.putBoolean("Enabled", this.enabled);
        tag.putBoolean("Fake", this.fake);
        if (!this.teleportBack) tag.putBoolean("TP", this.teleportBack);
        if (this.health != 20) tag.putFloat("Health", this.health);
        if (this.foodLevel != 20) tag.putInt("FoodLevel", this.foodLevel);
        if (this.totalExperience != 0) tag.putInt("TotalExperience", this.totalExperience);
        if (this.renderLast) tag.putBoolean("RenderLast", this.renderLast);
        if (this.playBackXPFood) tag.putBoolean("PlaybackXPFoodLevel", this.playBackXPFood);
    }

    public void fromNBT(CompoundTag tag)
    {
        this.id = tag.getString("Id");
        this.name = tag.getString("Name");
        this.target = tag.getString("Target");
        this.morph = MorphManager.INSTANCE.morphFromNBT(tag.getCompound("Morph"));

        this.invincible = tag.getBoolean("Invincible");
        this.invisible = tag.getBoolean("Invisible");
        this.enableBurning = tag.getBoolean("EnableBurning");
        this.fake = tag.getBoolean("Fake");
        this.foodLevel = tag.contains("FoodLevel") ? tag.getInt("FoodLevel") : this.foodLevel;
        this.totalExperience = tag.contains("TotalExperience") ? tag.getInt("TotalExperience") : this.totalExperience;

        if (tag.contains("Enabled")) this.enabled = tag.getBoolean("Enabled");
        if (tag.contains("TP")) this.teleportBack = tag.getBoolean("TP");
        if (tag.contains("Health")) this.health = tag.getFloat("Health");
        if (tag.contains("RenderLast")) this.renderLast = tag.getBoolean("RenderLast");
        if (tag.contains("PlaybackXPFoodLevel")) this.playBackXPFood = tag.getBoolean("PlaybackXPFoodLevel");
    }

    /* to / from ByteBuf */

    public void toBuf(ByteBuf buf)
    {
        ForgeByteBufUtils.writeUTF8String(buf, this.id);
        ForgeByteBufUtils.writeUTF8String(buf, this.name);
        ForgeByteBufUtils.writeUTF8String(buf, this.target);
        MorphUtils.morphToBuf(buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf), this.morph);

        buf.writeBoolean(this.invincible);
        buf.writeBoolean(this.invisible);
        buf.writeBoolean(this.enableBurning);
        buf.writeBoolean(this.enabled);
        buf.writeBoolean(this.fake);
        buf.writeBoolean(this.teleportBack);
        buf.writeBoolean(this.renderLast);
        buf.writeFloat(this.health);
        buf.writeInt(this.foodLevel);
        buf.writeInt(this.totalExperience);
        buf.writeBoolean(this.playBackXPFood);
    }

    public void fromBuf(ByteBuf buf)
    {
        this.id = ForgeByteBufUtils.readUTF8String(buf);
        this.name = ForgeByteBufUtils.readUTF8String(buf);
        this.target = ForgeByteBufUtils.readUTF8String(buf);
        this.morph = MorphUtils.morphFromBuf(buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf));

        this.invincible = buf.readBoolean();
        this.invisible = buf.readBoolean();
        this.enableBurning = buf.readBoolean();
        this.enabled = buf.readBoolean();
        this.fake = buf.readBoolean();
        this.teleportBack = buf.readBoolean();
        this.renderLast = buf.readBoolean();
        this.health = buf.readFloat();
        this.foodLevel = buf.readInt();
        this.totalExperience = buf.readInt();
        this.playBackXPFood = buf.readBoolean();
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof Replay)
        {
            Replay replay = (Replay) obj;

            return Objects.equals(replay.id, this.id)
                && Objects.equals(replay.name, this.name)
                && Objects.equals(replay.target, this.target)
                && replay.invincible == this.invincible
                && replay.invisible == this.invisible
                && replay.enableBurning == this.enableBurning
                && replay.renderLast == this.renderLast
                && Objects.equals(replay.morph, this.morph);
        }

        return super.equals(obj);
    }

    public Replay copy()
    {
        Replay replay = new Replay();

        replay.id = this.id;
        replay.name = this.name;
        replay.target = this.target;
        replay.morph = MorphUtils.copy(this.morph);

        replay.invincible = this.invincible;
        replay.invisible = this.invisible;
        replay.enableBurning = this.enableBurning;
        replay.enabled = this.enabled;
        replay.fake = this.fake;
        replay.teleportBack = this.teleportBack;
        replay.renderLast = this.renderLast;
        replay.health = this.health;
        replay.foodLevel = this.foodLevel;
        replay.totalExperience = this.totalExperience;
        replay.playBackXPFood = this.playBackXPFood;

        return replay;
    }
}
