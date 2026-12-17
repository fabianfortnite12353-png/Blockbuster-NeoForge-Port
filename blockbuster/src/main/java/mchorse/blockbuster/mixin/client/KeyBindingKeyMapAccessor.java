package mchorse.blockbuster.mixin.client;

import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyMappingLookup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface KeyBindingKeyMapAccessor
{
    @Accessor("MAP")
    static KeyMappingLookup getKeyMappingLookup()
    {
        throw new AssertionError();
    }
}
