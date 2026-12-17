package mchorse.blockbuster.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mchorse.blockbuster.client.video.CaptureClock;
import net.minecraft.client.server.IntegratedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.BooleanSupplier;

@Mixin(IntegratedServer.class)
public class IntegratedServerCaptureMixin
{
    @WrapOperation(method = "tickServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;tickServer(Ljava/util/function/BooleanSupplier;)V"))
    private void blockbuster$lockstepToCaptureClock(IntegratedServer server, BooleanSupplier shouldKeepTicking, Operation<Void> original)
    {
        int authorized = CaptureClock.claimServerTicks();

        if (authorized == CaptureClock.NOT_CAPTURING)
        {
            /* Not recording: one ordinary wall-clock server tick, untouched. */
            original.call(server, shouldKeepTicking);

            return;
        }

        for (int i = 0; i < authorized; i++)
        {
            original.call(server, shouldKeepTicking);
        }
    }
}
