import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

interface Plugin {
    void execute();
}

class PluginManager {
    private List<Plugin> plugins = new ArrayList<>();

    public void loadPlugins(String pluginDirectory) {
        File directory = new File(pluginDirectory);
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".jar"));

        if (files != null) {
            for (File file : files) {
                try {
                    URL[] urls = { file.toURI().toURL() };
                    URLClassLoader classLoader = new URLClassLoader(urls);
                    ServiceLoader<Plugin> serviceLoader = ServiceLoader.load(Plugin.class, classLoader);

                    for (Plugin plugin : serviceLoader) {
                        plugins.add(plugin);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void executePlugins() {
        for (Plugin plugin : plugins) {
            plugin.execute();
        }
    }
}

public class Main {
    public static void main(String[] args) {
        PluginManager pluginManager = new PluginManager();
        pluginManager.loadPlugins("plugins");
        pluginManager.executePlugins();
    }
}
public class MyPlugin implements Plugin {
    @Override
    public void execute() {
        System.out.println("Executing MyPlugin");
    }
}