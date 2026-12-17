package mchorse.blockbuster.mixin.client.iris;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import mchorse.blockbuster.client.compat.iris.ShaderCurveBridge;

@Mixin(targets = "net.irisshaders.iris.shaderpack.properties.PackDirectives", remap = false)
public class PackDirectivesMixin
{
    @Inject(method = "getSunPathRotation", at = @At("RETURN"), cancellable = true, remap = false)
    private void blockbuster$overrideSunPathRotation(CallbackInfoReturnable<Float> info)
    {
        ShaderCurveBridge.sunPathRotation(info.getReturnValueF());

        Float override = ShaderCurveBridge.uniform1f.get("sunPathRotation");

        if (override != null)
        {
            info.setReturnValue(override);
        }
    }
}
