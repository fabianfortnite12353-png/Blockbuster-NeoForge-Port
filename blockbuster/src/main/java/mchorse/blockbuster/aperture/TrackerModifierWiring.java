package mchorse.blockbuster.aperture;

import mchorse.aperture.CommonProxy;
import mchorse.aperture.camera.ModifierRegistry;
import mchorse.blockbuster.aperture.camera.modifiers.TrackerModifier;

public final class TrackerModifierWiring
{
    public static final byte TRACKER_ID = 10;

    public static final String TRACKER_NAME = "tracker";

    private TrackerModifierWiring()
    {}

    /** Register the tracker modifier. Idempotent (the registry ignores dupes). */
    public static synchronized void install()
    {
        CommonProxy.preLoad();

        ModifierRegistry.register(TRACKER_NAME, TrackerModifier.class);

        Byte id = ModifierRegistry.CLASS_TO_ID.get(TrackerModifier.class);

        if (id == null || id.byteValue() != TRACKER_ID)
        {
            throw new IllegalStateException("Aperture modifier registration order is broken: tracker == " + id + ", expected " + TRACKER_ID);
        }
    }
}
