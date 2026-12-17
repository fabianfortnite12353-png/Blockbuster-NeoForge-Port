package mchorse.blockbuster.client.gui.dashboard.panels.model_editor.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import mchorse.blockbuster.api.Model;
import mchorse.mclib.utils.AtomicWrite;

public final class ModelEditorSaver
{
    private ModelEditorSaver()
    {}

    public static boolean saveModel(String name, Model model, Path modelsDir)
    {
        if (name == null || name.isEmpty())
        {
            return false;
        }

        try
        {
            Path folder = modelsDir.resolve(name);

            Files.createDirectories(folder);

            AtomicWrite.writeString(folder.resolve("model.json"), ModelUtils.toJson(model));

            return true;
        }
        catch (IOException e)
        {
            e.printStackTrace();

            return false;
        }
    }
}
