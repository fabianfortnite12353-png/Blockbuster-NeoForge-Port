package mchorse.blockbuster.recording;

import mchorse.blockbuster.recording.actions.InteractBlockAction;
import mchorse.blockbuster.recording.data.Frame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import java.lang.reflect.Method;
import java.util.List;

public class LTHelper
{
    public static final String METHOD = "playerRightClickServer";

    public static final double RAY_LENGTH = 8;

    public record ApiCandidate(String name, boolean probed, String note)
    {}

    public static final List<ApiCandidate> API_CLASSES = List.of(
        new ApiCandidate(
            "com.creativemd.littletiles.common.api.LittleTileAPI",
            true,
            "LittleTiles v1.5.0-pre199_31_mc1.12.2+ - the entry point 1.12.2 Blockbuster bound to."
        ),
        new ApiCandidate(
            "team.creative.littletiles",
            false,
            "Modern LittleTiles namespace. Entry point not verified against a real release yet."
        )
    );

    private static Method method;
    private static boolean weTried;

    private static int lookups;

    public static Vec3[] ray(float pitch, float yaw, double x, double y, double z, double eyeHeight)
    {
        Vec3 pos = new Vec3(x, y, z).add(0, eyeHeight, 0);
        Vec3 look = Vec3.directionFromRotation(pitch, yaw).scale(RAY_LENGTH);

        return new Vec3[] {pos, pos.add(look)};
    }

    public static Vec3[] ray(Player player, Frame frame)
    {
        player.setXRot(frame.pitch);
        player.setYRot(frame.yaw);

        return ray(player.getXRot(), player.getYRot(), frame.x, frame.y, frame.z, player.getEyeHeight());
    }

    public static boolean playerRightClickServer(Player player, Frame frame)
    {
        lookup();

        if (method == null)
        {
            return false;
        }

        Vec3[] ray = ray(player, frame);

        return invoke(player, ray[0], ray[1]);
    }

    static boolean invoke(Player player, Vec3 origin, Vec3 end)
    {
        if (method == null)
        {
            return false;
        }

        try
        {
            Object object = method.invoke(null, player, origin, end);

            return object instanceof Boolean && ((Boolean) object).booleanValue();
        }
        catch (Throwable t)
        {
            t.printStackTrace();
        }

        return false;
    }

    static void lookup()
    {
        if (method != null || weTried)
        {
            return;
        }

        weTried = true;

        for (ApiCandidate candidate : API_CLASSES)
        {
            if (!candidate.probed())
            {
                continue;
            }

            try
            {
                lookups++;

                Class<?> clazz = Class.forName(candidate.name());

                method = clazz.getMethod(METHOD, Player.class, Vec3.class, Vec3.class);

                return;
            }
            catch (Throwable t)
            {
                /* Silent: "LittleTiles is not installed" is the normal case. */
            }
        }
    }

    static int lookups()
    {
        return lookups;
    }

    static boolean weTried()
    {
        return weTried;
    }

    static void bind(Method found)
    {
        method = found;
        weTried = true;
    }

    static void reset()
    {
        method = null;
        weTried = false;
        lookups = 0;
    }
}
