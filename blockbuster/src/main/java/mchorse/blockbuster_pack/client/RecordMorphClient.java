package mchorse.blockbuster_pack.client;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.network.client.recording.ClientHandlerFramesLoad;
import mchorse.blockbuster_pack.morphs.RecordMorph;

public class RecordMorphClient
{
    private RecordMorphClient()
    {}

    public static void install()
    {
        RecordMorph.recordSource = ClientProxy.manager::getClient;
        RecordMorph.recordRequester = ClientHandlerFramesLoad::requestRecording;
    }

    /** Whether both seams are assigned. */
    public static boolean isInstalled()
    {
        return RecordMorph.recordSource != null && RecordMorph.recordRequester != null;
    }
}
