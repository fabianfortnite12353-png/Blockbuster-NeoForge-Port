package mchorse.blockbuster.aperture;

import mchorse.aperture.ClientProxy;
import mchorse.aperture.client.gui.GuiCameraEditor;
import mchorse.aperture.events.CameraEditorEvent;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.BlockbusterClient;
import mchorse.blockbuster.aperture.gui.GuiDirectorConfigOptions;
import mchorse.blockbuster.aperture.gui.GuiPlayback;
import mchorse.blockbuster.aperture.network.common.PacketRequestLength;
import mchorse.blockbuster.audio.AudioRenderer;
import mchorse.blockbuster.client.gui.dashboard.GuiBlockbusterPanels;
import mchorse.blockbuster.client.gui.dashboard.panels.recording_editor.GuiRecordingEditorPanel;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.scene.PacketSceneRequestCast;
import mchorse.blockbuster.network.common.scene.sync.PacketSceneGoto;
import mchorse.blockbuster.network.common.scene.sync.PacketScenePlay;
import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.scene.Replay;
import mchorse.blockbuster.recording.scene.SceneLocation;
import mchorse.blockbuster.utils.EntityUtils;
import mchorse.blockbuster.utils.mclib.BBIcons;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDrawable;
import mchorse.mclib.client.gui.mclib.GuiDashboard;
import mchorse.mclib.client.gui.utils.Area;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.LegacyKeyCodes;
import mchorse.mclib.client.gui.utils.ScrollArea;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.Direction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.Entity;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CameraHandlerClient
{
    public static GuiElement cameraEditorElements;

    public static GuiElement editorElement;

    private static boolean registered;

    public static synchronized void register()
    {
        if (registered)
        {
            return;
        }

        registered = true;

        CameraHandler.playerPositionUpdater = () ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc != null && mc.player != null && ClientProxy.cameraEditor != null)
            {
                ClientProxy.cameraEditor.position.set(mc.player);
            }
        };

        CameraHandler.recordPanelMover = (panel) ->
        {
            if (panel instanceof GuiRecordingEditorPanel)
            {
                moveRecordPanelToEditor((GuiRecordingEditorPanel) panel);
            }
        };

        CameraHandler.playbackScreenOpener = (location, scenes) ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc == null)
            {
                return;
            }

            GuiPlayback playback = new GuiPlayback();

            playback.setLocation(location, scenes);
            mc.setScreen(playback);
        };

        CameraHandler.cameraEditorOpener = () -> ClientProxy.openCameraEditor();

        ClientProxy.EVENT_BUS.onScrubbed(CameraHandlerClient::onCameraScrub);
        ClientProxy.EVENT_BUS.onPlayback(CameraHandlerClient::onCameraPlause);
        ClientProxy.EVENT_BUS.onRewind(CameraHandlerClient::onCameraRewind);
        ClientProxy.EVENT_BUS.onOptions(CameraHandlerClient::onCameraOptions);
        ClientProxy.EVENT_BUS.onInit(CameraHandlerClient::onCameraEditorInit);
    }

    /* Event listeners */

    public static void onCameraScrub(CameraEditorEvent.Scrubbed event)
    {
        SceneLocation location = CameraHandler.get();

        if (location != null)
        {
            Dispatcher.sendToServer(new PacketSceneGoto(location, event.position, CameraHandler.actions.get()));
        }

        GuiBlockbusterPanels dashboard = BlockbusterClient.panels;

        if (dashboard != null && dashboard.recordingEditorPanel != null && dashboard.recordingEditorPanel.timeline.isVisible())
        {
            ScrollArea scroll = dashboard.recordingEditorPanel.timeline.scroll;

            scroll.scrollIntoView(scroll.scrollItemSize * (event.position - dashboard.recordingEditorPanel.record.preDelay), 2);
            dashboard.recordingEditorPanel.timeline.cursor = event.position;
        }
    }

    public static void onCameraPlause(CameraEditorEvent.Playback event)
    {
        SceneLocation location = CameraHandler.get();

        if (location != null)
        {
            Dispatcher.sendToServer(new PacketScenePlay(location, event.play ? PacketScenePlay.PLAY : PacketScenePlay.PAUSE, event.position));
        }
    }

    public static void onCameraRewind(CameraEditorEvent.Rewind event)
    {
        SceneLocation location = CameraHandler.get();

        if (location == null)
        {
            return;
        }

        Dispatcher.sendToServer(new PacketScenePlay(location, PacketScenePlay.RESTART, event.position));

        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.level == null || BlockbusterClient.panels == null || BlockbusterClient.panels.scenePanel == null)
        {
            return;
        }

        List<Replay> sceneReplays = BlockbusterClient.panels.scenePanel.getReplays();

        if (sceneReplays == null)
        {
            return;
        }

        List<String> replays = new ArrayList<String>();

        for (Replay replay : sceneReplays)
        {
            replays.add(replay.id);
        }

        List<EntityActor> doomed = new ArrayList<EntityActor>();

        for (Entity entity : mc.level.entitiesForRendering())
        {
            if (!(entity instanceof EntityActor actor) || !actor.isAlive())
            {
                continue;
            }

            RecordPlayer player = EntityUtils.getRecordPlayer(actor);

            if (player != null && player.record != null && replays.contains(player.record.filename))
            {
                doomed.add(actor);
            }
        }

        for (EntityActor actor : doomed)
        {
            actor.discard();
        }
    }

    public static void onCameraOptions(CameraEditorEvent.Options event)
    {
        event.options.add(new GuiDirectorConfigOptions(Minecraft.getInstance(), event.editor));
    }

    public static void onCameraEditorInit(CameraEditorEvent.Init event)
    {
        CameraHandler.location = null;

        GuiDashboard.get();

        Minecraft mc = Minecraft.getInstance();
        GuiCameraEditor editor = event.editor;
        GuiBlockbusterPanels panels = BlockbusterClient.panels;
        GuiRecordingEditorPanel record = panels == null ? null : panels.recordingEditorPanel;

        /* Just in case */
        if (record == null)
        {
            return;
        }

        editorElement = new GuiElement(mc)
        {
            @Override
            public boolean mouseClicked(GuiContext context)
            {
                return super.mouseClicked(context) || (record.actionEditor.delegate != null && record.actionEditor.area.isInside(context));
            }

            @Override
            public boolean mouseScrolled(GuiContext context)
            {
                return super.mouseScrolled(context) || (record.actionEditor.delegate != null && record.actionEditor.area.isInside(context));
            }

            @Override
            public void draw(GuiContext context)
            {
                if (this.isVisible() && record.actionEditor.delegate != null)
                {
                    Area area = record.actionEditor.delegate.area;

                    area.draw(0x66000000);
                }

                if (editor.getRunner().isRunning())
                {
                    ScrollArea scroll = record.timeline.scroll;

                    scroll.scrollIntoView(scroll.scrollItemSize * (int) (editor.getRunner().ticks - record.record.preDelay), 2);
                    record.timeline.cursor = (int) editor.getRunner().ticks;
                }

                super.draw(context);
            }
        };
        editorElement.noCulling();

        Consumer<GuiIconElement> refresh = (b) ->
        {
            boolean show = editorElement.isVisible();

            editor.panel.flex().h(1, show ? -150 : -70);
            editor.timeline.flex().y(1, show ? -100 : -20);
            record.records.flex().h(1, show ? -80 : 0);
            b.both(show ? Icons.DOWNLOAD : Icons.UPLOAD);

            editor.root.resize();
        };

        GuiIconElement open = new GuiIconElement(mc, BBIcons.EDITOR, (b) -> record.records.toggleVisible());
        GuiIconElement toggle = new GuiIconElement(mc, Icons.UPLOAD, (b) ->
        {
            if (!record.timeline.isVisible())
            {
                return;
            }

            editorElement.setVisible(!editorElement.isVisible());
            refresh.accept(b);
        });

        GuiDrawable drawable = new GuiDrawable((context) ->
        {
            int w = (int) (editor.root.area.w * Blockbuster.audioWaveformWidth.get());

            AudioRenderer.renderAll(editor.root.area.x + (editor.root.area.w - w) / 2, editor.timeline.area.y - 15, w, Blockbuster.audioWaveformHeight.get(), context.screen.width, context.screen.height);
            record.timeline.cursor = editor.timeline.value;
        });

        IKey category = IKey.lang("blockbuster.gui.aperture.keys.category");
        IKey toggleEditor = IKey.lang("blockbuster.gui.aperture.keys.toggle_editor");
        IKey detachScene = IKey.lang("blockbuster.gui.aperture.keys.detach_scene");
        IKey reloadScene = IKey.lang("blockbuster.gui.aperture.keys.reload_scene");

        GuiDirectorConfigOptions directorOptions = editor.config.getChildren(GuiDirectorConfigOptions.class).get(0);

        open.tooltip(IKey.lang("blockbuster.gui.dashboard.player_recording"), Direction.TOP);
        open.keys().register(IKey.lang("blockbuster.gui.aperture.keys.toggle_list"), LegacyKeyCodes.KEY_L, () -> open.clickItself(editor.context)).held(LegacyKeyCodes.KEY_LCONTROL).category(category);
        toggle.tooltip(toggleEditor, Direction.TOP);
        toggle.keys().register(toggleEditor, LegacyKeyCodes.KEY_E, () -> toggle.clickItself(editor.context)).held(LegacyKeyCodes.KEY_LCONTROL).category(category);
        toggle.keys().register(detachScene, LegacyKeyCodes.KEY_D, () -> directorOptions.detachScene.clickItself(editor.context)).held(LegacyKeyCodes.KEY_LSHIFT).category(category).active(() -> !editor.flight.isFlightEnabled() && directorOptions.detachScene.isEnabled());
        toggle.keys().register(reloadScene, LegacyKeyCodes.KEY_R, () -> directorOptions.reloadScene.clickItself(editor.context)).held(LegacyKeyCodes.KEY_LSHIFT).category(category).active(() -> !editor.flight.isFlightEnabled());

        editorElement.setVisible(false);

        toggle.flex().relative(editor.timeline).set(0, 0, 20, 20).x(1F);
        open.flex().relative(editor.timeline).set(-20, 0, 20, 20);
        editor.timeline.flex().x(30).w(1, -60);

        editor.top.remove(editor.timeline);
        cameraEditorElements = new GuiElement(mc).noCulling();
        cameraEditorElements.add(drawable, editor.timeline, toggle, open, editorElement);

        editor.top.add(cameraEditorElements);
        refresh.accept(toggle);
    }

    public static void moveRecordPanelToEditor(GuiRecordingEditorPanel panel)
    {
        if (editorElement == null || cameraEditorElements == null)
        {
            return;
        }

        GuiCameraEditor editor = ClientProxy.getCameraEditor();

        panel.timeline.removeFromParent();
        panel.timeline.flex().relative(editor.viewport);
        panel.actionEditor.removeFromParent();
        panel.actionEditor.flex().relative(editor.viewport);
        panel.records.removeFromParent();
        panel.records.flex().relative(editor.viewport).h(1F, editorElement.isVisible() ? -80 : 0);

        cameraEditorElements.prepend(panel.records);
        editorElement.add(panel.timeline, panel.actionEditor);
    }

    public static void onScreenChange(Screen toOpen)
    {
        Minecraft mc = Minecraft.getInstance();

        if (!registered || mc == null || mc.player == null)
        {
            return;
        }

        Screen current = mc.screen;
        SceneLocation location = CameraHandler.get();
        boolean toOpenCamera = toOpen instanceof GuiCameraEditor;

        if (location != null)
        {
            int tick = ClientProxy.getCameraEditor().timeline.value;

            if (!(current instanceof GuiCameraEditor) && toOpenCamera)
            {
                /* Camera editor opens */
                CameraHandler.tick = tick;

                if (CameraHandler.reload.get())
                {
                    Dispatcher.sendToServer(new PacketScenePlay(location, PacketScenePlay.START, tick));
                }

                Dispatcher.sendToServer(new PacketRequestLength(location));
                Dispatcher.sendToServer(new PacketSceneRequestCast(location));
            }
        }

        if (toOpenCamera)
        {
            GuiDashboard.get();

            GuiRecordingEditorPanel panel = BlockbusterClient.panels == null ? null : BlockbusterClient.panels.recordingEditorPanel;

            if (panel == null)
            {
                return;
            }

            panel.open();
            panel.appear();

            moveRecordPanelToEditor(panel);

            panel.records.setVisible(false);
        }
        else if (location != null && current instanceof GuiCameraEditor)
        {
            GuiRecordingEditorPanel panel = BlockbusterClient.panels == null ? null : BlockbusterClient.panels.recordingEditorPanel;

            if (panel != null)
            {
                panel.saveAction();
            }

            if (!((GuiCameraEditor) current).getRunner().isRunning() && CameraHandler.stopScene.get())
            {
                Dispatcher.sendToServer(new PacketScenePlay(location, PacketScenePlay.STOP, 0));
            }
        }
    }
}
