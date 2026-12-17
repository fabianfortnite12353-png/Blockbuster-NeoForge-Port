package mchorse.metamorph.mixin;

import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.entity.SoundHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerEntitySoundMixin
{
    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void metamorph$onGetHurtSound(DamageSource source, CallbackInfoReturnable<SoundEvent> cir)
    {
        Player self = (Player) (Object) this;
        AbstractMorph morph = SoundHandler.currentMorph(self);

        if (morph == null)
        {
            return;
        }

        SoundHandler.Resolution resolution = SoundHandler.resolveHurt(morph, self, source);

        if (resolution.decision == SoundHandler.Decision.SUPPRESS)
        {
            cir.setReturnValue(null);
        }
        else if (resolution.decision == SoundHandler.Decision.REPLACE)
        {
            cir.setReturnValue(resolution.sound);
        }
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void metamorph$onGetDeathSound(CallbackInfoReturnable<SoundEvent> cir)
    {
        Player self = (Player) (Object) this;
        AbstractMorph morph = SoundHandler.currentMorph(self);

        if (morph == null)
        {
            return;
        }

        SoundHandler.Resolution resolution = SoundHandler.resolveDeath(morph, self);

        if (resolution.decision == SoundHandler.Decision.SUPPRESS)
        {
            cir.setReturnValue(null);
        }
        else if (resolution.decision == SoundHandler.Decision.REPLACE)
        {
            cir.setReturnValue(resolution.sound);
        }
    }

    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void metamorph$onPlayStepSound(BlockPos pos, BlockState state, CallbackInfo ci)
    {
        Player self = (Player) (Object) this;
        AbstractMorph morph = SoundHandler.currentMorph(self);

        if (morph == null)
        {
            return;
        }

        boolean mismatch = SoundHandler.hitboxMismatch(morph, self);
        SoundHandler.StepDecision decision = SoundHandler.resolveStep(morph, self, mismatch);

        if (decision == SoundHandler.StepDecision.SUPPRESS)
        {
            ci.cancel();
        }
        else if (decision == SoundHandler.StepDecision.CUSTOM)
        {
            ci.cancel();
            morph.playStepSound(self);
        }
    }
}
