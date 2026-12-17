package mchorse.blockbuster.api.loaders;

import mchorse.blockbuster.api.loaders.lazy.IModelLazyLoader;

import java.io.File;

public interface IModelLoader
{
    public IModelLazyLoader load(File folder);
}
