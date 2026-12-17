package mchorse.aperture.client.gui;

import mchorse.aperture.Aperture;
import mchorse.aperture.ClientProxy;
import mchorse.aperture.camera.CameraExporter;
import mchorse.aperture.camera.CameraProfile;
import mchorse.aperture.camera.fixtures.AbstractFixture;
import mchorse.aperture.camera.minema.MinemaIntegration;
import mchorse.aperture.camera.minema.RecordingFilename;
import mchorse.aperture.camera.minema.RecordingLifecycle;
import mchorse.aperture.camera.minema.RecordingRange;
import mchorse.aperture.client.gui.panels.modifiers.GuiLookModifierPanel;
import mchorse.aperture.client.gui.utils.GuiTextHelpElement;
import mchorse.aperture.events.CameraEditorEvent;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiCirculateElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiContextMenu;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.modals.GuiMessageModal;
import mchorse.mclib.client.gui.framework.elements.modals.GuiModal;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDrawable;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.function.Consumer;

public class GuiMinemaPanel extends GuiElement
{
    public GuiCameraEditor editor;

    public GuiElement fields;
    public GuiTextElement name;
    public GuiCirculateElement mode;
    public GuiTrackpadElement left;
    public GuiTrackpadElement right;
    public GuiButtonElement setLeft;
    public GuiButtonElement setRight;
    public GuiButtonElement movies;
    public GuiToggleElement trackingButton;
    public GuiElement trackingElementsWrapper;
    public GuiElement trackingElements;
    public GuiToggleElement originButton;
    public GuiElement originElementsWrapper;
    public GuiLabel originTitle;
    public GuiRelativeOriginTransformation originRow;
    public GuiElement originElements;
    public GuiElement selectorElement;
    public GuiTextHelpElement selector;
    public GuiButtonElement record;

    public static final CameraExporter trackingExporter = new CameraExporter();

    /** wrapper for custom recording mode elements */
    private GuiElement customWrapper;
    /** row for trackpads for start and end */
    private GuiElement leftRight;
    /** row for set start and end buttons */
    private GuiElement setLeftRight;

    private RecordingMode recordingMode = RecordingMode.FULL;

    private long lastUpdate;
    private String lastName;

    private final RecordingLifecycle lifecycle;

