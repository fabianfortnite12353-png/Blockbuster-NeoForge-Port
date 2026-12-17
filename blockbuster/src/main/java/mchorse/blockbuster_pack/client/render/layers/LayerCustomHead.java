package mchorse.blockbuster_pack.client.render.layers;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mchorse.blockbuster.api.ModelLimb;
import mchorse.blockbuster.api.ModelLimb.ArmorSlot;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import mchorse.blockbuster.utils.StackNBT;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ResolvableProfile;
import java.util.Optional;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import java.util.function.Function;

public class LayerCustomHead
{
    private final SkullModelBase skullModel;

    private final Function<GameProfile, GameProfile> profileResolver;

    public LayerCustomHead(SkullModelBase skullModel, Function<GameProfile, GameProfile> profileResolver)
    {
        this.skullModel = skullModel;
        this.profileResolver = profileResolver;
    }

    public void doRenderLayer(PoseStack matrices, MultiBufferSource vertexConsumers, int light, LivingEntity entity, ModelCustom model, float limbSwing, float scale)
    {
        ItemStack stack = entity.getItemBySlot(EquipmentSlot.HEAD);

        if (stack.isEmpty() || model.armor == null)
        {
            return;
        }

        for (ModelCustomRenderer limb : model.armor)
        {
            if (limb.limb.slot != ArmorSlot.HEAD)
            {
                continue;
            }

            matrices.pushPose();
            limb.postRender(matrices, scale);

            this.renderItem(matrices, vertexConsumers, light, entity, stack, limb.limb, limbSwing);

            matrices.popPose();
        }
    }

    protected void renderItem(PoseStack matrices, MultiBufferSource vertexConsumers, int light, LivingEntity entity, ItemStack stack, ModelLimb limb, float limbSwing)
    {
        Item item = stack.getItem();

        if (isSkull(item))
        {
            applySkullTransform(matrices, limb);

            GameProfile profile = this.resolveSkullProfile(stack);
            SkullBlock.Type type = ((AbstractSkullBlock) ((BlockItem) item).getBlock()).getType();

            if (this.skullModel != null)
            {
                RenderType renderLayer = SkullBlockRenderer.getRenderType(type, profile == null ? null : new ResolvableProfile(profile));

                SkullBlockRenderer.renderSkull(Direction.UP, 180.0F, limbSwing, matrices, vertexConsumers, light, this.skullModel, renderLayer);
            }
        }
        else if (!(item instanceof ArmorItem) || ((ArmorItem) item).getEquipmentSlot() != EquipmentSlot.HEAD)
        {
            applyItemTransform(matrices, limb);

            Minecraft.getInstance().getItemRenderer().renderStatic(entity, stack, ItemDisplayContext.HEAD, false, matrices, vertexConsumers, entity.level(), light, OverlayTexture.NO_OVERLAY, entity.getId());
        }
    }

    public static void applySkullTransform(PoseStack matrices, ModelLimb limb)
    {
        float w = limb.size[0] / 8F;
        float h = limb.size[1] / 8F;
        float d = limb.size[2] / 8F;

        float offsetX = limb.anchor[0] * w / 2;
        float offsetY = limb.anchor[1] * h / 2;
        float offsetZ = limb.anchor[2] * d / 2;

        matrices.translate(-w / 4 + offsetX, h / 2 - offsetY, d / 4 - offsetZ);
        matrices.scale(1.1875F * w, -1.1875F * h, -1.1875F * d);
    }

    public static void applyItemTransform(PoseStack matrices, ModelLimb limb)
    {
        float w = limb.size[0] / 8F;
        float h = limb.size[1] / 8F;
        float d = limb.size[2] / 8F;

        float offsetX = limb.anchor[0] * w / 2;
        float offsetY = limb.anchor[1] * h / 2;
        float offsetZ = limb.anchor[2] * d / 2;

        matrices.translate(-w / 4 + offsetX, h / 4 - offsetY, d / 4 - offsetZ);
        matrices.mulPose(Axis.YP.rotationDegrees(180.0F));
        matrices.scale(0.625F * w, -0.625F * h, -0.625F * d);
    }

    private static boolean isSkull(Item item)
    {
        return item instanceof BlockItem && ((BlockItem) item).getBlock() instanceof AbstractSkullBlock;
    }

