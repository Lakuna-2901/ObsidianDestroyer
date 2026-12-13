package com.drtshock.obsidiandestroyer.managers;

import com.drtshock.obsidiandestroyer.ObsidianDestroyer;
import com.drtshock.obsidiandestroyer.managers.factions.FactionsManager;
import org.bukkit.plugin.Plugin;

import java.util.logging.Level;

public class HookManager {

    private static HookManager instance;
    private boolean isCannonsHooked = false;
    private boolean isFactionFound = false;

    private FactionsManager factions;

    /**
     * Manages the hooks into other plugins
     */
    public HookManager() {
        instance = this;
        checkCannonsHook();
        checkFactions();
    }

    public static HookManager getInstance() {
        return instance;
    }

    /**
     * Gets the state of the Cannons hook.
     *
     * @return Cannons hook state
     */
    public boolean isHookedCannons() {
        return isCannonsHooked;
    }

    /**
     * Checks to see if the Cannons plugin is active and sets flag.
     */
    private void checkCannonsHook() {
        Plugin plug = ObsidianDestroyer.getInstance().getServer().getPluginManager().getPlugin("Cannons");

        // Only hook a Cannons that is present AND enabled; a present-but-disabled
        // plugin must not cause the Cannons-API listener to be registered.
        if (plug != null && plug.isEnabled()) {
          try {
            String[] ver = plug.getDescription().getVersion().split("\\.");
            int v = Integer.parseInt(ver[0]);
            int sv = 0;
            String r = "";
            //ObsidianDestroyer.LOG.info(ver[0] + " . " + (ver.length > 1 ? ver[1] : ""));
            if (ver.length > 1) {
                String[] vr = ver[1].split("\\-");
                //ObsidianDestroyer.LOG.info(vr[0] + " - " + (vr.length > 1 ? vr[1] : ""));
                try {
                    sv = Integer.parseInt(vr[0]);
                } catch (NumberFormatException e) {
                    ObsidianDestroyer.LOG.log(Level.SEVERE, e.getMessage());
                }
                if (vr.length > 1) {
                    r = vr[1];
                }
            }
            if (v > 2 || (v == 2 && (sv > 0 || (sv == 0 && r.equalsIgnoreCase("R7"))))) {
                ObsidianDestroyer.LOG.info("Cannons " + v + "." + sv + "-" + r + " Found, Enabling features.");
                isCannonsHooked = true;
            } else {
                // Unsupported version: disable only the Cannons integration,
                // the rest of the plugin keeps running.
                ObsidianDestroyer.LOG.info("Cannons " + v + "." + sv + "-" + r + " Found, but only versions v2.0-R7 and above are supported! Cannons integration disabled.");
            }
          } catch (RuntimeException e) {
            // Unparseable version etc.: disable only the Cannons integration.
            isCannonsHooked = false;
            ObsidianDestroyer.LOG.warning("Could not determine Cannons version (" + e + "); Cannons integration disabled.");
          }
        } else if (plug != null) {
            ObsidianDestroyer.LOG.info("Cannons found but not enabled; Cannons integration disabled.");
        }
    }

    /**
     * Gets the state of the Factions hook.
     *
     * @return Factions hook state
     */
    public boolean isFactionsFound() {
        return isFactionFound;
    }

    /**
     * Check if the plugin should use factions.
     *
     * @return true if config is set to true and the factions manager is not null. Otherwise false.
     */
    public boolean isUsingFactions() {
        return ConfigManager.getInstance().getHandleFactions() && factions != null && factions.getFactions() != null;
    }

    /**
     * Checks to see if the Factions plugin is active.
     */
    private void checkFactions() {
        if (ConfigManager.getInstance().getHandleFactions()) {
            Plugin factions = ObsidianDestroyer.getInstance().getServer().getPluginManager().getPlugin("Factions");
            // Only build the integration when Factions is present AND enabled.
            if (factions != null && factions.isEnabled()) {
                try {
                    this.factions = new FactionsManager(ObsidianDestroyer.getInstance(), factions); // Loads the hooks internally, if nothing is found that's fine.
                } catch (LinkageError | RuntimeException e) {
                    // Incompatible Factions/MassiveCore classes etc.: disable
                    // only the Factions integration, not the whole plugin.
                    this.factions = null;
                    isFactionFound = false;
                    ObsidianDestroyer.LOG.warning("Factions integration could not be loaded (" + e + "); continuing without it.");
                    return;
                }
                if (this.factions.getFactions() == null) {
                    // Unsupported version: integration stays disabled
                    // (isUsingFactions() requires a non-null hook).
                    ObsidianDestroyer.LOG.info("Factions was found, but the version " + factions.getDescription().getVersion() + " you have is not supported. Factions integration disabled.");
                } else {
                    isFactionFound = true;
                    ObsidianDestroyer.LOG.info("Factions hook for version " + factions.getDescription().getVersion() + " has been loaded!");
                }
            } else if (factions != null) {
                ObsidianDestroyer.LOG.info("Factions found but not enabled; Factions integration disabled.");
            } else {
                ObsidianDestroyer.LOG.info("Factions hook enabled, but Factions wasn't found. What were you thinking O_o");
            }
        }
    }

    /**
     * Gets the Factions Manager.
     *
     * @return the FactionsManager.
     */
    public FactionsManager getFactionsManager() {
        return factions;
    }

}
