package net.itappdz.cartelanticheat.checks.movement;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import net.itappdz.cartelanticheat.manager.PlayerData;
import org.bukkit.entity.Player;

/**
 * Detects unauthorized use of pathfinding bots (e.g. Baritone used to
 * auto-mine, auto-travel, or auto-farm rather than for its legitimate,
 * staff-approved purposes). The behavioral signature: long sequences of
 * movement that are node-perfect - exact diagonal alignment, frame-perfect
 * jump timing over many consecutive obstacles, and zero the small directional
 * corrections a human makes. A few perfect movements happen naturally; dozens
 * in an unbroken row is the bot signature.
 */
public class BaritoneCheck {

    private final CartelAntiCheat plugin;

    public BaritoneCheck(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    /**
     * @param player        the player to check
     * @param isPerfectNode true if this tick's movement matches the rigid,
     *                      grid-aligned pattern characteristic of pathfinding bots
     */
    public void process(Player player, boolean isPerfectNode) {
        if (!plugin.getConfigManager().isCheckEnabled("baritone-unauthorized")) return;

        PlayerData data = plugin.getPlayerDataManager().getOrCreate(player);

        if (isPerfectNode) {
            int count = data.getConsecutivePerfectNodes() + 1;
            data.setConsecutivePerfectNodes(count);

            int minNodes = plugin.getConfigManager().getInt("checks.baritone-unauthorized.min-consecutive-perfect-nodes", 25);
            if (count > minNodes) {
                plugin.getCheckManager().flag(
                        player,
                        "baritone-unauthorized",
                        "Unauthorized Pathfinding (Baritone)",
                        1.0,
                        "consecutivePerfectNodes=" + count + " (min=" + minNodes + ")"
                );
                data.setConsecutivePerfectNodes(0);
            }
        } else {
            data.setConsecutivePerfectNodes(0);
        }
    }
}
