package mchorse.blockbuster_pack.morphs;

public interface ISnowstormClient
{
    void setScheme(SnowstormMorph morph, String key);

    void replaceVariable(SnowstormMorph morph, String name, String expression);

    void update(SnowstormMorph morph);

    void merge(SnowstormMorph morph, String incomingScheme);

    /** The emitter scheme identifier when present, else the morph name. */
    String getSubclassDisplayName(SnowstormMorph morph);
}
