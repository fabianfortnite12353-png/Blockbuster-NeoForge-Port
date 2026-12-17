package mchorse.metamorph.mixin;

import com.mojang.authlib.GameProfile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.block.entity.SkullBlockEntity;

@Mixin(SkullBlockEntity.class)
public interface SkullBlockEntityProfileInvoker
{
    @Invoker("fetchGameProfile")
    static CompletableFuture<Optional<GameProfile>> metamorph$fetchProfile(String name)
    {
        throw new AssertionError();
    }
}
