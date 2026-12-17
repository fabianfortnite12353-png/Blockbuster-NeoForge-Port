package mchorse.blockbuster.mixin.client.iris;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.irisshaders.iris.uniforms.custom.CustomUniforms", remap = false)
public interface CustomUniformsAccessor
{
    @Accessor(value = "uniformOrder", remap = false)
    List blockbuster$uniformOrder();
}
