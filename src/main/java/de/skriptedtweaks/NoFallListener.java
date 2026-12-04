package de.skriptedtweaks;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

/**
 * Event listener that implements the global No-Fall protection.
 *
 * <p>The whole feature works through a single {@link EntityDamageEvent} handler –
 * no scheduler tasks, no threads and no periodic player checks are involved.</p>
 *
 * <p>Logic: if the damage is genuine <b>fall damage</b> (checked via the modern
 * Paper {@code DamageSource}/{@code DamageType} API, so only true fall damage is
 * matched – not ender pearls, not wall collisions, not falling blocks/anvils)
 * and the amount would reduce the player's health to zero or below, the damage
 * is capped so the player is left with exactly 1 HP (= half a heart).</p>
 *
 * <p>All other damage types (lava, fire, explosions, void, drowning, starvation,
 * mobs, PvP, arrows, magic, ...) are completely untouched and can still kill.</p>
 */
public final class NoFallListener implements Listener {

    /** Health (in HP) a protected player is always left with after a lethal fall. */
    private static final double MINIMUM_HEALTH = 1.0D;

    private final SkriptedTweaks plugin;

    public NoFallListener(SkriptedTweaks plugin) {
        this.plugin = plugin;
    }

    /**
     * Handles all entity damage events before the damage is actually applied.
     *
     * <p>{@link EventPriority#NORMAL} is used on purpose: the cap can still be
     * overruled by plugins that run later (e.g. an invulnerability plugin at
     * HIGH/LOW), while modifications from armor/enchantment handling that happen
     * at LOW priority are already taken into account.</p>
     *
     * @param event the damage event about to be applied
     */
    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        // Global switch off -> nothing happens at all.
        if (!plugin.isNoFallEnabled()) {
            return;
        }

        // Only players are protected.
        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        // Fast pre-check on the vanilla damage cause (FALL).
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) {
            return;
        }

        // Precise check via the Paper DamageSource registry: only the vanilla
        // "minecraft:fall" damage type is protected. This deliberately excludes
        // similar-but-different types such as:
        //   - ender_pearl / fly_into_wall / in_wall
        //   - falling_block / falling_anvil / falling_stalactite
        DamageSource source = event.getDamageSource();
        if (source == null || !org.bukkit.damage.DamageType.FALL.equals(source.getDamageType())) {
            return;
        }

        double health = ((Player) event.getEntity()).getHealth();
        double damage = event.getDamage();

        // Only intervene when the fall would actually be lethal.
        // Non-lethal falls stay completely unchanged.
        if (damage >= health) {
            event.setDamage(health - MINIMUM_HEALTH);
        }
    }
}
