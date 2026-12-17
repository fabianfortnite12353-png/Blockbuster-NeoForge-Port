package mchorse.blockbuster.api;

public interface IModelMorphSection
{
    void add(String key, Model model, boolean client);

    void remove(String key);
}
