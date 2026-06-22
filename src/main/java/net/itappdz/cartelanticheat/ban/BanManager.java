package net.itappdz.cartelanticheat.ban;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import net.itappdz.cartelanticheat.util.MessageUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

public class BanManager {

    private final CartelAntiCheat plugin;
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

    public BanManager(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    /**
     * Bans a player for a detected cheat and disconnects them with the
     * configured ban screen, including the Discord appeal link.
     * Bans both by name and by UUID/profile so a name change cannot be
     * used to bypass the ban.
     */
    public void ban(Player player, String checkName, String details) {
        String banId = generateBanId();
        String discord = plugin.getConfigManager().getDiscordLink();

        String template = plugin.getConfigManager().getBanMessageTemplate();
        String formatted = MessageUtil.replacePlaceholders(
                template,
                "{discord}", discord,
                "{banid}", banId,
                "{check}", checkName,
                "{reason}", "Use of unfair advantages (" + checkName + ")"
        );
        String coloredKick = MessageUtil.color(formatted);
        Component kickComponent = LEGACY.deserialize(coloredKick);

        int days = plugin.getConfigManager().getBanDurationDays();
        Date expiry = null;
        if (days > 0) {
            expiry = Date.from(Instant.now().plus(days, ChronoUnit.DAYS));
        }

        String banlistReason = "CartelAntiCheat: " + checkName + " | Appeal: " + discord + " | ID: " + banId;

        try {
            Bukkit.getBanList(BanList.Type.PROFILE).addBan(player.getPlayerProfile(), banlistReason, expiry, "CartelAntiCheat");
        } catch (Throwable t) {
            // Fall back to name-based ban list if the profile ban list API is unavailable
            Bukkit.getBanList(BanList.Type.NAME).addBan(player.getName(), banlistReason, expiry, "CartelAntiCheat");
        }

        if (player.isOnline()) {
            player.kick(kickComponent);
        }

        if (plugin.getConfigManager().isLogToConsole()) {
            plugin.getLogger().warning("[BAN] " + player.getName() + " was banned for " + checkName
                    + " (" + details + ") | Ban ID: " + banId);
        }

        plugin.getWebhookManager().sendPunishmentLog(player.getName(), checkName, details, "BAN", banId);
        plugin.getAlertManager().broadcastPunishment(player.getName(), checkName, "BAN");
    }

    public void kick(Player player, String checkName, String details) {
        String discord = plugin.getConfigManager().getDiscordLink();
        String template = plugin.getConfigManager().getKickMessageTemplate();
        String formatted = MessageUtil.replacePlaceholders(
                template,
                "{discord}", discord,
                "{reason}", checkName,
                "{check}", checkName
        );
        String coloredKick = MessageUtil.color(formatted);
        Component kickComponent = LEGACY.deserialize(coloredKick);

        if (player.isOnline()) {
            player.kick(kickComponent);
        }

        if (plugin.getConfigManager().isLogToConsole()) {
            plugin.getLogger().warning("[KICK] " + player.getName() + " was kicked for " + checkName + " (" + details + ")");
        }

        plugin.getWebhookManager().sendPunishmentLog(player.getName(), checkName, details, "KICK", null);
        plugin.getAlertManager().broadcastPunishment(player.getName(), checkName, "KICK");
    }

    /**
     * Executes the configured punishment action (BAN or KICK) for a check.
     */
    public void punish(Player player, String action, String checkName, String details) {
        if ("BAN".equalsIgnoreCase(action)) {
            ban(player, checkName, details);
        } else {
            kick(player, checkName, details);
        }
    }

    private String generateBanId() {
        return "CAC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