    public GuiMinemaPanel(Minecraft mc, GuiCameraEditor editor)
    {
        super(mc);

        this.editor = editor;
        this.lifecycle = new RecordingLifecycle(new PanelRecorder(), new PanelHost());

        this.fields = new GuiElement(mc);
        this.name = new GuiTextElement(mc, (Consumer<String>) null).filename();
        this.name.tooltip(IKey.lang("aperture.gui.minema.output"));
        this.mode = new GuiCirculateElement(mc, (b) ->
        {
            this.switchMode(b);
            this.updateButtons();
        });

        for (RecordingMode mode : RecordingMode.values())
        {
            this.mode.addLabel(IKey.lang("aperture.gui.minema.modes." + mode.id));
        }

        this.mode.tooltip(IKey.lang("aperture.gui.minema.modes.tooltip"));

        this.left = new GuiTrackpadElement(mc, (Consumer<Double>) null);
        this.left.limit(0).integer();
        this.left.setValue(0);
        this.right = new GuiTrackpadElement(mc, (Consumer<Double>) null);
        this.right.limit(0).integer();
        this.right.setValue(0);
        this.setLeft = new GuiButtonElement(mc, IKey.lang("aperture.gui.minema.set_start"), this::calculateLeft);
        this.setLeft.tooltip(IKey.lang("aperture.gui.minema.set_start_tooltip"));
        this.setRight = new GuiButtonElement(mc, IKey.lang("aperture.gui.minema.set_duration"), this::calculateRight);
        this.setRight.tooltip(IKey.lang("aperture.gui.minema.set_duration_tooltip"));
        this.record = new GuiButtonElement(mc, IKey.lang("aperture.gui.minema.record"), this::startRecording);
        this.movies = new GuiButtonElement(mc, IKey.lang("minema.gui.movies_folder"), this::openMovies);

        this.trackingButton = new GuiToggleElement(mc, IKey.lang("aperture.gui.minema.tracking_button"), (b) ->
        {
            this.updateButtons();
        });
        this.trackingButton.tooltip(IKey.lang("aperture.gui.minema.tracking_tooltip"));

        this.originButton = new GuiToggleElement(mc, IKey.lang("aperture.gui.minema.tracking_origin_title"), (b) ->
        {
            trackingExporter.setRelativeOrigin(b.isToggled());

            if (b.isToggled())
            {
                trackingExporter.setOriginX(this.originRow.originX.value);
                trackingExporter.setOriginY(this.originRow.originY.value);
                trackingExporter.setOriginZ(this.originRow.originZ.value);
            }
        });
        this.originButton.tooltip(IKey.lang("aperture.gui.minema.tracking_origin_title_tooltip"));

        this.trackingElementsWrapper = new GuiElement(mc);
        this.trackingElementsWrapper.flex().column(4).stretch().vertical().height(3);

        this.trackingElements = new GuiElement(mc);
        this.trackingElements.flex().column(4).stretch().vertical().height(3);
        this.trackingElements.marginTop(10).marginBottom(10);

        this.originElementsWrapper = new GuiElement(mc);
        this.originElementsWrapper.flex().column(4).stretch().vertical().height(3);

        this.originElements = new GuiElement(mc);
        this.originElements.flex().column(4).stretch().vertical().height(3);
        this.originElements.marginTop(7).marginBottom(7);

        this.originRow = new GuiRelativeOriginTransformation(mc);

        this.selectorElement = new GuiElement(mc);
        this.selectorElement.flex().column(4).stretch().vertical().height(1);

        this.originTitle = Elements.label(IKey.lang("aperture.gui.minema.tracking_origin_title"), 20).anchor(0, 1F);
        this.originTitle.tooltip(IKey.lang("aperture.gui.minema.tracking_origin_title_tooltip"));

        this.selector = new GuiTextHelpElement(mc, 500, (str) ->
        {
            trackingExporter.setEntitiesSelector(str);
        });
        this.selector.link(GuiLookModifierPanel.TARGET_SELECTOR_HELP).tooltip(IKey.lang("aperture.gui.minema.tracking_entity_selector"));

        this.originElements.add(this.originButton, this.originRow);
        this.originElementsWrapper.add(this.originElements);

        this.selectorElement.add(this.selector);
        this.trackingElementsWrapper.add(this.originElementsWrapper, this.selectorElement);

        this.trackingElements.add(this.trackingButton);

        this.customWrapper = new GuiElement(mc);
        this.customWrapper.flex().column(4).stretch().vertical().height(2);

        this.leftRight = Elements.row(mc, 5, 0, 20, this.left, this.right);
        this.setLeftRight = Elements.row(mc, 5, 0, 20, this.setLeft, this.setRight);

        this.fields.flex().relative(this.flex()).w(1F).column(5).vertical().stretch().height(20).padding(10);
        this.flex().hTo(this.fields.flex(), 1F);

        this.fields.add(Elements.label(IKey.lang("aperture.gui.minema.title"), 12).background());
        this.fields.add(this.name, this.mode);
        this.fields.add(this.customWrapper, this.trackingElements, Elements.row(mc, 5, 0, 20, this.movies, this.record));

        this.add(this.fields);
        this.add(new GuiDrawable(this::drawGhostFilename));

        this.fields.setVisible(MinemaIntegration.isLoaded() && MinemaIntegration.isAvailable());
        this.switchMode(this.mode);
    }

