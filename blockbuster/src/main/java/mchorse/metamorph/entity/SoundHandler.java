package mchorse.metamorph.entity;

import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class SoundHandler
{
    public static final SoundEvent NO_SOUND = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Metamorph.MOD_ID, "no_sound"));

    public static DamageSource GENERIC_DAMAGE;

    public static MorphSoundProvider provider;

    public interface MorphSoundProvider
    {
        AbstractMorph currentMorph(Player player);
    }

    public enum Decision
    {
        /** Leave the vanilla sound unchanged. */
        NO_CHANGE,
        /** Suppress the sound entirely (morph returned NO_SOUND). */
        SUPPRESS,
        /** Replace with {@link Resolution#sound}. */
        REPLACE
    }

    public static final class Resolution
    {
        public static final Resolution NO_CHANGE = new Resolution(Decision.NO_CHANGE, null);
        public static final Resolution SUPPRESS = new Resolution(Decision.SUPPRESS, null);

        public final Decision decision;
        public final SoundEvent sound;

        private Resolution(Decision decision, SoundEvent sound)
        {
            this.decision = decision;
            this.sound = sound;
        }

        public static Resolution replace(SoundEvent sound)
        {
            return new Resolution(Decision.REPLACE, sound);
        }
    }

    public enum StepDecision
    {
        /** Play the vanilla step sound. */
        VANILLA,
        /** Cancel the step (anti-phantom-step: hitbox mismatch). */
        SUPPRESS,
        /** Cancel vanilla and play the morph's custom step sound. */
        CUSTOM
    }

    private static Resolution resolve(SoundEvent newSound)
    {
        if (newSound == NO_SOUND)
        {
            return Resolution.SUPPRESS;
        }

        if (newSound != null)
        {
            return Resolution.replace(newSound);
        }

        return Resolution.NO_CHANGE;
    }

    public static Resolution resolveHurt(AbstractMorph morph, LivingEntity player, DamageSource source)
    {
        if (morph == null)
        {
            return Resolution.NO_CHANGE;
        }

        DamageSource src = source != null ? source : genericDamage(player);

        return resolve(morph.getHurtSound(player, src));
    }

    public static DamageSource genericDamage(LivingEntity player)
    {
        if (GENERIC_DAMAGE == null && player != null)
        {
            try
            {
                GENERIC_DAMAGE = player.damageSources().generic();
            }
            catch (Exception e)
            {
            }
        }

        return GENERIC_DAMAGE;
    }

    /** Resolve the death sound. */
    public static Resolution resolveDeath(AbstractMorph morph, LivingEntity player)
    {
        if (morph == null)
        {
            return Resolution.NO_CHANGE;
        }

        return resolve(morph.getDeathSound(player));
    }

    public static StepDecision resolveStep(AbstractMorph morph, LivingEntity player, boolean hitboxMismatch)
    {
        if (morph == null)
        {
            return StepDecision.VANILLA;
        }

        if (hitboxMismatch)
        {
            return StepDecision.SUPPRESS;
        }

        if (morph.hasCustomStepSound(player))
        {
            return StepDecision.CUSTOM;
        }

        return StepDecision.VANILLA;
    }

    /** Whether the player's hitbox differs from the morph's (anti-phantom-step). */
    public static boolean hitboxMismatch(AbstractMorph morph, LivingEntity player)
    {
        return player.getBbWidth() != morph.getWidth(player) || player.getBbHeight() != morph.getHeight(player);
    }

    public static AbstractMorph currentMorph(Player player)
    {
        return provider == null ? null : provider.currentMorph(player);
    }
}
