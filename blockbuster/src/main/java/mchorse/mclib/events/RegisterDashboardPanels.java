package mchorse.mclib.events;

import mchorse.mclib.client.gui.mclib.GuiAbstractDashboard;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class RegisterDashboardPanels
{
    public static final List<Consumer<RegisterDashboardPanels>> CALLBACKS = new ArrayList<Consumer<RegisterDashboardPanels>>();

    public final GuiAbstractDashboard dashboard;

    public RegisterDashboardPanels(GuiAbstractDashboard dashboard)
    {
        this.dashboard = dashboard;
    }

    public static void post(RegisterDashboardPanels event)
    {
        for (Consumer<RegisterDashboardPanels> callback : CALLBACKS)
        {
            callback.accept(event);
        }
    }
}
