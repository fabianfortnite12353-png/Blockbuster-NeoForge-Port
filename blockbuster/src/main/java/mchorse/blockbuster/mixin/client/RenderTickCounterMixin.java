package mchorse.blockbuster.mixin.client;

import mchorse.blockbuster.client.video.CaptureClock;
import mchorse.blockbuster.client.video.CaptureTiming;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DeltaTracker.Timer.class)
public class RenderTickCounterMixin
{
    @Shadow
    private float deltaTickResidual;

    @Shadow
    private float deltaTicks;

    @Shadow
    private long lastMs;

    @Shadow
    private long lastUiMs;

    @Shadow
    private float realtimeDeltaTicks;

    @Shadow
    @Final
    private float msPerTick;

    @Inject(method = "advanceTime", at = @At("HEAD"), cancellable = true)
    private void blockbuster$onBeginRenderTick(long timeMillis, boolean advanceGameTime, CallbackInfoReturnable<Integer> info)
    {
        if (!advanceGameTime)
        {
            return;
        }

        CaptureTiming.Decision decision = CaptureClock.tick();

        if (decision == null)
        {
            /* Not recording: leave vanilla wall-time behavior alone. */
            return;
        }

        /* Freeze wall time so vanilla never computes a catch-up tick burst
         * (neither this frame nor the first frame after recording stops). */
        this.realtimeDeltaTicks = (float) (timeMillis - this.lastUiMs) / this.msPerTick;
        this.lastUiMs = timeMillis;
        this.lastMs = timeMillis;
        this.deltaTicks = CaptureClock.timing().getFrameDuration();
        this.deltaTickResidual = decision.tickDelta;

        info.setReturnValue(decision.elapsedTicks);
    }
}