    private void updateButtons()
    {
        this.trackingElementsWrapper.removeFromParent();
        this.leftRight.removeFromParent();
        this.setLeftRight.removeFromParent();

        if (this.trackingButton.isToggled())
        {
            this.trackingElements.add(this.trackingElementsWrapper);
        }

        if (this.recordingMode == RecordingMode.CUSTOM)
        {
            this.customWrapper.add(this.leftRight);
            this.customWrapper.add(this.setLeftRight);
        }

        this.getParent().resize();
    }

    public void setProfile(CameraProfile profile)
    {
        this.left.setValue(0);
        this.right.setValue(profile == null ? 30 : profile.getDuration());
    }

    private void switchMode(GuiCirculateElement b)
    {
        this.recordingMode = RecordingMode.values()[b.getValue()];
    }

    public boolean isRecording()
    {
        return this.lifecycle.isRecording();
    }

    private boolean isRunning()
    {
        return this.editor.getRunner().isRunning();
    }

    private String getFilename()
    {
        String explicit = this.name.field.getText();
        boolean defaultProfileName = Aperture.minemaDefaultProfileName.get();
        boolean fixtureMode = this.recordingMode == RecordingMode.FIXTURE;

        boolean fixturePresent = false;
        int fixtureIndex = -1;
        String profileFilename = null;

        if (defaultProfileName)
        {
            profileFilename = this.editor.getProfile().getDestination().getFilename();

            if (fixtureMode)
            {
                AbstractFixture fixture = this.editor.getFixture();

                if (fixture != null)
                {
                    fixturePresent = true;
                    fixtureIndex = this.editor.getProfile().fixtures.indexOf(fixture);
                }
            }
        }

        return RecordingFilename.get(explicit, defaultProfileName, profileFilename, fixtureMode, fixturePresent, fixtureIndex);
    }

    private void calculateLeft(GuiButtonElement button)
    {
        double[] result = RecordingRange.setStart(this.left.value, this.right.value, this.editor.timeline.value);

        this.left.setValue(result[0]);
        this.right.setValue(result[1]);
    }

    private void calculateRight(GuiButtonElement button)
    {
        this.right.setValue(RecordingRange.setDuration(this.left.value, this.editor.timeline.value));
    }

    private void openMovies(GuiButtonElement button)
    {
        MinemaIntegration.openMovies();
    }

    private void startRecording(GuiButtonElement button)
    {
        RecordingRange range;

        if (this.recordingMode == RecordingMode.FIXTURE && this.editor.panel.delegate != null)
        {
            AbstractFixture fixture = this.editor.panel.delegate.fixture;

            range = RecordingRange.fixture(this.editor.getProfile().calculateOffset(fixture), fixture.getDuration());
        }
        else if (this.recordingMode == RecordingMode.FULL)
        {
            range = RecordingRange.full(this.editor.getProfile().getDuration());
        }
        else
        {
            range = RecordingRange.custom((int) this.left.value, (int) this.right.value);
        }

        this.lifecycle.startRecording(range);
    }

    public void stop()
    {
        this.lifecycle.stop(false);
    }

    public void stop(boolean prematureStop)
    {
        this.lifecycle.stop(prematureStop);
    }

    public void minema(int ticks, float partialTicks)
    {
        boolean wasRecording = this.lifecycle.isRecording();

        this.lifecycle.minema(ticks);

        if (wasRecording && Aperture.debugTicks.get())
        {
            GuiDraw.drawStringWithShadow(this.font, String.valueOf(ticks + partialTicks), 0, 0, 0xffffff);
        }
    }

    private void drawGhostFilename(GuiContext context)
    {
        if (this.fields.isVisible() && !this.name.isFocused() && this.name.field.getText().isEmpty())
        {
            long current = System.currentTimeMillis();

            if (current > this.lastUpdate + 1000)
            {
                this.lastUpdate = current;
                this.lastName = RecordingFilename.timestamp(current);
            }

            String filename = Aperture.minemaDefaultProfileName.get() ? this.getFilename() : this.lastName;

            if (filename != null)
            {
                GuiDraw.drawStringWithShadow(this.font, filename, this.name.area.x + 5, this.name.area.my() - 4, 0x888888);
            }
        }
    }

