package mchorse.blockbuster.client.gui.dashboard;

import mchorse.blockbuster.Blockbuster;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.IGuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.mclib.GuiAbstractDashboard;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.utils.ColorUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.util.List;

public class GuiFirstTime extends GuiElement
{
    public GuiButtonElement close;
    public GuiButtonElement tutorial;
    public GuiButtonElement youtube;
    public GuiButtonElement channel;
    public GuiButtonElement discord;
    public GuiButtonElement twitter;

    private IKey title;
    private List<String> welcome;
    private List<String> social;

    private final Overlay overlay;

    public static boolean shouldOpen()
    {
        return Blockbuster.generalFirstTime.get();
    }

    public static void addOverlay(GuiAbstractDashboard dashboard)
    {
        if (!GuiFirstTime.shouldOpen())
        {
            return;
        }

        boolean alreadyHas = false;

        for (IGuiElement element : dashboard.root.getChildren())
        {
            if (element instanceof GuiFirstTime.Overlay)
            {
                alreadyHas = true;

                break;
            }
        }

        if (!alreadyHas)
        {
            GuiFirstTime.Overlay overlay = new GuiFirstTime.Overlay(Minecraft.getInstance());

            overlay.flex().relative(dashboard.viewport).w(1, 0).h(1, 0);
            overlay.resize();
            dashboard.root.add(overlay);
        }
    }

    public GuiFirstTime(Minecraft mc, Overlay overlay)
    {
        super(mc);

        this.overlay = overlay;

        this.close = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.done"), (button) -> this.close());
        this.tutorial = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.main.tutorial"), (button) -> GuiUtils.openWebLink(Blockbuster.TUTORIAL_URL()));
        this.discord = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.main.discord"), (button) -> GuiUtils.openWebLink(Blockbuster.DISCORD_URL()));
        this.youtube = new GuiButtonElement(mc, IKey.str("YouTube"), (button) -> GuiUtils.openWebLink("https://www.youtube.com/c/McHorsesMods"));
        this.channel = new GuiButtonElement(mc, IKey.str(Blockbuster.langOrDefault("blockbuster.gui.first_time.channel", "")), (button) -> GuiUtils.openWebLink(Blockbuster.CHANNEL_URL()));
        this.twitter = new GuiButtonElement(mc, IKey.str("Twitter"), (button) -> GuiUtils.openWebLink(Blockbuster.TWITTER_URL()));

        this.tutorial.flex().set(10, 0, 0, 20).relative(this.area).w(0.5F, -12);
        this.youtube.flex().set(0, 0, 0, 20).relative(this.area).x(0.5F, 2).w(0.5F, -12);
        this.discord.flex().set(10, 0, 0, 20).relative(this.area).w(0.5F, -12).y(1, -55);
        this.twitter.flex().set(0, 0, 0, 20).relative(this.area).x(0.5F, 2).w(0.5F, -12).y(1, -55);
        this.close.flex().set(10, 0, 0, 20).relative(this.area).w(1, -20).y(1, -30);

        this.add(this.tutorial, this.discord, this.youtube, this.twitter, this.close);

        if (!this.channel.label.get().isEmpty())
        {
            this.tutorial.flex().set(10, 0, 0, 20).relative(this.area).w(0.33F, -10);
            this.channel.flex().set(0, 0, 0, 20).relative(this.area).x(0.5F, -30).w(60);
            this.youtube.flex().set(0, 0, 0, 20).relative(this.area).x(0.67F, 0).w(0.33F, -10);

            this.add(this.channel);
        }

        this.title = IKey.lang("blockbuster.gui.first_time.title");
        this.welcome = GuiDraw.listFormattedStringToWidth(IKey.lang("blockbuster.gui.first_time.welcome").get(), 180, (s) -> GuiDraw.textWidth(this.font, s));
        this.social = GuiDraw.listFormattedStringToWidth(IKey.lang("blockbuster.gui.first_time.social").get(), 180, (s) -> GuiDraw.textWidth(this.font, s));
    }

    private void close()
    {
        this.overlay.removeFromParent();

        /* Don't show anymore this modal */
        Blockbuster.generalFirstTime.set(false);
    }

    @Override
    public void draw(GuiContext context)
    {
        final int lineHeight = 11;

        this.area.draw(0xff000000);

        /* Draw extra text */
        String title = this.title.get();

        GuiGraphics drawContext = GuiDraw.getDrawContext();

        if (drawContext != null)
        {
            drawContext.pose().pushPose();
            drawContext.pose().translate(this.area.mx() - GuiDraw.textWidth(this.font, title), this.area.y + 10, 0);
            drawContext.pose().scale(2, 2, 2);

            GuiDraw.drawStringWithShadow(this.font, title, 0, 0, 0xffffff);

            drawContext.pose().popPose();
        }

        /* Draw welcome paragraph */
        int y = this.area.y + 35;

        for (String label : this.welcome)
        {
            GuiDraw.drawStringWithShadow(this.font, label, this.area.x + 10, y, 0xaaaaaa);
            y += lineHeight;
        }

        y += 5;

        /* Readjust buttons */
        this.tutorial.flex().y(y - this.area.y);
        this.tutorial.resize();
        this.channel.flex().y(y - this.area.y);
        this.channel.resize();
        this.youtube.flex().y(y - this.area.y);
        this.youtube.resize();

        /* Draw social paragraph */
        y = this.discord.area.y - 5 - this.social.size() * lineHeight;

        for (String label : this.social)
        {
            GuiDraw.drawStringWithShadow(this.font, label, this.area.x + 10, y, 0xaaaaaa);
            y += lineHeight;
        }

        super.draw(context);
    }

    public static class Overlay extends GuiElement
    {
        public Overlay(Minecraft mc)
        {
            super(mc);

            GuiFirstTime firstTime = new GuiFirstTime(mc, this);

            firstTime.flex().set(0, 0, 200, 250).relative(this.area).x(0.5F, -100).y(0.5F, -125);

            this.add(firstTime);
            this.hideTooltip();
        }

        @Override
        public boolean mouseClicked(GuiContext context)
        {
            return super.mouseClicked(context) || this.isEnabled();
        }

        @Override
        public void draw(GuiContext context)
        {
            this.area.draw(ColorUtils.HALF_BLACK);

            super.draw(context);
        }
    }
}
