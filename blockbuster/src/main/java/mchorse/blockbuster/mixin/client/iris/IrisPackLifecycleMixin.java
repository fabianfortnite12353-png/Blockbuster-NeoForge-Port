package mchorse.blockbuster.mixin.client.iris;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import mchorse.blockbuster.client.compat.iris.IrisShaderOptions;
import mchorse.blockbuster.client.compat.iris.ShaderCurveBridge;

@Mixin(targets = "net.irisshaders.iris.Iris", remap = false)
public class IrisPackLifecycleMixin
{
    @Inject(method = "loadShaderpack", at = @At("HEAD"), remap = false)
    private static void blockbuster$beforePackLoad(CallbackInfo info)
    {
        ShaderCurveBridge.onPackLoadStart();
    }

    @Inject(method = "loadShaderpack", at = @At("RETURN"), remap = false)
    private static void blockbuster$afterPackLoad(CallbackInfo info)
    {
        IrisShaderOptions.refineOptionMetadata();
        ShaderCurveBridge.onPackLoaded(IrisShaderOptions.currentPackName());
    }

    @Inject(method = "setShadersDisabled", at = @At("HEAD"), remap = false)
    private static void blockbuster$onShadersDisabled(CallbackInfo info)
    {
        ShaderCurveBridge.reset();
    }
}