    @Override
    public void draw(GuiContext context)
    {
        this.area.draw(0xaa000000);

        int x = this.area.x + 10;
        int y = this.area.my();

        if (!MinemaIntegration.isLoaded())
        {
            GuiDraw.drawMultiText(this.font, I18n.get("aperture.gui.minema.minema_not_installed"), x, y, 0xffffff, this.area.w - 20, 12, 0.5F, 0.5F);
        }
        else if (!MinemaIntegration.isAvailable())
        {
            GuiDraw.drawMultiText(this.font, I18n.get("aperture.gui.minema.minema_wrong_version"), x, y, 0xffffff, this.area.w - 20, 12, 0.5F, 0.5F);
        }

        super.draw(context);
    }

    public static enum RecordingMode
    {
        FULL("full"), FIXTURE("fixture"), CUSTOM("custom");

        public final String id;

        private RecordingMode(String id)
        {
            this.id = id;
        }
    }

    /** {@link MinemaIntegration} facade adapter for the lifecycle. */
    private class PanelRecorder implements RecordingLifecycle.Recorder
    {
        @Override
        public boolean isRecording()
        {
            return MinemaIntegration.isRecording();
        }

        @Override
        public void toggleRecording(boolean state) throws Exception
        {
            MinemaIntegration.toggleRecording(state);
        }

        @Override
        public void setName(String name)
        {
            MinemaIntegration.setName(name);
        }

        @Override
        public String getMessage(Exception e)
        {
            return MinemaIntegration.getMessage(e);
        }
    }

    /** Editor/runner callbacks for the lifecycle. */
    private class PanelHost implements RecordingLifecycle.Host
    {
        @Override
        public boolean isRunning()
        {
            return GuiMinemaPanel.this.isRunning();
        }

        @Override
        public void togglePlayback()
        {
            GuiMinemaPanel.this.editor.togglePlayback();
        }

        @Override
        public void setRootVisible(boolean visible)
        {
            GuiMinemaPanel.this.editor.root.setVisible(visible);
        }

        @Override
        public void postOperation(Runnable operation)
        {
            GuiMinemaPanel.this.editor.postOperation(operation);
        }

        @Override
        public void showErrorModal(String message)
        {
            GuiMinemaPanel panel = GuiMinemaPanel.this;

            GuiModal.addFullModal(panel, () -> new GuiMessageModal(panel.mc, IKey.str(message)));
        }

        @Override
        public void showPrematureStopModal()
        {
            GuiMinemaPanel panel = GuiMinemaPanel.this;

            GuiModal.addFullModal(panel, () -> new GuiMessageModal(panel.mc, IKey.lang("aperture.gui.minema.premature_stop")));
        }

        @Override
        public void rewind(int start)
        {
            GuiMinemaPanel panel = GuiMinemaPanel.this;

            ClientProxy.EVENT_BUS.post(new CameraEditorEvent.Rewind(panel.editor, start));
            panel.editor.timeline.setValueFromScrub(start);
            panel.editor.updatePlayer(start, 0);
        }

        @Override
        public String getFilename()
        {
            return GuiMinemaPanel.this.getFilename();
        }

        @Override
        public boolean trackingToggled()
        {
            return GuiMinemaPanel.this.trackingButton.isToggled();
        }

        @Override
        public void trackingStart()
        {
            trackingExporter.start(GuiMinemaPanel.this.editor.getRunner());
        }

        @Override
        public boolean trackingIsTracking()
        {
            return trackingExporter.isTracking();
        }

        @Override
        public void trackingExport(String jsonFilename)
        {
            trackingExporter.exportTrackingData(jsonFilename);
        }

