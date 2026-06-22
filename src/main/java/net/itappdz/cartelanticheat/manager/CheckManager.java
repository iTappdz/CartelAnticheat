package net.itappdz.cartelanticheat.manager;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import org.bukkit.entity.Player;

public class CheckManager {

    private final CartelAntiCheat plugin;

    public CheckManager(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    /**
     * Flags a player for a given check. Increases violation level, sends a staff
     * alert, and triggers punishment if the configured threshold is reached.
     *
     * @param player    the flagged player
     * @param checkKey  config key, e.g. "killaura", "reach", "xray"
     * @param checkName display name, e.g. "Killaura", "Reach"
     * @param amount    how much VL to add for this violation
     * @param info      short human-readable detail for logs/alerts
     */
    public void flag(Player player, String checkKey, String checkName, double amount, String info) {
        if (player.hasPermission(plugin.getConfigManager().getExemptPermission())) return;
        if (!plugin.getConfigManager().isCheckEnabled(checkKey)) return;

        PlayerData data = plugin.getPlayerDataManager().getOrCreate(player);
        if (data.isExempt()) return;

        data.addViolation(checkKey, amount);
        double vl = data.getViolationLevel(checkKey);
        double threshold = plugin.getConfigManager().getVlThreshold(checkKey);

        plugin.getAlertManager().broadcastFlag(player.getName(), checkName, vl, threshold, info);

        if (plugin.getConfigManager().isLogToConsole()) {
            plugin.getLogger().info(player.getName() + " flagged for " + checkName
                    + " | VL: " + String.format("%.1f", vl) + "/" + (int) threshold + " | " + info);
        }

        if (vl >= threshold) {
            String action = plugin.getConfigManager().getCheckAction(checkKey);
            data.resetViolation(checkKey);
            plugin.getBanManager().punish(player, action, checkName, info);
        }
    }

    /**
     * Periodic decay tick - reduces violation levels over time for clean play,
     * preventing false-positive accumulation from causing eventual punishment.
     */
    public void decayAll() {
        for (PlayerData data : plugin.getPlayerDataManager().all().values()) {
            for (String check : new String[]{
                    "killaura", "reach", "autoclicker", "velocity", "fly", "speed",
                    "triggerbot", "freecam-noclip", "baritone-unauthorized", "esp-related"
            }) {
                long decaySeconds = plugin.getConfigManager().getDecaySeconds(check);
                data.decayViolation(check, decaySeconds);
            }
        }
    }
}
