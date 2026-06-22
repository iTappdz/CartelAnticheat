package net.itappdz.cartelanticheat.checks.combat;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

/**
 * Detects Velocity (Anti-Knockback) hacks by comparing the knockback velocity
 * the server applied to a player against the velocity actually observed in
 * their subsequent movement. Cheats that cancel or reduce knockback show a
 * large gap between expected and observed velocity.
 */
public class VelocityCheck {

    private final CartelAntiCheat plugin;

    public VelocityCheck(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    /**
     * @param player           the player who took knockback
     * @param expectedVelocity the velocity vector the server applied
     * @param observedVelocity the velocity vector actually measured from movement deltas
     *                         in the ticks immediately following the knockback
     */
    public void process(Player player, Vector expectedVelocity, Vector observedVelocity) {
        if (!plugin.getConfigManager().isCheckEnabled("velocity")) return;

        double expectedHoriz = horizontalLength(expectedVelocity);
        double observedHoriz = horizontalLength(observedVelocity);

        if (expectedHoriz < 0.05) return; // negligible knockback, skip to avoid noise

        double reduction = 1.0 - (observedHoriz / expectedHoriz);
        double tolerance = plugin.getConfigManager().getDouble("checks.velocity.tolerance", 0.35);

        if (reduction > tolerance) {
            plugin.getCheckManager().flag(
                    player,
                    "velocity",
                    "Velocity",
                    1.0,
                    String.format("reduction=%.0f%% (max=%.0f%%)", reduction * 100, tolerance * 100)
            );
        }
    }

    private double horizontalLength(Vector v) {
        return Math.sqrt(v.getX() * v.getX() + v.getZ() * v.getZ());
    }
}
