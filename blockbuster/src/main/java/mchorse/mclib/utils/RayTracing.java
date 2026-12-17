package mchorse.mclib.utils;

import java.util.List;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class RayTracing
{
    /**
     * Get the entity at which given player is looking at
     */
    public static Entity getTargetEntity(Entity input, double maxReach)
    {
        HitResult result = rayTraceWithEntity(input, maxReach);

        return result.getType() == HitResult.Type.ENTITY ? ((EntityHitResult) result).getEntity() : null;
    }

    public static HitResult rayTraceWithEntity(Entity input, double maxReach)
    {
        double blockDistance = maxReach;

        HitResult result = rayTrace(input, maxReach, 1.0F);
        Vec3 eyes = input.getEyePosition(1.0F);

        if (result.getType() != HitResult.Type.MISS)
        {
            blockDistance = result.getLocation().distanceTo(eyes);
        }

        Vec3 look = input.getViewVector(1.0F);
        Vec3 max = eyes.add(look.x * maxReach, look.y * maxReach, look.z * maxReach);
        Vec3 hit = null;
        Entity target = null;

        float area = 1.0F;

        List<Entity> list = input.level().getEntities(input, input.getBoundingBox().expandTowards(look.x * maxReach, look.y * maxReach, look.z * maxReach).inflate(area, area, area), (entity) ->
        {
            return entity != null && entity.isPickable();
        });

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
                    hit = intercept.isPresent() ? intercept.get() : eyes;
                    target = entity;
                    entityDistance = 0.0D;
                }
            }
            else if (intercept.isPresent())
            {
                double eyesDistance = eyes.distanceTo(intercept.get());

                if (eyesDistance < entityDistance || entityDistance == 0.0D)
                {
                    if (entity.getRootVehicle() == input.getRootVehicle() && !canRiderInteract(input))
                    {
                        if (entityDistance == 0.0D)
                        {
                            hit = intercept.get();
                            target = entity;
                        }
                    }
                    else
                    {
                        hit = intercept.get();
                        target = entity;
                        entityDistance = eyesDistance;
                    }
                }
            }
        }

        if (target != null)
        {
            result = new EntityHitResult(target, hit);
        }

        return result;
    }

    public static HitResult rayTrace(Entity input, double blockReachDistance, float partialTicks)
    {
        Vec3 eyePos = input.getEyePosition(partialTicks);
        Vec3 eyeDir = input.getViewVector(partialTicks);
        Vec3 eyeReach = eyePos.add(eyeDir.x * blockReachDistance, eyeDir.y * blockReachDistance, eyeDir.z * blockReachDistance);

        return input.level().clip(new ClipContext(eyePos, eyeReach, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, input));
    }

    private static boolean canRiderInteract(Entity input)
    {
        return false;
    }
}