    /** Profiles whose async resolve is currently running (avoids a resolve per frame). */
    private static final java.util.Set<ResolvableProfile> PENDING = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public GameProfile resolveSkullProfile(ItemStack stack)
    {
        ResolvableProfile component = stack.get(DataComponents.PROFILE);

        if (component != null)
        {
            if (!component.isResolved() && PENDING.add(component))
            {
                component.resolve().thenAcceptAsync((resolved) ->
                {
                    stack.set(DataComponents.PROFILE, resolved);
                    PENDING.remove(component);
                }, Minecraft.getInstance());
            }

            return component.gameProfile();
        }

        CompoundTag custom = StackNBT.copy(stack);

        if (custom == null)
        {
            return null;
        }

        GameProfile profile = resolveSkullProfile(custom, this.profileResolver);

        if (profile != null)
        {
            StackNBT.set(stack, custom);
        }

        return profile;
    }

    public static GameProfile resolveProfile(GameProfile profile)
    {
        if (profile == null || profile.getName() == null || profile.getName().isEmpty())
        {
            return profile;
        }

        if (!profile.getProperties().isEmpty())
        {
            return profile;
        }

        GameProfile resolved = SkullBlockEntity.fetchGameProfile(profile.getName()).getNow(Optional.empty()).orElse(null);

        return resolved == null ? profile : resolved;
    }

    public static GameProfile resolveSkullProfile(CompoundTag nbt, Function<GameProfile, GameProfile> resolver)
    {
        if (nbt == null)
        {
            return null;
        }

        if (nbt.contains("SkullOwner", Tag.TAG_COMPOUND))
        {
            return readGameProfile(nbt.getCompound("SkullOwner"));
        }
        else if (nbt.contains("SkullOwner", Tag.TAG_STRING))
        {
            String name = nbt.getString("SkullOwner");

            if (name != null && !name.isEmpty())
            {
                GameProfile profile = resolver.apply(new GameProfile(Util.NIL_UUID, name));

                nbt.put("SkullOwner", writeGameProfile(new CompoundTag(), profile));

                return profile;
            }
        }

        return null;
    }

    public static GameProfile readGameProfile(CompoundTag tag)
    {
        String name = tag.contains("Name", Tag.TAG_STRING) ? tag.getString("Name") : null;
        java.util.UUID id = tag.hasUUID("Id") ? tag.getUUID("Id") : null;

        try
        {
            GameProfile profile = new GameProfile(id, name);

            if (tag.contains("Properties", Tag.TAG_COMPOUND))
            {
                CompoundTag properties = tag.getCompound("Properties");

                for (String key : properties.getAllKeys())
                {
                    net.minecraft.nbt.ListTag list = properties.getList(key, Tag.TAG_COMPOUND);

                    for (int i = 0; i < list.size(); i++)
                    {
                        CompoundTag entry = list.getCompound(i);
                        String value = entry.getString("Value");

                        if (entry.contains("Signature", Tag.TAG_STRING))
                        {
                            profile.getProperties().put(key, new com.mojang.authlib.properties.Property(key, value, entry.getString("Signature")));
                        }
                        else
                        {
                            profile.getProperties().put(key, new com.mojang.authlib.properties.Property(key, value));
                        }
                    }
                }
            }

            return profile;
        }
        catch (Throwable t)
        {
            return null;
        }
    }

    public static CompoundTag writeGameProfile(CompoundTag tag, GameProfile profile)
    {
        if (profile.getName() != null && !profile.getName().isEmpty())
        {
            tag.putString("Name", profile.getName());
        }

        if (profile.getId() != null)
        {
            tag.putUUID("Id", profile.getId());
        }

        if (!profile.getProperties().isEmpty())
        {
            CompoundTag properties = new CompoundTag();

            for (String key : profile.getProperties().keySet())
            {
                net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();

                for (com.mojang.authlib.properties.Property property : profile.getProperties().get(key))
                {
                    CompoundTag entry = new CompoundTag();

                    entry.putString("Value", property.value());

                    if (property.hasSignature())
                    {
                        entry.putString("Signature", property.signature());
                    }

                    list.add(entry);
                }

                properties.put(key, list);
            }

            tag.put("Properties", properties);
        }

        return tag;
    }
}
