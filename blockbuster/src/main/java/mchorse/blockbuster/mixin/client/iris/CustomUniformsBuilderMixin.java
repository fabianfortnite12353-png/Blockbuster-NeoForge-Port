package mchorse.blockbuster.mixin.client.iris;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import mchorse.blockbuster.client.compat.iris.IrisShaderOptions;

@Mixin(targets = "net.irisshaders.iris.uniforms.custom.CustomUniforms$Builder", remap = false)
public class CustomUniformsBuilderMixin
{
    @Inject(
        method = "build(Lnet/irisshaders/iris/uniforms/custom/CustomUniformFixedInputUniformsHolder;)Lnet/irisshaders/iris/uniforms/custom/CustomUniforms;",
        at = @At("RETURN"),
        remap = false
    )
    private void blockbuster$addOptionUniforms(CallbackInfoReturnable<Object> info)
    {
        if (info.getReturnValue() instanceof CustomUniformsAccessor accessor)
        {
            IrisShaderOptions.addUniforms(accessor.blockbuster$uniformOrder());
        }
    }
}
