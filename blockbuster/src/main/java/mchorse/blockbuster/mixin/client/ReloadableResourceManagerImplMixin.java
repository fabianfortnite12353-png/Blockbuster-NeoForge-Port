package mchorse.blockbuster.mixin.client;

import java.io.File;
import java.io.InputStream;
import java.util.Optional;

import mchorse.blockbuster.client.ActorsPack;
import mchorse.blockbuster.client.ActorsResourcePack;
import mchorse.blockbuster.client.textures.Textures;
import mchorse.chameleon.client.ChameleonPack;
import mchorse.mclib.utils.resources.MultiResourceLocation;
import mchorse.mclib.utils.resources.MultiskinResources;
import mchorse.mclib.utils.resources.RLUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ReloadableResourceManager.class)
public class ReloadableResourceManagerImplMixin
{
    @Inject(method = "getResource", at = @At("HEAD"), cancellable = true)
    private void blockbuster$actorsPack(ResourceLocation id, CallbackInfoReturnable<Optional<Resource>> cir)
    {
        String namespace = id.getNamespace();
        String path = id.getPath();

        if (path.endsWith(".mcmeta"))
        {
            return;
        }

        if (MultiskinResources.handles(namespace, path))
        {
            MultiResourceLocation multi = MultiskinResources.resolve(namespace, path);

            if (multi == null)
            {
                return;
            }

            Textures.MULTISKIN_KEYS.add(id);

            IoSupplier<InputStream> supplier = () -> RLUtils.getStreamForMultiskin(multi);

            cir.setReturnValue(Optional.of(new Resource(ActorsResourcePack.INSTANCE, supplier)));

            return;
        }

        if (ChameleonPack.handles(namespace, path))
        {
            ChameleonPack chameleon = ChameleonPack.INSTANCE;
            File chameleonFile = chameleon.findFile(path);

            if (chameleonFile == null)
            {
                return;
            }

            IoSupplier<InputStream> supplier = () -> chameleon.open(chameleonFile);

            cir.setReturnValue(Optional.of(new Resource(ActorsResourcePack.INSTANCE, supplier)));

            return;
        }

        if (!ActorsPack.handles(namespace, path))
        {
            return;
        }

        ActorsPack pack = ActorsPack.INSTANCE;

        if (namespace.equals(ActorsPack.DOMAIN))
        {
            File file = pack.findFile(namespace, path);

            if (file == null)
            {
                return;
            }

            IoSupplier<InputStream> supplier = () -> pack.openFile(namespace, path, file);

            cir.setReturnValue(Optional.of(new Resource(ActorsResourcePack.INSTANCE, supplier)));
        }
        else
        {
            IoSupplier<InputStream> supplier = () -> pack.open(namespace, path);

            cir.setReturnValue(Optional.of(new Resource(ActorsResourcePack.INSTANCE, supplier)));
        }
    }
}
