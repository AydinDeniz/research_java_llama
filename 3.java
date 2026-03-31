import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;

// Plugin interface
interface Plugin {
    void execute();
}

// Plugin manager
class PluginManager {
    private List<Plugin> plugins;

    public PluginManager() {
        this.plugins = new ArrayList<>();
    }

    public void loadPlugins(String directory) throws Exception {
        File dir = new File(directory);
        if (dir.isDirectory()) {
            for (File file : dir.listFiles()) {
                if (file.getName().endsWith(".jar")) {
                    URL url = file.toURI().toURL();
                    URLClassLoader loader = new URLClassLoader(new URL[]{url});
                    String className = file.getName().substring(0, file.getName().length() - 4);
                    Class<?> clazz = loader.loadClass(className);
                    if (Plugin.class.isAssignableFrom(clazz)) {
                        Constructor<?> constructor = clazz.getConstructor();
                        Plugin plugin = (Plugin) constructor.newInstance();
                        plugins.add(plugin);
                    }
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

// Example plugin
public class ExamplePlugin implements Plugin {
    @Override
    public void execute() {
        System.out.println("Example plugin executed");
    }

    public static void main(String[] args) throws Exception {
        PluginManager pluginManager = new PluginManager();
        pluginManager.loadPlugins("plugins");
        pluginManager.executePlugins();
    }
}