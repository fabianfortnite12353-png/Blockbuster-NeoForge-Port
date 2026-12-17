package mchorse.metamorph.api;

import java.util.List;
import java.util.Optional;
import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.models.IMorphProvider;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.mixin.EntityTypeAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EntityUtils
{
    public static CompoundTag stripEntityNBT(CompoundTag tag)
    {
        /* Meta stuff */
        tag.remove("Dimension");
        tag.remove("HurtTime");
        tag.remove("DeathTime");
        tag.remove("HurtByTimestamp");
        tag.remove("Health");
        tag.remove("PortalCooldown");
        tag.remove("Leashed");
        tag.remove("Air");
        tag.remove("id");
        tag.remove("Invulnerable");

        /* Inventory and equipment */
        tag.remove("ArmorDropChances");
        tag.remove("HandDropChances");
        tag.remove("HandItems");
        tag.remove("Inventory");
        tag.remove("LeftHanded");
        tag.remove("CanPickUpLoot");

        /* Space data */
        tag.remove("Pos");
        tag.remove("Motion");
        tag.remove("Rotation");
        tag.remove("FallDistance");
        tag.remove("FallFlying");
        tag.remove("OnGround");
        tag.remove("Fire");
        tag.remove("ArmorItems");

        tag.remove("UUIDLeast");
        tag.remove("UUIDMost");
        tag.remove("UUID");

        /* Attributes */
        tag.remove("Attributes");

        /* Shulker tags stripping */
        tag.remove("Peek");
        tag.remove("AttachFace");
        tag.remove("APX");
        tag.remove("APY");
        tag.remove("APZ");

        /* Zombie pigmen stripping */
        tag.remove("Anger");
        tag.remove("HurtBy");

        /* Chicken de-egging */
        tag.remove("EggLayTime");

        return tag;
    }

    public static boolean compareData(CompoundTag a, CompoundTag b)
    {
        if (a == null || b == null)
        {
            return a == b;
        }

        /* Different count of tags? They're different */
        if (a.size() != b.size())
        {
            return false;
        }

        for (String key : a.getAllKeys())
        {
            Tag aTag = a.get(key);
            Tag bTag = b.get(key);

            /* Supporting condition for size check above, in case if the size is
             * the same, but different keys are missing */
            if (bTag == null)
            {
                return false;
            }

            /* We check only strings and primitives, lists and compounds aren't
             * concern of mine */
            if (!(aTag instanceof NumericTag) && !(aTag instanceof StringTag))
            {
                continue;
            }

            if (!aTag.equals(bTag))
            {
                return false;
            }
        }

        return true;
    }

    @SuppressWarnings("unchecked")
    public static Entity createEntity(Level world, EntityType<?> type)
    {
        if (world == null || type == null)
        {
            return null;
        }

        try
        {
            Entity created = type.create(world);

            if (created != null)
            {
                return created;
            }

            if (type.isEnabled(world.enabledFeatures()))
            {
                return null;
            }

            return ((EntityTypeAccessor) type).metamorph$getFactory().create(type, world);
        }
        catch (Exception e)
        {
            Metamorph.LOGGER.warn("Couldn't create an entity of type " + BuiltInRegistries.ENTITY_TYPE.getKey(type), e);

            return null;
        }
    }

    public static boolean isFeatureGated(EntityType<?> type)
    {
        return type != null && !type.isEnabled(FeatureFlags.VANILLA_SET);
    }

    public static AbstractMorph getMorph(LivingEntity entity)
    {
        if (entity instanceof IMorphProvider)
        {
            return ((IMorphProvider) entity).getMorph();
        }
        else if (entity instanceof Player player)
        {
            IMorphing cap = Morphing.get(player);

            if (cap != null)
            {
                return cap.getCurrentMorph();
            }
        }

        return null;
    }

    public static EquipmentSlot slotForIndex(int index)
    {
        switch (index)
        {
            case 1:
                return EquipmentSlot.OFFHAND;
            case 2:
                return EquipmentSlot.FEET;
            case 3:
                return EquipmentSlot.LEGS;
            case 4:
                return EquipmentSlot.CHEST;
            case 5:
                return EquipmentSlot.HEAD;
            default:
                return EquipmentSlot.MAINHAND;
        }
    }

    public static String getPose(LivingEntity entity, String custom, boolean sneak)
    {
        boolean empty = custom.isEmpty();

        if (!empty && !sneak)
        {
            return custom;
        }

        if (entity.isFallFlying())
        {
            return "flying";
        }
        else if (entity.isPassenger())
        {
            return "riding";
        }
        else if (entity.isShiftKeyDown())
        {
            return sneak && !empty ? custom : "sneaking";
        }

        return "standing";
    }

    public static void forceUpdateSize(Player player, AbstractMorph morph)
    {
        if (morph != null)
        {
            morph.updateSize(player, morph.getWidth(player), morph.getHeight(player));
        }
        else
        {
            float width;
            float height;

            if (player.isFallFlying())
            {
                width = 0.6F;
                height = 0.6F;
            }
            else if (player.isSleeping())
            {
                width = 0.2F;
                height = 0.2F;
            }
            else if (player.isShiftKeyDown())
            {
                width = 0.6F;
                height = 1.65F;
            }
            else
            {
                width = 0.6F;
                height = 1.8F;
            }

            AbstractMorph.updateSizeDefault(player, width, height);
        }
    }

    public static boolean canPlayerMorphFit(Player player, AbstractMorph currentMorph, AbstractMorph newMorph)
    {
        boolean canFit;

        forceUpdateSize(player, newMorph);
        canFit = player.level().noCollision(player, player.getBoundingBox());
        forceUpdateSize(player, currentMorph);

        return canFit;
    }

    public static Entity getTargetEntity(Entity input, double maxReach)
    {
        double blockDistance = maxReach;

        BlockHitResult result = rayTrace(input, maxReach, 1.0F);
        Vec3 eyes = new Vec3(input.getX(), input.getY() + input.getEyeHeight(), input.getZ());

        if (result != null && result.getType() != HitResult.Type.MISS)
        {
            blockDistance = result.getLocation().distanceTo(eyes);
        }

        Vec3 look = input.getViewVector(1.0F);
        Vec3 max = eyes.add(look.x * maxReach, look.y * maxReach, look.z * maxReach);
        Entity target = null;

        float area = 1.0F;

        List<Entity> list = input.level().getEntities(input,
            input.getBoundingBox().expandTowards(look.x * maxReach, look.y * maxReach, look.z * maxReach).inflate(area, area, area),
            (entity) -> entity != null && entity.isPickable());

        double entityDistance = blockDistance;

        for (int i = 0; i < list.size(); ++i)
        {
            Entity entity = list.get(i);

            if (entity == input)
            {
                continue;
            }

            AABB aabb = entity.getBoundingBox().inflate(entity.getPickRadius());
            Optional<Vec3> intercept = aabb.clip(eyes, max);

            if (aabb.contains(eyes))
            {
                if (entityDistance >= 0.0D)
                {
                    target = entity;
                    entityDistance = 0.0D;
                }
            }
            else if (intercept.isPresent())
            {
                double eyesDistance = eyes.distanceTo(intercept.get());

                if (eyesDistance < entityDistance || entityDistance == 0.0D)
                {
                    if (entity.getRootVehicle() == input.getRootVehicle())
                    {
                        if (entityDistance == 0.0D)
                        {
                            target = entity;
                        }
                    }
                    else
                    {
                        target = entity;
                        entityDistance = eyesDistance;
                    }
                }
            }
        }

        return target;
    }

    public static BlockHitResult rayTrace(Entity input, double blockReachDistance, float partialTicks)
    {
        Vec3 eyePos = new Vec3(input.getX(), input.getY() + input.getEyeHeight(), input.getZ());
        Vec3 eyeDir = input.getViewVector(partialTicks);
        Vec3 eyeReach = eyePos.add(eyeDir.x * blockReachDistance, eyeDir.y * blockReachDistance, eyeDir.z * blockReachDistance);

        return input.level().clip(new ClipContext(eyePos, eyeReach,
            ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, input));
    }
}
