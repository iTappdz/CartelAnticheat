package net.itappdz.cartelanticheat.checks.combat;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import org.bukkit.entity.Player;

/**
 * Detects Reach hacks by checking the distance between the attacker's eye
 * location and the hitbox of the entity they damaged. Vanilla survival
 * combat reach is ~3.0 blocks (slightly more in creative).
 */
public class ReachCheck {

    private final CartelAntiCheat plugin;

    public ReachCheck(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    public void process(Player player, double distance) {
        if (!plugin.getConfigManager().isCheckEnabled("reach")) return;

        double maxDistance = plugin.getConfigManager().getDouble("checks.reach.max-distance", 3.1);

        if (distance > maxDistance) {
            double excess = distance - maxDistance;
            // Scale violation amount slightly with how far over the limit the hit was,
            // so a 0.05 block lag-induced edge case weighs less than a blatant 5-block reach.
            double amount = Math.min(2.0, 1.0 + excess);
            plugin.getCheckManager().flag(
                    player,
                    "reach",
                    "Reach",
                    amount,
                    String.format("distance=%.2f (max=%.2f)", distance, maxDistance)
            );
        }
    }
}
