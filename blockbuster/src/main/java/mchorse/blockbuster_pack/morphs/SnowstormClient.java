package mchorse.blockbuster_pack.morphs;

import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.client.particles.BedrockLibrary;
import mchorse.blockbuster.client.particles.BedrockScheme;
import mchorse.blockbuster.client.particles.emitter.BedrockEmitter;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class SnowstormClient implements ISnowstormClient
{
    public static void install()
    {
        SnowstormMorph.CLIENT = new SnowstormClient();
    }

    /** Per-morph client state (opaque to the {@code src/main} morph). */
    public static class State
    {
        public BedrockEmitter emitter;
        public List<BedrockEmitter> lastEmitters = new ArrayList<BedrockEmitter>();
        public long lastUpdate;
        public int lastAge = 0;
    }

    public State state(SnowstormMorph morph)
    {
        if (!(morph.emitters instanceof State))
        {
            morph.emitters = new State();
        }

        return (State) morph.emitters;
    }

    public static BedrockEmitter getEmitter(SnowstormMorph morph)
    {
        SnowstormClient client = (SnowstormClient) SnowstormMorph.CLIENT;

        return client == null ? null : client.emitter(morph);
    }

    public BedrockEmitter emitter(SnowstormMorph morph)
    {
        State state = this.state(morph);

        if (state.emitter == null)
        {
            this.setClientScheme(morph, state, morph.scheme);
        }

        return state.emitter;
    }

    public void setClientScheme(SnowstormMorph morph, State state, String key)
    {
        if (state.emitter != null)
        {
            state.emitter.running = false;
            state.lastEmitters.add(state.emitter);
        }

        state.emitter = new BedrockEmitter();
        state.emitter.setScheme(this.getScheme(key), morph.variables);
    }

    public BedrockScheme getScheme(String key)
    {
        if (ClientProxy.particles == null)
        {
            return null;
        }

        return ClientProxy.particles.presets.get(key);
    }

    @Override
    public void setScheme(SnowstormMorph morph, String key)
    {
        State state = this.state(morph);

        if (state.emitter != null)
        {
            this.setClientScheme(morph, state, key);
        }
    }

    @Override
    public void replaceVariable(SnowstormMorph morph, String name, String expression)
    {
        this.emitter(morph).parseVariable(name, expression);
    }

    @Override
    public void merge(SnowstormMorph morph, String incomingScheme)
    {
        State state = this.state(morph);

        if (state.emitter != null)
        {
            if (!morph.scheme.equals(incomingScheme))
            {
                morph.setScheme(incomingScheme);
            }
            else
            {
                state.emitter.parseVariables(morph.variables);
            }
        }
    }

    @Override
    public String getSubclassDisplayName(SnowstormMorph morph)
    {
        BedrockEmitter emitter = this.emitter(morph);

        return emitter.scheme != null ? emitter.scheme.identifier : morph.name;
    }

    @Override
    public void update(SnowstormMorph morph)
    {
        State state = this.state(morph);

        this.emitter(morph).sanityTicks = 0;

        for (BedrockEmitter emitter : state.lastEmitters)
        {
            emitter.sanityTicks = 0;
        }
    }

    public void reloadIfStale(SnowstormMorph morph, State state)
    {
        if (state.emitter != null && state.emitter.scheme != null && state.lastUpdate < BedrockLibrary.lastUpdate)
        {
            state.lastUpdate = BedrockLibrary.lastUpdate;

            if (state.emitter.scheme != this.getScheme(morph.scheme))
            {
                this.setClientScheme(morph, state, morph.scheme);
            }
        }
    }

    public void mirrorLastEmitters(State state, BedrockEmitter emitter)
    {
        Iterator<BedrockEmitter> it = state.lastEmitters.iterator();

        while (it.hasNext())
        {
            BedrockEmitter last = it.next();

            if (!last.added)
            {
                it.remove();

                continue;
            }

            last.lastGlobal.set(emitter.lastGlobal);
            last.rotation.set(emitter.rotation);
        }
    }
}
