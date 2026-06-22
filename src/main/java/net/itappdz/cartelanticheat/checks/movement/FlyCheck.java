package net.itappdz.cartelanticheat.checks.movement;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import net.itappdz.cartelanticheat.manager.PlayerData;
import org.bukkit.entity.Player;

/**
 * Detects Fly hacks by tracking consecutive airborne ticks where the player's
 * vertical velocity does not follow vanilla gravity (-0.08 blocks/tick falloff,
 * accounting for drag). Legitimate airborne states (jumping, falling, elytra,
 * slow falling, levitation) are excluded by the caller before this is invoked.
 */
public class FlyCheck {

    private final CartelAntiCheat plugin;

    public FlyCheck(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    /**
     * @param player             the player to check
     * @param verticalDelta      change in Y this tick
     * @param expectedFallDelta  the Y delta vanilla gravity would produce this tick
     *                           given the player's prior vertical velocity
     */
    public void process(Player player, double verticalDelta, double expectedFallDelta) {
        if (!plugin.getConfigManager().isCheckEnabled("fly")) return;

        PlayerData data = plugin.getPlayerDataManager().getOrCreate(player);
        double deviation = Math.abs(verticalDelta - expectedFallDelta);

        // Small deviation is normal due to terrain/lag; large sustained deviation
        // (player not falling when they should be) indicates fly.
        if (deviation < 0.02 || verticalDelta >= expectedFallDelta - 0.02) {
            int ticks = data.getAirTicksNoGravity() + 1;
            data.setAirTicksNoGravity(ticks);

            int maxTicks = plugin.getConfigManager().getInt("checks.fly.max-vertical-no-gravity-ticks", 10);
            if (ticks > maxTicks) {
                plugin.getCheckManager().flag(
                        player,
                        "fly",
                        "Fly",
                        1.0,
                        "airTicksNoGravity=" + ticks + " (max=" + maxTicks + ")"
                );
                data.setAirTicksNoGravity(0);
            }
        } else {
            data.setAirTicksNoGravity(0);
        }
    }
}
