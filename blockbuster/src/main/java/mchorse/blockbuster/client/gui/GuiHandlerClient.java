package mchorse.blockbuster.client.gui;

import mchorse.blockbuster.BlockbusterClient;
import mchorse.blockbuster.aperture.CameraHandler;
import mchorse.blockbuster.client.gui.dashboard.GuiBlockbusterPanels;
import mchorse.blockbuster.common.BlockbusterPermissions;
import mchorse.blockbuster.common.GuiHandler;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.blockbuster.recording.scene.SceneLocation;
import mchorse.mclib.client.gui.mclib.GuiDashboard;
import mchorse.mclib.client.gui.utils.ScreenOpener;
import mchorse.mclib.permissions.PermissionUtils;
import mchorse.mclib.utils.EntityUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.function.Function;
import java.util.function.IntFunction;

public final class GuiHandlerClient
{
    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster");

    public static IntFunction<Entity> entityResolver = GuiHandlerClient::resolveEntity;

    public static Function<BlockPos, BlockEntity> blockEntityResolver = GuiHandlerClient::resolveBlockEntity;

    private GuiHandlerClient()
    {}

    /** Test hook: restore the production world lookups. */
    public static void resetSeams()
    {
        entityResolver = GuiHandlerClient::resolveEntity;
        blockEntityResolver = GuiHandlerClient::resolveBlockEntity;
    }

    private static Entity resolveEntity(int id)
    {
        Minecraft mc = Minecraft.getInstance();

        return mc == null || mc.level == null ? null : mc.level.getEntity(id);
    }

    private static BlockEntity resolveBlockEntity(BlockPos pos)
    {
        Minecraft mc = Minecraft.getInstance();

        return mc == null || mc.level == null ? null : mc.level.getBlockEntity(pos);
    }

    public static void install()
    {
        GuiHandler.register(GuiHandler.PLAYBACK, (x, y, z) ->
        {
            if (!CameraHandler.isApertureLoaded())
            {
                return;
            }

            openPlayback();
        });

        GuiHandler.register(GuiHandler.ACTOR, (x, y, z) ->
        {
            Entity entity = entityResolver.apply(x);

            if (!(entity instanceof EntityActor))
            {
                LOGGER.warn("GuiHandler ACTOR open: entity {} is not an EntityActor - ignored", x);

                return;
            }

            openActor((EntityActor) entity);
        });

        GuiHandler.register(GuiHandler.MODEL_BLOCK, (x, y, z) ->
        {
            BlockEntity be = blockEntityResolver.apply(new BlockPos(x, y, z));

            if (!(be instanceof TileEntityModel))
            {
                LOGGER.warn("GuiHandler MODEL_BLOCK open: no model block entity at ({}, {}, {}) - ignored", x, y, z);

                return;
            }

            openModelBlock((TileEntityModel) be);
        });

        GuiHandler.setModelBlockOpener((player, x, y, z) ->
        {
            if (EntityUtils.isAdventureMode(player))
            {
                return;
            }

            PermissionUtils.hasPermission(player, BlockbusterPermissions.editModelBlock, (allowed) ->
            {
                if (allowed)
                {
                    GuiHandler.route(GuiHandler.MODEL_BLOCK, x, y, z);
                }
            });
        });
    }

    public static void openPlayback()
    {
        CameraHandler.attach(new SceneLocation(), Collections.emptyList());
    }

    public static void openActor(EntityActor actor)
    {
        GuiActor.open(Minecraft.getInstance(), actor);
    }

    public static void openModelBlock(TileEntityModel model)
    {
        GuiDashboard dashboard = GuiDashboard.get();
        GuiBlockbusterPanels panels = BlockbusterClient.panels;

        if (dashboard == null || panels == null || panels.modelPanel == null)
        {
            LOGGER.warn("GuiHandler MODEL_BLOCK open: the dashboard model panel is not available - ignored");

            return;
        }

        dashboard.panels.setPanel(panels.modelPanel);
        panels.modelPanel.openModelBlock(model);

        ScreenOpener.open(dashboard);
    }
}
