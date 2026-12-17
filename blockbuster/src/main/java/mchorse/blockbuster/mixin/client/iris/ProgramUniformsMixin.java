package mchorse.blockbuster.mixin.client.iris;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import mchorse.blockbuster.client.compat.iris.GlUniformSink;
import mchorse.blockbuster.client.compat.iris.ShaderCurveBridge;

@Mixin(targets = "net.irisshaders.iris.gl.program.ProgramUniforms", remap = false)
public class ProgramUniformsMixin
{
    @Inject(method = "update", at = @At("TAIL"), remap = false)
    private void blockbuster$overrideCurveUniforms(CallbackInfo info)
    {
        GlUniformSink.install();
        ShaderCurveBridge.pushBuiltinOverrides();
    }
}
