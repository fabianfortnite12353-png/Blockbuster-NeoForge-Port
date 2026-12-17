package mchorse.mclib.utils;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public final class ItemStackIO
{
    private ItemStackIO()
    {}

    /**
     * The registry provider to use when no level is at hand.
     */
    public static HolderLookup.Provider provider()
    {
        if (FMLEnvironment.dist == Dist.CLIENT)
        {
            RegistryAccess access = ClientAccess.registryAccess();

            if (access != null)
            {
                return access;
            }
        }

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();

        if (server != null)
        {
            return server.registryAccess();
        }

        return RegistryAccess.EMPTY;
    }

    public static ItemStack fromTag(CompoundTag tag)
    {
        return fromTag(provider(), tag);
    }

    public static ItemStack fromTag(HolderLookup.Provider provider, CompoundTag tag)
    {
        if (tag == null || tag.isEmpty())
        {
            return ItemStack.EMPTY;
        }

        try
        {
            return ItemStack.parseOptional(provider, tag);
        }
        catch (Exception e)
        {
            return ItemStack.EMPTY;
        }
    }

    public static CompoundTag toTag(ItemStack stack)
    {
        return toTag(provider(), stack);
    }

    public static CompoundTag toTag(HolderLookup.Provider provider, ItemStack stack)
    {
        if (stack == null || stack.isEmpty())
        {
            return new CompoundTag();
        }

        Tag tag = stack.save(provider);

        return tag instanceof CompoundTag ? (CompoundTag) tag : new CompoundTag();
    }

    public static ItemStack read(ByteBuf buffer)
    {
        CompoundTag tag = new FriendlyByteBuf(buffer).readNbt();

        return fromTag(tag);
    }

    public static void write(ByteBuf buffer, ItemStack stack)
    {
        new FriendlyByteBuf(buffer).writeNbt(toTag(stack));
    }

    /** Isolated so the dedicated server never loads client classes. */
    private static class ClientAccess
    {
        static RegistryAccess registryAccess()
        {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();

            if (mc != null && mc.level != null)
            {
                return mc.level.registryAccess();
            }

            return null;
        }
    }
}
