package net.itappdz.cartelanticheat.manager;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import net.itappdz.cartelanticheat.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class AlertManager {

    private final CartelAntiCheat plugin;

    public AlertManager(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    /**
     * Sends a real-time flag alert to all staff with cartelanticheat.alerts permission.
     */
    public void broadcastFlag(String playerName, String checkName, double vl, double threshold, String info) {
        if (!plugin.getConfigManager().isAlertsEnabled() || !plugin.getConfigManager().isAlertOnFlag()) return;

        String format = plugin.getConfigManager().getAlertFormat();
        String message = MessageUtil.replacePlaceholders(
                format,
                "{player}", playerName,
                "{check}", checkName,
                "{vl}", String.valueOf((int) vl),
                "{threshold}", String.valueOf((int) threshold),
                "{info}", info == null ? "" : info
        );
        String colored = MessageUtil.color(message);

        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (staff.hasPermission("cartelanticheat.alerts")) {
                staff.sendMessage(colored);
            }
        }
    }

    public void broadcastPunishment(String playerName, String checkName, String action) {
        if (!plugin.getConfigManager().isAlertsEnabled()) return;
        String prefix = MessageUtil.color(plugin.getConfigManager().getPrefix());
        String message = prefix + "&c" + playerName + " &7was &c" + action + "&7 for &c" + checkName;
        message = MessageUtil.color(message);

        for (Player staff : Bukkit.getOnlinePlayers()) {
            if (staff.hasPermission("cartelanticheat.alerts")) {
                staff.sendMessage(message);
            }
        }
    }
}
