package net.itappdz.cartelanticheat.checks.movement;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import org.bukkit.entity.Player;

/**
 * Detects Speed hacks by comparing observed horizontal movement per tick
 * against a legitimate maximum calculated by the caller (which already
 * accounts for sprinting, sneaking, and active Speed/Slowness potion
 * effects - see MovementListener#calculateMaxLegitSpeed).
 */
public class SpeedCheck {

    private final CartelAntiCheat plugin;

    public SpeedCheck(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    /**
     * @param player                     the player to check
     * @param horizontalDistanceThisTick measured horizontal movement this tick
     * @param maxLegitSpeed              the maximum legitimate horizontal speed
     *                                   for this player's current state (blocks/tick)
     */
    public void process(Player player, double horizontalDistanceThisTick, double maxLegitSpeed) {
        if (!plugin.getConfigManager().isCheckEnabled("speed")) return;
        if (player.isFlying() || player.isGliding() || player.isInsideVehicle()) return;
        if (player.isSwimming() || player.isRiptiding()) return;

        double tolerance = plugin.getConfigManager().getDouble("checks.speed.tolerance-multiplier", 1.18);
        double cap = maxLegitSpeed * tolerance;

        if (horizontalDistanceThisTick > cap) {
            double excess = horizontalDistanceThisTick - cap;
            double amount = Math.min(2.0, 1.0 + excess * 5);
            plugin.getCheckManager().flag(
                    player,
                    "speed",
                    "Speed",
                    amount,
                    String.format("dist=%.3f (cap=%.3f)", horizontalDistanceThisTick, cap)
            );
        }
    }
}
