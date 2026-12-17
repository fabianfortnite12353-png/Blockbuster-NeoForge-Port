package mchorse.mclib.events;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class RemoveDashboardPanels
{
    public static final List<Consumer<RemoveDashboardPanels>> CALLBACKS = new ArrayList<Consumer<RemoveDashboardPanels>>();

    public RemoveDashboardPanels()
    {}

    public static void post(RemoveDashboardPanels event)
    {
        for (Consumer<RemoveDashboardPanels> callback : CALLBACKS)
        {
            callback.accept(event);
        }
    }
}
