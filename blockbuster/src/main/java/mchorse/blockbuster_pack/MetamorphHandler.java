package mchorse.blockbuster_pack;

import mchorse.metamorph.api.MetamorphEvents;
import mchorse.metamorph.api.events.RegisterBlacklistEvent;

public class MetamorphHandler
{
    /**
     * Subscribe this handler's callback to the blacklist-collection event.
     */
    public void register()
    {
        MetamorphEvents.REGISTER_BLACKLIST.register(this::onBlacklistReload);
    }

    public void onBlacklistReload(RegisterBlacklistEvent event)
    {
        event.blacklist.add("blockbuster:actor");
    }
}