        @Override
        public void trackingReset()
        {
            trackingExporter.reset();
        }
    }

    /* --------------------------------------------------------------------- */
    /* --------------------------------------------------------------------- */

    protected class GuiRelativeOriginTransformation extends GuiElement
    {
        public GuiTrackpadElement originX;
        public GuiTrackpadElement originY;
        public GuiTrackpadElement originZ;

        public GuiRelativeOriginTransformation(Minecraft mc)
        {
            super(mc);

            this.originX = new GuiTrackpadElement(mc, trackingExporter::setOriginX);
            this.originX.tooltip(IKey.lang("aperture.gui.minema.tracking_origin_x"));

            this.originY = new GuiTrackpadElement(mc, trackingExporter::setOriginY);
            this.originY.tooltip(IKey.lang("aperture.gui.minema.tracking_origin_y"));

            this.originZ = new GuiTrackpadElement(mc, trackingExporter::setOriginZ);
            this.originZ.tooltip(IKey.lang("aperture.gui.minema.tracking_origin_z"));

            this.add(this.originX, this.originY, this.originZ);
            this.flex().column(4).vertical().stretch();
        }

        @Override
        public GuiContextMenu createContextMenu(GuiContext context)
        {
            GuiSimpleContextMenu menu = new GuiSimpleContextMenu(context.mc);

            ListTag transforms = parseOrigin(GuiUtils.getClipboardString());

            menu.action(Icons.COPY, IKey.lang("mclib.gui.transforms.context.copy"), this::copyTransformations);

            if (transforms != null)
            {
                final ListTag innerList = transforms;

                menu.action(Icons.PASTE, IKey.lang("mclib.gui.transforms.context.paste"), () ->
                {
                    this.pasteTransformations(innerList);
                });
            }

            menu.action(Icons.REFRESH, IKey.lang("aperture.gui.minema.tracking_origin_generate"), this::setRelativeOriginCoordinates);
            menu.action(Icons.CLOSE, IKey.lang("mclib.gui.transforms.context.reset"), this::resetTransformations);

            return menu;
        }

        private void resetTransformations()
        {
            this.originX.setValue(0);
            this.originY.setValue(0);
            this.originZ.setValue(0);
        }

        private void setRelativeOriginCoordinates()
        {
            this.originX.setValue(roundOrigin(GuiMinemaPanel.this.editor.position.point.x));
            this.originY.setValue(roundOrigin(GuiMinemaPanel.this.editor.position.point.y));
            this.originZ.setValue(roundOrigin(GuiMinemaPanel.this.editor.position.point.z));
        }

        private void copyTransformations()
        {
            GuiUtils.setClipboardString(copyOrigin(this.originX.value, this.originY.value, this.originZ.value));
        }

        private void pasteTransformations(ListTag list)
        {
            this.originX.setValue(list.getDouble(0));
            this.originY.setValue(list.getDouble(1));
            this.originZ.setValue(list.getDouble(2));
        }
    }

    static ListTag parseOrigin(String clipboard)
    {
        try
        {
            CompoundTag tag = NBTUtils.parseSnbtCompound("{Transforms:" + clipboard + "}");

            if (tag == null)
            {
                return null;
            }

            ListTag list = tag.getList("Transforms", Tag.TAG_DOUBLE);

            if (list.size() >= 3)
            {
                return list;
            }
        }
        catch (Exception e)
        {}

        return null;
    }

    static String copyOrigin(double x, double y, double z)
    {
        ListTag list = new ListTag();

        list.add(DoubleTag.valueOf(x));
        list.add(DoubleTag.valueOf(y));
        list.add(DoubleTag.valueOf(z));

        return list.toString();
    }

    static double roundOrigin(double value)
    {
        DecimalFormat df = new DecimalFormat("#.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

        df.setRoundingMode(RoundingMode.HALF_UP);

        return Double.parseDouble(df.format(value));
    }
}
