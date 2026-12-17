package mchorse.chameleon.lib;

import mchorse.mclib.math.Variable;
import mchorse.mclib.math.molang.MolangParser;
import mchorse.mclib.math.molang.expressions.MolangExpression;
import mchorse.mclib.utils.Interpolations;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MolangHelper
{
    public interface IClientContext
    {
        /** {@code Minecraft.getRenderPartialTicks()}. */
        float partialTick();

        int actorCount(Level world);

        Vec3 cameraPosition();
    }

    /** Installed at client init; {@code null} on a server / in tests. */
    public static IClientContext context;

    public static void registerVars(MolangParser parser)
    {
        parser.register(new Variable("query.anim_time", 0));
        parser.register(new Variable("query.life_time", 0));
        parser.register(new Variable("query.actor_count", 0));
        parser.register(new Variable("query.time_of_day", 0));
        parser.register(new Variable("query.moon_phase", 0));
        parser.register(new Variable("query.distance_from_camera", 0));
        parser.register(new Variable("query.is_on_ground", 0));
        parser.register(new Variable("query.is_in_water", 0));
        parser.register(new Variable("query.is_in_water_or_rain", 0));
        parser.register(new Variable("query.health", 0));
        parser.register(new Variable("query.max_health", 0));
        parser.register(new Variable("query.is_on_fire", 0));
        parser.register(new Variable("query.ground_speed", 0));
        parser.register(new Variable("query.yaw_speed", 0));
    }

    public static void setMolangVariables(MolangParser parser, LivingEntity target, float frame)
    {
        parser.setValue("query.anim_time", frame / 20);
        parser.setValue("query.life_time", frame / 20);

        IClientContext client = context;
        Level world = target.level();
        float partialTick = client == null ? 0F : client.partialTick();

        parser.setValue("query.actor_count", client == null ? 0 : client.actorCount(world));
        parser.setValue("query.time_of_day", normalizeTime(world.getGameTime()));
        parser.setValue("query.moon_phase", world.getMoonPhase());

        Vec3 entityPosition = new Vec3(
            Mth.lerp(partialTick, target.xo, target.getX()),
            Mth.lerp(partialTick, target.yo, target.getY()),
            Mth.lerp(partialTick, target.zo, target.getZ())
        );
        Vec3 camera = client == null ? entityPosition : client.cameraPosition();
        double distance = camera.distanceTo(entityPosition);

        parser.setValue("query.distance_from_camera", distance);
        parser.setValue("query.is_on_ground", booleanToDouble(target.onGround()));
        parser.setValue("query.is_in_water", booleanToDouble(target.isInWater()));
        parser.setValue("query.is_in_water_or_rain", booleanToDouble(target.isInWaterRainOrBubble()));

        parser.setValue("query.health", target.getHealth());
        parser.setValue("query.max_health", target.getMaxHealth());
        parser.setValue("query.is_on_fire", booleanToDouble(target.isOnFire()));

        Vec3 motion = target.getDeltaMovement();
        double dx = motion.x;
        double dz = motion.z;
        float groundSpeed = Mth.sqrt((float) ((dx * dx) + (dz * dz)));
        parser.setValue("query.ground_speed", groundSpeed);

        parser.setValue("query.yaw_speed", target.yHeadRot - target.yHeadRotO);

        /* Chameleon specific queries */
        float yaw = Interpolations.lerp(target.yHeadRotO, target.yHeadRot, partialTick);
        float bodyYaw = Interpolations.lerp(target.yBodyRotO, target.yBodyRot, partialTick);

        parser.setValue("query.head_yaw", yaw - bodyYaw);
        parser.setValue("query.head_pitch", Interpolations.lerp(target.xRotO, target.getXRot(), partialTick));

        double velocity = Math.sqrt(motion.x * motion.x + motion.y * motion.y + motion.z * motion.z);
        float limbSwingAmount = target.walkAnimation.speed(partialTick);
        float limbSwing = target.walkAnimation.position(partialTick);

        /* There is still a tiny bit of vertical velocity (gravity) when an
         * entity stands still, so set it to zero in that case */
        if (target.onGround() && motion.y < 0 && (Math.abs(motion.x) < 0.001 || Math.abs(motion.z) < 0.001))
        {
            velocity = 0;
        }

        if (limbSwingAmount > 1.0F)
        {
            limbSwingAmount = 1.0F;
        }

        parser.setValue("query.velocity", velocity);
        parser.setValue("query.limb_swing", limbSwing);
        parser.setValue("query.limb_swing_amount", limbSwingAmount);
        parser.setValue("query.age", target.tickCount + partialTick);
    }

    private static double normalizeTime(long totalWorldTime)
    {
        return totalWorldTime / 24000D;
    }

    private static double booleanToDouble(boolean bool)
    {
        return bool ? 1D : 0D;
    }

    public static double getValue(MolangExpression value, Component component, Direction.Axis axis)
    {
        double out = value.get();

        if (component == Component.ROTATION)
        {
            if (axis == Direction.Axis.X || axis == Direction.Axis.Y)
            {
                out *= -1;
            }
        }
        else if (component == Component.SCALE)
        {
            out = out - 1;
        }

        return out;
    }

    public static enum Component
    {
        POSITION, ROTATION, SCALE
    }
}
