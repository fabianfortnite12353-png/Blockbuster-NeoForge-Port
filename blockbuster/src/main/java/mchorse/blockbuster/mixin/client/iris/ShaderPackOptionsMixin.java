package mchorse.blockbuster.mixin.client.iris;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import mchorse.blockbuster.client.compat.iris.IrisShaderOptions;
import net.irisshaders.iris.shaderpack.option.ShaderPackOptions;

@Mixin(targets = "net.irisshaders.iris.shaderpack.option.ShaderPackOptions", remap = false)
public class ShaderPackOptionsMixin
{
    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void blockbuster$captureOptions(CallbackInfo info)
    {
        IrisShaderOptions.captureOptions((ShaderPackOptions) (Object) this);
    }
}
