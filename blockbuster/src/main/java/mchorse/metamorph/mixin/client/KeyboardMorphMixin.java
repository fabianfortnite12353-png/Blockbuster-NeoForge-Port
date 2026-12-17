package mchorse.metamorph.mixin.client;

import mchorse.metamorph.client.KeyboardHandler;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(net.minecraft.client.KeyboardHandler.class)
public class KeyboardMorphMixin
{
    @Inject(method = "keyPress", at = @At("TAIL"))
    private void metamorph$onEndKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo info)
    {
        if (action == GLFW.GLFW_PRESS)
        {
            KeyboardHandler.HANDLER.onRawKey(key, scancode);
        }
    }
}
