package net.itappdz.cartelanticheat.checks.combat;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import org.bukkit.entity.Player;

/**
 * Detects Killaura by analyzing the player's view angle change at the moment
 * of attack. Legitimate players need time to rotate their view toward a
 * target; killaura clients often snap instantly or attack while looking
 * away from the actual hit entity.
 */
public class KillauraCheck {

    private final CartelAntiCheat plugin;

    public KillauraCheck(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    /**
     * Called from the EntityDamageByEntityEvent listener whenever a player attacks.
     *
     * @param player        attacker
     * @param angleToTarget the angle in degrees between the player's current look
     *                      direction and the direction to the actual target entity
     * @param deltaTimeMs   time since the player's last attack, in milliseconds
     */
    public void process(Player player, double angleToTarget, long deltaTimeMs) {
        if (!plugin.getConfigManager().isCheckEnabled("killaura")) return;

        double maxAngle = plugin.getConfigManager().getDouble("checks.killaura.max-snap-angle", 70);

        // A legitimate player attacking should be looking very close to the target.
        // Killaura implementations frequently attack with the crosshair far off-target
        // because they don't rotate the player's actual view, only the hit detection.
        if (angleToTarget > maxAngle) {
            plugin.getCheckManager().flag(
                    player,
                    "killaura",
                    "Killaura",
                    1.0,
                    String.format("angle=%.1f\u00b0 (max=%.1f\u00b0)", angleToTarget, maxAngle)
            );
        }

        // Extremely consistent, fast attack intervals with no human variance is another signal,
        // handled jointly with the AutoClicker/TriggerBot timing-based checks.
    }
}
