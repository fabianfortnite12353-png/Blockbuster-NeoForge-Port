package mchorse.blockbuster.client.gui.dashboard;

import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.mclib.GuiDashboard;
import mchorse.mclib.client.gui.mclib.GuiDashboardPanel;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.Minecraft;

public class GuiBlockbusterPanel extends GuiDashboardPanel<GuiDashboard>
{
    public GuiBlockbusterPanel(Minecraft mc, GuiDashboard dashboard)
    {
        super(mc, dashboard);
    }

    @Override
    public void appear()
    {
        GuiFirstTime.addOverlay(this.dashboard);
    }

    protected void drawStubPlaceholder(GuiContext context, IKey title, String phase)
    {
        int cx = this.area.mx();
        int cy = this.area.my();

        GuiDraw.drawCenteredString(this.font, title.get(), cx, cy - 8, 0xffffffff);
        GuiDraw.drawCenteredString(this.font, phase, cx, cy + 4, 0xffaaaaaa);

        super.draw(context);
    }
}
