package mchorse.blockbuster.client.gui;

import mchorse.aperture.camera.minema.MinemaIntegration;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.video.MinemaBackend;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDrawable;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.mclib.GuiDashboard;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.LegacyKeyCodes;
import mchorse.mclib.client.gui.utils.ScreenOpener;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import java.io.File;
import java.nio.file.Files;

public class GuiCaptureConfiguration extends GuiBase
{
    public GuiTextElement name;
    public GuiTrackpadElement videoWidth;
    public GuiTrackpadElement videoHeight;
    public GuiTrackpadElement frameRate;
    public GuiButtonElement movies;
    public GuiButtonElement settings;
    public GuiButtonElement record;

    private GuiLabel fileExistsLabel;
    private boolean movieExists;

    public GuiCaptureConfiguration(Minecraft mc)
    {
        /* Dimmed full-screen backdrop (vanilla drawDefaultBackground stand-in). */
        this.root.add(new GuiDrawable((ctx) ->
            GuiDraw.drawRect(0, 0, this.width, this.height, 0xC0101010)));

        this.name = new GuiTextElement(mc, 128, (s) -> this.updateMoviesExist());
        this.name.filename();
        this.name.flex().h(20);

        this.fileExistsLabel = Elements.label(IKey.lang("minema.gui.file_exists")).color(0xff3355);
        this.fileExistsLabel.flex().h(12);
        this.fileExistsLabel.setVisible(false);

        this.videoWidth = new GuiTrackpadElement(mc, Blockbuster.videoWidth);
        this.videoWidth.increment(1).values(10, 1, 100);
        this.videoWidth.flex().h(20);

        this.videoHeight = new GuiTrackpadElement(mc, Blockbuster.videoHeight);
        this.videoHeight.increment(1).values(10, 1, 100);
        this.videoHeight.flex().h(20);

        this.frameRate = new GuiTrackpadElement(mc, Blockbuster.videoFrameRate);
        this.frameRate.increment(1).values(1, 1, 10);
        this.frameRate.flex().h(20);

        GuiElement sizeRow = Elements.row(mc, 10,
            Elements.column(mc, 2,
                Elements.label(IKey.lang("minema.gui.width")).marginBottom(2),
                this.videoWidth),
            Elements.column(mc, 2,
                Elements.label(IKey.lang("minema.gui.height")).marginBottom(2),
                this.videoHeight));

        GuiElement form = Elements.column(mc, 5,
            Elements.label(IKey.lang("minema.gui.title")).anchor(0.5F, 0.5F).marginBottom(12),
            Elements.label(IKey.lang("minema.gui.name")).marginBottom(2),
            this.name,
            this.fileExistsLabel,
            sizeRow.marginTop(8),
            Elements.label(IKey.lang("minema.gui.fps")).marginTop(8).marginBottom(2),
            this.frameRate);

        form.flex().relative(this.viewport).x(0.5F).y(24).w(300).anchorX(0.5F);

        this.movies = new GuiButtonElement(mc, IKey.lang("minema.gui.movies_folder"), (b) ->
            MinemaIntegration.openMovies());
        this.movies.flex().h(20);

        this.settings = new GuiButtonElement(mc, IKey.lang("minema.gui.settings"), (b) ->
            this.openSettings());
        this.settings.flex().h(20);

        this.record = new GuiButtonElement(mc, IKey.lang("minema.gui.record"), (b) ->
            this.startRecording());
        this.record.flex().h(20);

        GuiElement buttons = Elements.row(mc, 10, this.movies, this.settings, this.record);

        buttons.flex().relative(this.viewport).x(0.5F).y(1F, -30).w(300).h(20).anchorX(0.5F);

        this.root.add(form, buttons);

        this.root.keys().register(IKey.lang("minema.gui.record"), LegacyKeyCodes.KEY_RETURN, this::startRecording)
            .category(IKey.lang("minema.gui.title"));

        this.updateMoviesExist();
    }

    public void saveConfigValues()
    {
        Blockbuster.videoWidth.set((int) Math.round(this.videoWidth.value));
        Blockbuster.videoHeight.set((int) Math.round(this.videoHeight.value));
        Blockbuster.videoFrameRate.set((int) Math.round(this.frameRate.value));

        if (Blockbuster.videoWidth.getConfig() != null)
        {
            Blockbuster.videoWidth.getConfig().save();
        }
    }

    private void openSettings()
    {
        this.saveConfigValues();

        GuiDashboard dashboard = GuiDashboard.get();

        dashboard.panels.setPanel(dashboard.config);
        dashboard.config.selectConfig(Blockbuster.MOD_ID);

        ScreenOpener.open(dashboard);
    }

    private void startRecording()
    {
        if (this.movieExists)
        {
            return;
        }

        this.saveConfigValues();

        String filename = this.name.field.getText() == null ? "" : this.name.field.getText().trim();

        MinemaIntegration.setName(filename);

        try
        {
            MinemaIntegration.toggleRecording(true);
        }
        catch (Exception e)
        {
            /* Leave the screen open so the user can fix the name / settings. */
            return;
        }

        if (MinemaIntegration.isRecording())
        {
            Minecraft mc = this.context.mc;

            if (mc != null)
            {
                mc.getSoundManager().play(SimpleSoundInstance.forUI(
                    SoundEvents.CHICKEN_EGG, 1.0F));
            }

            this.closeScreen();
        }
    }

    private void updateMoviesExist()
    {
        String filename = this.name.field.getText() == null ? "" : this.name.field.getText().trim();
        File folder = MinemaBackend.moviesDir();

        this.movieExists = !filename.isEmpty()
            && (Files.exists(folder.toPath().resolve(filename))
            || Files.exists(folder.toPath().resolve(filename + ".mp4"))
            || Files.exists(folder.toPath().resolve(filename + ".mov")));

        this.fileExistsLabel.setVisible(this.movieExists);
        this.record.setEnabled(!this.movieExists);
    }

    @Override
    protected void closeScreen()
    {
        this.saveConfigValues();
        super.closeScreen();
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }
}
