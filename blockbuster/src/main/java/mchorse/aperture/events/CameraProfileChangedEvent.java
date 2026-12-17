package mchorse.aperture.events;

import mchorse.aperture.camera.CameraProfile;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class CameraProfileChangedEvent
{
    public static final List<Consumer<CameraProfileChangedEvent>> LISTENERS = new CopyOnWriteArrayList<Consumer<CameraProfileChangedEvent>>();

    public CameraProfile profile;

    public CameraProfileChangedEvent(CameraProfile profile)
    {
        this.profile = profile;
    }

    public static void post(CameraProfileChangedEvent event)
    {
        for (Consumer<CameraProfileChangedEvent> listener : LISTENERS)
        {
            listener.accept(event);
        }
    }
}
