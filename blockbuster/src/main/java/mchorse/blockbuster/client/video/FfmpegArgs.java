package mchorse.blockbuster.client.video;

import java.util.ArrayList;
import java.util.List;

public final class FfmpegArgs
{
    private FfmpegArgs()
    {}

    public static List<String> build(String binary, String template, VideoParams params,
        String name, String audioTrack)
    {
        List<String> args = new ArrayList<>();

        args.add(binary);

        String width = String.valueOf(params.width());
        String height = String.valueOf(params.height());
        String fps = String.valueOf(params.captureFrameRate());
        String filters = params.filters();

        for (String token : template.split(" "))
        {
            if (token.isEmpty())
            {
                continue;
            }

            token = token.replace("%WIDTH%", width);
            token = token.replace("%HEIGHT%", height);
            token = token.replace("%FPS%", fps);
            token = token.replace("%FILTERS%", filters);
            token = token.replace("%NAME%", name);

            if (audioTrack != null)
            {
                token = token.replace("%AUDIO_TRACK%", audioTrack);
            }

            args.add(token);
        }

        return args;
    }
}
