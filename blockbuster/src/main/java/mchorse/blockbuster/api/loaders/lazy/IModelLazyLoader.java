package mchorse.blockbuster.api.loaders.lazy;

import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.api.formats.IMeshes;

import java.io.File;
import java.util.Map;

public interface IModelLazyLoader
{
    public long getLastTime();

    public void setLastTime(long time);

    public boolean stillExists();

    public boolean hasChanged();

    public boolean copyFiles(File folder);

    public Model loadModel(String key) throws Exception;

    default Map<String, IMeshes> getMeshes(String key, Model model) throws Exception
    {
        return null;
    }
}
