package net.itappdz.cartelanticheat.config;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

public class ConfigManager {

    private final CartelAntiCheat plugin;
    private FileConfiguration config;

    public ConfigManager(CartelAntiCheat plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    public FileConfiguration raw() {
        return config;
    }

    public String getPrefix() {
        return config.getString("prefix", "&c[CartelAntiCheat] &7");
    }

    public String getDiscordLink() {
        return config.getString("discord-link", "https://discord.gg/hH6xB8EH4U");
    }

    // ---------- Webhook ----------
    public boolean isWebhookEnabled() {
        return config.getBoolean("webhook.enabled", false);
    }

    public String getWebhookUrl() {
        return config.getString("webhook.url", "");
    }

    public String getWebhookColor() {
        return config.getString("webhook.embed-color", "16711680");
    }

    // ---------- Punishment ----------
    public boolean isInstantBanOnConfirm() {
        return config.getBoolean("punishment.instant-ban-on-confirm", true);
    }

    public int getBanDurationDays() {
        return config.getInt("punishment.ban-duration-days", -1);
    }

    public String getBanMessageTemplate() {
        return config.getString("punishment.ban-message", "&cYou have been banned.");
    }

    public String getKickMessageTemplate() {
        return config.getString("punishment.kick-message", "&cYou have been kicked.");
    }

    // ---------- Client brand ----------
    public boolean isClientBrandCheckEnabled() {
        return config.getBoolean("client-brand-check.enabled", true);
    }

    public String getClientBrandAction() {
        return config.getString("client-brand-check.action", "BAN");
    }

    public List<String> getBlockedBrands() {
        return config.getStringList("client-brand-check.blocked-brands");
    }

    // ---------- Generic check accessors ----------
    public boolean isCheckEnabled(String check) {
        return config.getBoolean("checks." + check + ".enabled", true);
    }

    public double getVlThreshold(String check) {
        return config.getDouble("checks." + check + ".vl-threshold", 10);
    }

    public long getDecaySeconds(String check) {
        return config.getLong("checks." + check + ".decay-seconds", 10);
    }

    public String getCheckAction(String check) {
        return config.getString("checks." + check + ".action", "BAN");
    }

    public double getDouble(String path, double def) {
        return config.getDouble(path, def);
    }

    public int getInt(String path, int def) {
        return config.getInt(path, def);
    }

    public boolean getBool(String path, boolean def) {
        return config.getBoolean(path, def);
    }

    // ---------- Alerts ----------
    public boolean isAlertsEnabled() {
        return config.getBoolean("alerts.enabled", true);
    }

    public boolean isAlertOnFlag() {
        return config.getBoolean("alerts.alert-on-flag", true);
    }

    public String getAlertFormat() {
        return config.getString("alerts.format", "&c[CAC] &f{player} &7failed &c{check} &7(x{vl})");
    }

    // ---------- General ----------
    public boolean isLogToConsole() {
        return config.getBoolean("general.log-to-console", true);
    }

    public String getExemptPermission() {
        return config.getString("general.exempt-permission", "cartelanticheat.bypass");
    }
}
