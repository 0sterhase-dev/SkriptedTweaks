package de.skriptedtweaks;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

/**
 * Executor for the global {@code /nofall} toggle command.
 *
 * <p>Usage: {@code /nofall} – flips the server-wide No-Fall protection and
 * persists the new state to {@code config.yml}.</p>
 *
 * <p>Permission: {@code skriptedtweaks.nofall}</p>
 */
public final class NoFallCommand implements CommandExecutor, TabCompleter {

    /** Permission node required to use the command (declared in plugin.yml). */
    public static final String PERMISSION = "skriptedtweaks.nofall";

    private final SkriptedTweaks plugin;

    public NoFallCommand(SkriptedTweaks plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {

        // Permission gate – players (and console operators) without the node
        // receive a localized denial message and nothing else happens.
        if (!sender.hasPermission(PERMISSION)) {
            SkriptedTweaks.sendColored(sender, plugin.getConfig().getString("messages.no-permission",
                    "&c[SkriptedTweaks] Du hast keine Berechtigung für diesen Command."));
            return true;
        }

        // The command takes no arguments – just toggle the global state.
        boolean newState = !plugin.isNoFallEnabled();
        plugin.setNoFallEnabled(newState);

        if (newState) {
            SkriptedTweaks.sendColored(sender, plugin.getConfig().getString("messages.enabled",
                    "&a[SkriptedTweaks] No-Fall wurde aktiviert."));
        } else {
            SkriptedTweaks.sendColored(sender, plugin.getConfig().getString("messages.disabled",
                    "&c[SkriptedTweaks] No-Fall wurde deaktiviert."));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String alias, @NotNull String[] args) {
        // /nofall has no sub-commands or arguments.
        return Collections.emptyList();
    }

    /**
     * Translates classic {@code &}-style color codes into Minecraft section codes.
     *
     * @param input raw configuration string (may contain {@code &x} codes)
     * @return colored string safe for {@link CommandSender#sendMessage(String)}
     */
    private static String color(String input) {
        if (input == null) {
            return "";
        }
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', input);
    }
}
