package mchorse.metamorph.capabilities.morphing;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.Morph;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class Morphing implements IMorphing
{
    private static final Map<Player, IMorphing> FALLBACK = new WeakHashMap<>();

    /**
     * List of acquired abstract morphs
     */
    private List<AbstractMorph> acquiredMorphs = new ArrayList<AbstractMorph>();

    /**
     * Current used morph
     */
    private Morph morph = new Morph();

    /**
     * Used for animation
     */
    private AbstractMorph previousMorph;

    private int animation = -1;

    /**
     * The last damage source received by the player
     */
    private DamageSource lastDamageSource;

    private float lastHealthRatio;

    private boolean hasSquidAir = false;

    private int squidAir = 300;

    private float lastHealth;

    public static IMorphing get(Player player)
    {
        if (player == null)
        {
            return null;
        }

        if (player instanceof MorphingHolder)
        {
            return ((MorphingHolder) player).metamorph$getMorphing();
        }

        return FALLBACK.computeIfAbsent(player, p -> new Morphing());
    }

    public static void resetFallback()
    {
        FALLBACK.clear();
    }

    @Override
    public boolean isAnimating()
    {
        if (Metamorph.disableMorphAnimation.get())
        {
            return false;
        }

        return this.animation != -1;
    }

    @Override
    public int getAnimation()
    {
        return this.animation;
    }

    @Override
    public AbstractMorph getPreviousMorph()
    {
        return this.previousMorph;
    }

    @Override
    public DamageSource getLastDamageSource()
    {
        return lastDamageSource;
    }

    @Override
    public void setLastDamageSource(DamageSource damageSource)
    {
        this.lastDamageSource = damageSource;
    }

    @Override
    public boolean acquireMorph(AbstractMorph morph)
    {
        if (morph == null || this.acquiredMorph(morph))
        {
            return false;
        }

        this.acquiredMorphs.add(morph);

        return true;
    }

    @Override
    public boolean acquiredMorph(AbstractMorph morph)
    {
        for (AbstractMorph acquired : this.acquiredMorphs)
        {
            if (acquired.equals(morph))
            {
                return true;
            }
        }

        return false;
    }

    @Override
    public List<AbstractMorph> getAcquiredMorphs()
    {
        return acquiredMorphs;
    }

    @Override
    public void setAcquiredMorphs(List<AbstractMorph> morphs)
    {
        this.acquiredMorphs.clear();
        this.acquiredMorphs.addAll(morphs);
    }

    @Override
    public AbstractMorph getCurrentMorph()
    {
        return this.morph.get();
    }

    @Override
    public boolean setCurrentMorph(AbstractMorph morph, Player player, boolean force)
    {
        if (morph == null)
        {
            this.demorph(player);

            return true;
        }

        boolean creative = player != null && player.isCreative();

        if (force || creative || this.acquiredMorph(morph))
        {
            if (player != null)
            {
                if (this.morph.isEmpty())
                {
                    this.lastHealth = (float) player.getAttribute(Attributes.MAX_HEALTH).getBaseValue();
                }
                else
                {
                    this.morph.get().demorph(player);
                }
            }

            this.setMorph(morph);

            if (player != null && !this.morph.isEmpty())
            {
                AbstractMorph current = this.morph.get();

                this.setHealth(player, current.getSettings().health);
                current.morph(player);
            }

            return true;
        }

        return false;
    }

    @Override
    public void demorph(Player player)
    {
        if (player != null && !this.morph.isEmpty())
        {
            this.morph.get().demorph(player);
        }

        if (player != null)
        {
            /* 20 is default player's health */
            this.setHealth(player, this.lastHealth <= 0.0F ? 20.0F : this.lastHealth);
        }

        this.setMorph(null);
    }

    /**
     * Set current morph, as well as update animation information
     */
    protected void setMorph(AbstractMorph morph)
    {
        AbstractMorph previous = this.morph.get();

        if (this.morph.set(morph))
        {
            if (!Metamorph.disableMorphAnimation.get())
            {
                this.animation = 20;
            }

            this.previousMorph = previous;
        }
    }

    @Override
    public boolean isMorphed()
    {
        return !this.morph.isEmpty();
    }

    @Override
    public void favorite(int index)
    {
        if (index >= 0 && index < this.acquiredMorphs.size())
        {
            AbstractMorph morph = this.acquiredMorphs.get(index);

            morph.favorite = !morph.favorite;
        }
    }

    @Override
    public void keybind(int index, int keycode)
    {
        if (index >= 0 && index < this.acquiredMorphs.size())
        {
            AbstractMorph morph = this.acquiredMorphs.get(index);

            morph.keybind = keycode;
        }
    }

    @Override
    public boolean remove(int index)
    {
        if (index >= 0 && index < this.acquiredMorphs.size())
        {
            this.acquiredMorphs.remove(index);

            return true;
        }

        return false;
    }

    @Override
    public void removeAcquired()
    {
        this.acquiredMorphs.clear();
    }

    @Override
    public void copy(IMorphing morphing, Player player)
    {
        this.acquiredMorphs.addAll(morphing.getAcquiredMorphs());

        if (morphing.getCurrentMorph() != null)
        {
            this.setCurrentMorph(morphing.getCurrentMorph().copy(), player, true);
        }
        else
        {
            this.setCurrentMorph(null, player, true);
        }
    }

    @Override
    public float getLastHealthRatio()
    {
        return lastHealthRatio;
    }

    @Override
    public void setLastHealthRatio(float lastHealthRatio)
    {
        this.lastHealthRatio = lastHealthRatio;
    }

    @Override
    public boolean getHasSquidAir()
    {
        return hasSquidAir;
    }

    @Override
    public void setHasSquidAir(boolean hasSquidAir)
    {
        this.hasSquidAir = hasSquidAir;
    }

    @Override
    public int getSquidAir()
    {
        return squidAir;
    }

    @Override
    public void setSquidAir(int squidAir)
    {
        this.squidAir = squidAir;
    }

    @Override
    public float getLastHealth()
    {
        return this.lastHealth;
    }

    @Override
    public void setLastHealth(float lastHealth)
    {
        this.lastHealth = lastHealth;
    }

    @Override
    public void update(Player player)
    {
        if (this.animation >= 0)
        {
            this.animation--;
        }

        if (this.animation == 16 && !player.level().isClientSide && !Metamorph.disableMorphAnimation.get())
        {
            ((ServerLevel) player.level()).sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 0.5, player.getZ(), 25, 0.5, 0.5, 0.5, 0.05);

            player.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
        }

        if (!this.morph.isEmpty())
        {
            AbstractMorph morph = this.morph.get();

            if (!Metamorph.disableHealth.get())
            {
                this.setMaxHealth(player, morph.getSettings().health);
            }

            morph.update(player);
        }
    }

    /* Adjusting health */

    protected void setHealth(LivingEntity target, float health)
    {
        if (Metamorph.disableHealth.get())
        {
            return;
        }

        float maxHealth = target.getMaxHealth();
        float currentHealth = target.getHealth();

        IMorphing capability = null;

        if (target instanceof Player)
        {
            capability = Morphing.get((Player) target);
        }

        this.setMaxHealth(target, health);
        /* We need to retrieve the max health of the target after modifiers are
         * applied to get a sensible value */
        float proportionalHealth = scaleHealth(capability, maxHealth, currentHealth, health, target.getMaxHealth());

        target.setHealth(proportionalHealth);
    }

    public static float scaleHealth(IMorphing capability, float oldMax, float oldHealth, float newMax, float newMaxAfterModifiers)
    {
        float ratio = oldHealth / oldMax;

        if (capability != null)
        {
            /* Check if a health ratio makes sense for the old health value */
            if (oldMax > IMorphing.REASONABLE_HEALTH_VALUE)
            {
                /* If it makes sense, store that ratio in the capability */
                capability.setLastHealthRatio(ratio);
            }
            else if (newMax > IMorphing.REASONABLE_HEALTH_VALUE)
            {
                /* If it doesn't make sense, BUT the new max health makes sense,
                 * retrieve the ratio from the capability and use that instead */
                ratio = capability.getLastHealthRatio();
            }
        }

        float proportionalHealth = newMaxAfterModifiers * ratio;

        return proportionalHealth <= 0.0F ? Float.MIN_VALUE : proportionalHealth;
    }

    protected void setMaxHealth(LivingEntity target, float health)
    {
        if (target.getMaxHealth() != health)
        {
            AttributeInstance instance = target.getAttribute(Attributes.MAX_HEALTH);

            if (instance != null)
            {
                instance.setBaseValue(health);
            }
        }
    }
}
