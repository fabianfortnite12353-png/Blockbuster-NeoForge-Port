package mchorse.mclib.config.json;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mchorse.mclib.McLib;
import mchorse.mclib.config.Config;
import mchorse.mclib.config.values.Value;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;

public class ConfigParser
{
    public static JsonObject toJson(Config config)
    {
        JsonObject object = new JsonObject();

        for (Map.Entry<String, Value> entry : config.values.entrySet())
        {
            object.add(entry.getKey(), entry.getValue().toJSON());
        }

        return object;
    }

    public static boolean fromJson(Config config, File file)
    {
        if (!file.exists())
        {
            config.unreadable = false;
            config.save(file);

            return false;
        }

        try
        {
            JsonObject object = (JsonObject) JsonParser.parseString(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));

            for (Map.Entry<String, Value> entry : config.values.entrySet())
            {
                JsonObject category = object.getAsJsonObject(entry.getKey());

                if (category == null)
                {
                    continue;
                }

                entry.getValue().fromJSON(category);
            }

            config.unreadable = false;

            return true;
        }
        catch (Exception e)
        {
            config.unreadable = true;

            McLib.LOGGER.error("Could not parse config '" + config.id + "' at '" + file
                + "'. Its settings are at defaults in memory and saving is disabled until it is fixed.", e);
        }

        return false;
    }
}
