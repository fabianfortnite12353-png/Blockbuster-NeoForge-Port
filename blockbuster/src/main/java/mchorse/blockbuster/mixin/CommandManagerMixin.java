package mchorse.blockbuster.mixin;

import com.mojang.brigadier.ParseResults;

import mchorse.blockbuster.recording.capturing.ActionHandler;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public abstract class CommandManagerMixin
{
    @Inject(method = "performCommand", at = @At("HEAD"))
    private void blockbuster$onCommand(ParseResults<CommandSourceStack> parseResults, String command, CallbackInfo info)
    {
        ActionHandler.onPlayerCommand(parseResults.getContext().getSource(), command);
    }
}
