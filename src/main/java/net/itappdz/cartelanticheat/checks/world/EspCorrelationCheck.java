package net.itappdz.cartelanticheat.checks.world;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import org.bukkit.entity.Player;

/**
 * ESP (seeing players/items through walls) is a pure client-side rendering
 * feature - the server sends entity position data the client always needs
 * for normal gameplay, and ESP simply renders it differently. This means ESP
 * itself cannot be detected server-side.
 *
 * What CAN be detected is the behavioral correlate: a player consistently
 * turning their camera toward, or moving directly toward, entities that are
 * not in their line of sight and were not recently visible to them. This is
 * inherently a softer/probabilistic signal than the other checks and should
 * be weighted accordingly (higher threshold, used in combination with other
 * flags rather than alone).
 */
public class EspCorrelationCheck {

    private final CartelAntiCheat plugin;

    public EspCorrelationCheck(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    /**
     * @param player            the player being checked
     * @param targetNotVisible  true if the target entity is behind solid blocks
     *                          relative to the player (raytrace blocked)
     * @param angleToTarget     degrees between player's look direction and the
     *                          direction toward the (hidden) target
     * @param wasRecentlyVisible true if the target was in the player's line of
     *                          sight within the last few seconds (rules out
     *                          memory/prediction of a previously seen player)
     */
    public void process(Player player, boolean targetNotVisible, double angleToTarget, boolean wasRecentlyVisible) {
        if (!plugin.getConfigManager().isCheckEnabled("esp-related")) return;
        if (!targetNotVisible || wasRecentlyVisible) return;

        // Tight tracking angle toward a target with zero recent visibility
        // is the behavioral fingerprint we can actually observe.
        if (angleToTarget < 15.0) {
            plugin.getCheckManager().flag(
                    player,
                    "esp-related",
                    "ESP (behavioral)",
                    1.0,
                    String.format("tracked hidden entity, angle=%.1f\u00b0", angleToTarget)
            );
        }
    }
}
