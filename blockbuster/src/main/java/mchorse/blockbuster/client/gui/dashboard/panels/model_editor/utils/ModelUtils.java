package mchorse.blockbuster.client.gui.dashboard.panels.model_editor.utils;

import java.io.StringWriter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonWriter;

import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.api.ModelLimb;
import mchorse.blockbuster.api.ModelPose;
import mchorse.blockbuster.api.json.ModelAdapter;
import mchorse.blockbuster.api.json.ModelLimbAdapter;
import mchorse.blockbuster.api.json.ModelPoseAdapter;

public class ModelUtils
{
    public static String toJson(Model model)
    {
        GsonBuilder builder = new GsonBuilder().setPrettyPrinting();

        builder.registerTypeAdapter(Model.class, new ModelAdapter());
        builder.registerTypeAdapter(ModelLimb.class, new ModelLimbAdapter());
        builder.registerTypeAdapter(ModelPose.class, new ModelPoseAdapter());
        builder.excludeFieldsWithoutExposeAnnotation();

        Gson gson = builder.create();
        StringWriter writer = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(writer);

        jsonWriter.setIndent("    ");
        gson.toJson(model, Model.class, jsonWriter);

        String output = writer.toString();

        /* Prettify arrays */
        output = output.replaceAll("\\n\\s+(?=-?\\d|\\])", " ");

        return output;
    }
}
