package mchorse.blockbuster.dev;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MixinAudit
{
    private MixinAudit()
    {}

    public static boolean enabled()
    {
        return Boolean.getBoolean("blockbuster.mixinAudit");
    }

    public static void run()
    {
        ClassLoader loader = MixinAudit.class.getClassLoader();
        List<String> failures = new ArrayList<>();
        int total = 0;

        for (String config : new String[] {"blockbuster.mixins.json", "blockbuster.client.mixins.json", "metamorph.mixins.json", "metamorph.client.mixins.json", "blockbuster.iris.mixins.json"})
        {
            if (config.contains("iris") && loader.getResource("net/irisshaders/iris/Iris.class") == null)
            {
                System.out.println("MIXIN-AUDIT skipping " + config + " (Iris not installed)");

                continue;
            }

            for (String target : targetsOf(loader, config))
            {
                total++;

                try
                {
                    Class.forName(target, false, loader);
                }
                catch (Throwable t)
                {
                    Throwable root = t;

                    while (root.getCause() != null && root.getCause() != root)
                    {
                        root = root.getCause();
                    }

                    String message = String.valueOf(root.getMessage()).replace('\n', ' ');

                    failures.add(config + " -> " + target + ": " + message.substring(0, Math.min(500, message.length())));
                }
            }
        }

        for (String name : loader.getResource("net/irisshaders/iris/Iris.class") == null ? new String[0] : new String[] {"net.irisshaders.iris.Iris", "net.irisshaders.iris.shaderpack.properties.PackDirectives", "net.irisshaders.iris.gl.program.ProgramUniforms", "net.irisshaders.iris.shaderpack.preprocessor.JcppProcessor", "net.irisshaders.iris.shaderpack.option.ShaderPackOptions", "net.irisshaders.iris.uniforms.custom.CustomUniforms$Builder"})
        {
            try
            {
                Class<?> c = Class.forName(name, false, loader);
                int n = 0;

                for (java.lang.reflect.Method m : c.getDeclaredMethods())
                {
                    if (m.getName().contains("blockbuster$")) n++;
                }

                System.out.println("MIXIN-AUDIT iris " + name + " blockbusterHandlers=" + n);
            }
            catch (Throwable t)
            {
                System.out.println("MIXIN-AUDIT iris " + name + " absent: " + t);
            }
        }

        System.out.println("MIXIN-AUDIT targets=" + total + " failures=" + failures.size());
        failures.forEach(f -> System.out.println("MIXIN-AUDIT FAIL " + f));
        System.out.println("MIXIN-AUDIT DONE");

        if (Boolean.getBoolean("blockbuster.mixinAudit.exit"))
        {
            System.out.flush();
            Runtime.getRuntime().halt(0);
        }
    }

    private static Set<String> targetsOf(ClassLoader loader, String config)
    {
        Set<String> out = new TreeSet<>();
        String pkg = "";

        try (InputStream in = loader.getResourceAsStream(config))
        {
            if (in == null)
            {
                return out;
            }

            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            Matcher pm = Pattern.compile("\"package\"\\s*:\\s*\"([^\"]+)\"").matcher(json);

            if (pm.find())
            {
                pkg = pm.group(1);
            }

            Matcher m = Pattern.compile("\"([A-Za-z0-9_.]+)\"").matcher(json);

            while (m.find())
            {
                String res = (pkg.endsWith(".") ? pkg.substring(0, pkg.length() - 1) : pkg).replace('.', '/') + "/" + m.group(1).replace('.', '/') + ".class";

                try (InputStream cin = loader.getResourceAsStream(res))
                {
                    if (cin == null)
                    {
                        continue;
                    }

                    String text = new String(cin.readAllBytes(), StandardCharsets.ISO_8859_1);
                    Matcher d = Pattern.compile("Lnet/minecraft/[A-Za-z0-9_/$]+;").matcher(text);

                    while (d.find())
                    {
                        String g = d.group();
                        out.add(g.substring(1, g.length() - 1).replace('/', '.'));
                    }

                    Matcher iris = Pattern.compile("net\\.irisshaders\\.[A-Za-z0-9_.$]+").matcher(text);

                    while (iris.find())
                    {
                        out.add(iris.group());
                    }
                }
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return out;
    }
}
