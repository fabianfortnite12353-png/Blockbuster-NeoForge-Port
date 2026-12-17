package mchorse.metamorph.capabilities.morphing;

import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import java.util.List;

public interface IMorphing
{
    public static final float REASONABLE_HEALTH_VALUE = Float.MIN_VALUE * 100;

    /**
     * Whether this morph is in the process of animation
     */
    public boolean isAnimating();

    public int getAnimation();

    /**
     * Get previous animation morph
     */
    public AbstractMorph getPreviousMorph();

    public DamageSource getLastDamageSource();

    public void setLastDamageSource(DamageSource damageSource);

    /**
     * Add a morph
     */
    public boolean acquireMorph(AbstractMorph morph);

    /**
     * Check if this capability has acquired a morph
     */
    public boolean acquiredMorph(AbstractMorph morph);

    /**
     * Get all acquired morphs
     */
    public List<AbstractMorph> getAcquiredMorphs();

    /**
     * Set acquired morphs
     */
    public void setAcquiredMorphs(List<AbstractMorph> morphs);

    /**
     * Get current morph
     */
    public AbstractMorph getCurrentMorph();

    /**
     * Set current morph
     */
    public boolean setCurrentMorph(AbstractMorph morph, Player player, boolean force);

    /**
     * Demorph this capability
     */
    public void demorph(Player player);

    /**
     * Is this capability morphed at all
     */
    public boolean isMorphed();

    /**
     * Favorite or unfavorite a morph by given index
     */
    public void favorite(int index);

    /**
     * Change keybind
     */
    public void keybind(int index, int keybind);

    /**
     * Remove a morph at given index
     */
    public boolean remove(int index);

    /**
     * Remove all acquired morphs
     */
    public void removeAcquired();

    /**
     * Copy data from other morph
     */
    public void copy(IMorphing morphing, Player player);

    /**
     * Get the last recorded finite health fraction of the player
     */
    public float getLastHealthRatio();

    public void setLastHealthRatio(float lastHealthRatio);

    public boolean getHasSquidAir();

    public void setHasSquidAir(boolean hasSquidAir);

    /**
     * Gets the air value used when in a morph with the Swim ability
     */
    public int getSquidAir();

    /**
     * Sets the air value of a morph in the Swim ability
     */
    public void setSquidAir(int squidAir);

    /**
     * Get last health
     */
    public float getLastHealth();

    /**
     * Set last health
     */
    public void setLastHealth(float lastHealth);

    /**
     * Update the player
     */
    public void update(Player player);
}
