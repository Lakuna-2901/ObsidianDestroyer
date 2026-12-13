package com.drtshock.obsidiandestroyer.managers.factions;

import org.bukkit.plugin.Plugin;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class FactionsManager {
    private FactionsHook hook;

    public FactionsManager(Plugin plugin, Plugin factions) {
        if (plugin == null || factions == null) {
            return;
        }
        // Detect hook
        InputStream resource = plugin.getResource("factions.txt");
        if (resource == null) {
            plugin.getLogger().warning("factions.txt not found; Factions integration disabled.");
            return;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("#") && line.trim().length() > 1) {
                    String[] parts = line.split(" ");
                    if (parts.length < 2) {
                        plugin.getLogger().warning("Invalid hook: " + line);
                    } else {
                        String internal = parts[0];
                        String fac = parts[1];
                        String version = factions.getDescription().getVersion();
                        String[] ver = version.split("\\.");
                        if (ver.length < 2) {
                            plugin.getLogger().warning("Unrecognized Factions version: " + version + "; Factions integration disabled.");
                            return;
                        }
                        String two = ver[0] + "." + ver[1];
                        String three = "";
                        if (version.contains("U")) {
                            three = ver[0] + "." + ver[1] + ".U";
                        }
                        // Match the version BEFORE loading the hook class: the
                        // hook classes reference specific Factions/MassiveCore
                        // APIs, and loading one for an unsupported version can
                        // fail with a LinkageError. Unsupported versions simply
                        // leave hook == null, disabling only this integration.
                        if (three.equalsIgnoreCase(fac) || (two.equalsIgnoreCase(fac) && !version.contains("U")) || ver[0].equalsIgnoreCase(fac)) {
                            try {
                                Class<?> clazz = Class.forName(internal);
                                Object o = clazz.getDeclaredConstructor().newInstance();
                                if (o instanceof FactionsHook) {
                                    this.hook = (FactionsHook) o;
                                    break;
                                } else {
                                    plugin.getLogger().warning("Invalid hook (found classes, not a hook): " + line);
                                }
                            } catch (LinkageError | ReflectiveOperationException e) {
                                plugin.getLogger().warning("Factions hook " + internal + " could not be loaded (" + e + "); Factions integration disabled.");
                                this.hook = null;
                                return;
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public FactionsHook getFactions() {
        return hook;
    }
}
