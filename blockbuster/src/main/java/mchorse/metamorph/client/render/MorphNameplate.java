package mchorse.metamorph.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.blockbuster.client.render.Nameplate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Team;

public final class MorphNameplate
{
    public static final float SNEAKING_DISTANCE = 32.0F;
    public static final float STANDING_DISTANCE = 64.0F;

    public static final int DEADMAU5_SHIFT = -10;

    private MorphNameplate()
    {}

    public static boolean canRenderName(boolean self, Team hostTeam, Team viewerTeam,
        boolean visible, boolean player, boolean hasCustomName,
        boolean hudEnabled, boolean cameraEntity, boolean hasPassengers)
    {
        boolean flag = visible;

        if (!self && hostTeam != null)
        {
            Team.Visibility rule = hostTeam.getNameTagVisibility();

            switch (rule)
            {
                case ALWAYS:
                    return flag;
                case NEVER:
                    return false;
                case HIDE_FOR_OTHER_TEAMS:
                    return viewerTeam == null
                        ? flag
                        : hostTeam.isAlliedTo(viewerTeam) && (hostTeam.canSeeFriendlyInvisibles() || flag);
                case HIDE_FOR_OWN_TEAM:
                    return viewerTeam == null
                        ? flag
                        : !hostTeam.isAlliedTo(viewerTeam) && flag;
                default:
                    return true;
            }
        }

        if (!player)
        {
            flag = flag && hasCustomName;
        }

        return hudEnabled && !cameraEntity && flag && !hasPassengers;
    }

    public static boolean isWithinNameDistance(double squaredDistance, boolean sneaking)
    {
        float factor = sneaking ? SNEAKING_DISTANCE : STANDING_DISTANCE;

        return squaredDistance < factor * factor;
    }

    public static float nameHeight(float height, boolean sneaking)
    {
        return height + 0.5F - (sneaking ? 0.25F : 0.0F);
    }

    public static int textShift(String name)
    {
        return "deadmau5".equals(name) ? DEADMAU5_SHIFT : 0;
    }

    public static boolean canRenderName(LivingEntity host)
    {
        Minecraft mc = Minecraft.getInstance();

        if (host == null || mc == null)
        {
            return false;
        }

        LocalPlayer viewer = mc.player;

        if (viewer == null)
        {
            return false;
        }

        return canRenderName(host == viewer,
            host.getTeam(), viewer.getTeam(),
            !host.isInvisibleTo(viewer),
            host instanceof Player,
            host.hasCustomName(),
            Minecraft.renderNames(),
            host == mc.getCameraEntity(),
            host.isVehicle());
    }

    public static void draw(LivingEntity host, LivingEntity target, PoseStack matrices, MultiBufferSource consumers, int light)
    {
        Minecraft mc = Minecraft.getInstance();

        if (host == null || target == null || mc == null)
        {
            return;
        }

        Entity camera = mc.getCameraEntity();

        if (camera == null || !canRenderName(host))
        {
            return;
        }

        boolean sneaking = target.isShiftKeyDown();

        if (!isWithinNameDistance(target.distanceToSqr(camera), sneaking))
        {
            return;
        }

        String name = host.getDisplayName() == null ? "" : host.getDisplayName().getString();

        Nameplate.draw(matrices, consumers, name, nameHeight(target.getBbHeight(), sneaking), textShift(name), sneaking, light);
    }
}
