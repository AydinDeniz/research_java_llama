// 100_PluginSystem.java

import java.io.File;
import java.lang.reflect.Method;
import java.lang.System;

public class PluginSystem {
    public static void main(String[] args) {
        String osName = System.getProperty("os.name");
        String libExtension = osName.startsWith("Windows") ? ".dll" : ".so";

        File pluginDir = new File("plugins");
        if (!pluginDir.exists()) {
            System.out.println("Plugin directory not found");
            return;
        }

        for (File file : pluginDir.listFiles()) {
            if (file.getName().endsWith(libExtension)) {
                try {
                    System.load(file.getAbsolutePath());
                    System.out.println("Loaded plugin: " + file.getName());

                    Class<?> pluginClass = Class.forName("Plugin");
                    Method initMethod = pluginClass.getMethod("init");
                    initMethod.invoke(null);

                    Method runMethod = pluginClass.getMethod("run");
                    runMethod.invoke(null);
                } catch (Exception e) {
                    System.out.println("Error loading plugin: " + file.getName());
                    e.printStackTrace();
                }
            }
        }
    }
}

interface Plugin {
    void init();
    void run();
}

class PluginLoader {
    public static void loadPlugin(String pluginName) {
        try {
            System.load(pluginName);
        } catch (UnsatisfiedLinkError e) {
            System.out.println("Error loading plugin: " + pluginName);
            e.printStackTrace();
        }
    }
}

class WindowsPluginLoader extends PluginLoader {
    public WindowsPluginLoader() {
        super();
    }

    public void loadPlugin(String pluginName) {
        try {
            System.load(pluginName + ".dll");
        } catch (UnsatisfiedLinkError e) {
            System.out.println("Error loading plugin: " + pluginName);
            e.printStackTrace();
        }
    }
}

class LinuxPluginLoader extends PluginLoader {
    public LinuxPluginLoader() {
        super();
    }

    public void loadPlugin(String pluginName) {
        try {
            System.load(pluginName + ".so");
        } catch (UnsatisfiedLinkError e) {
            System.out.println("Error loading plugin: " + pluginName);
            e.printStackTrace();
        }
    }
}