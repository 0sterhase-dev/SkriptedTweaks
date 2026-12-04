package de.skriptedtweaks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

/**
 * Main plugin class of SkriptedTweaks.
 *
 * <p>The plugin is a pure server plugin written against the official Paper API
 * ({@code io.papermc.paper:paper-api}). It therefore runs unmodified on both
 * Paper and Purpur (Purpur is a hard fork of Paper and ships the full Paper
 * API), using a single JAR for both server softwares.</p>
 *
 * <p>Current features:</p>
 * <ul>
 *     <li><b>No-Fall</b>: server-wide protection that prevents players from
 *     dying to fall damage (they are always left with at least 1 HP / half a
 *     heart). Toggled with the {@code /nofall} command.</li>
 * </ul>
 *
 * <p>Additional tweaks can be added by creating a new listener/command class
 * and registering it in {@link #onEnable()} – no scheduler, threads or
 * repeating tasks are required by this design.</p>
 */
public final class SkriptedTweaks extends JavaPlugin {

    /** Shared prefix used in front of every user-facing message (legacy § codes). */
    public static final String PREFIX = "§8[§6SkriptedTweaks§8] §7";

    /** Serializer that converts classic {@code &}-style color codes into Components. */
    private static final LegacyComponentSerializer LEGACY_AMPERSAND =
            LegacyComponentSerializer.legacyAmpersand();

    /** Configuration key that stores the global No-Fall state persistently. */
    private static final String CONFIG_KEY_NOFALL_ENABLED = "nofall-enabled";

    /** Global, server-wide No-Fall state (survives restarts via config.yml). */
    private boolean noFallEnabled;

    @Override
    public void onEnable() {
        // Create data folder + default config.yml on first startup.
        saveDefaultConfig();

        // Load the persisted global No-Fall state.
        this.noFallEnabled = getConfig().getBoolean(CONFIG_KEY_NOFALL_ENABLED, false);

        // Register the /nofall command executor + tab completion.
        PluginCommand noFallCommand = Objects.requireNonNull(
                getCommand("nofall"),
                "Command 'nofall' is not registered - is plugin.yml missing it?");
        NoFallCommand executor = new NoFallCommand(this);
        noFallCommand.setExecutor(executor);
        noFallCommand.setTabCompleter(executor);

        // The entire No-Fall protection works through this single event listener.
        getServer().getPluginManager().registerEvents(new NoFallListener(this), this);

        if (noFallEnabled) {
            getLogger().info("No-Fall protection is currently ENABLED (server-wide).");
        } else {
            getLogger().info("No-Fall protection is currently disabled.");
        }
        getLogger().info("SkriptedTweaks has been enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("SkriptedTweaks has been disabled.");
    }

    /**
     * Returns the current global No-Fall state.
     *
     * @return {@code true} if fall-damage death prevention is active for all players
     */
    public boolean isNoFallEnabled() {
        return noFallEnabled;
    }

    /**
     * Sets the global No-Fall state and persists it to {@code config.yml} so it
     * survives server restarts.
     *
     * @param enabled the new state
     */
    public void setNoFallEnabled(boolean enabled) {
        this.noFallEnabled = enabled;
        getConfig().set(CONFIG_KEY_NOFALL_ENABLED, enabled);
        saveConfig();
    }

    /**
     * Convenience helper that sends a prefixed, {@code &}-color-coded message to
     * any command sender (players as well as the console). Uses Adventure's
     * legacy serializer – the modern, non-deprecated messaging path of Paper.
     *
     * @param receiver the target of the message
     * @param message  the raw message (may contain {@code &} color codes)
     */
    public void broadcastPrefixed(CommandSender receiver, String message) {
        receiver.sendMessage(LEGACY_AMPERSAND.deserialize(PREFIX + message));
    }

    /**
     * Sends a {@code &}-color-coded message (without the shared prefix) to any
     * command sender via Adventure's legacy serializer.
     *
     * @param receiver the target of the message
     * @param message  the raw message (may contain {@code &} color codes)
     */
    public static void sendColored(CommandSender receiver, String message) {
        if (message == null || message.isEmpty()) {
            return;
        }
        receiver.sendMessage(LegacyComponentSerializer.legacyAmpersand()
                .deserialize(message));
    }
}
