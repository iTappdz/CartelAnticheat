package net.itappdz.cartelanticheat.manager;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import org.bukkit.Bukkit;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public class WebhookManager {

    private final CartelAntiCheat plugin;

    public WebhookManager(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    public void sendPunishmentLog(String playerName, String checkName, String details, String action, String banId) {
        if (!plugin.getConfigManager().isWebhookEnabled()) return;
        String url = plugin.getConfigManager().getWebhookUrl();
        if (url == null || url.isBlank() || url.contains("PUT_YOUR_DISCORD_WEBHOOK_URL_HERE")) return;

        String color = plugin.getConfigManager().getWebhookColor();
        String title = action.equalsIgnoreCase("BAN") ? "Player Banned" : "Player Kicked";

        StringBuilder fields = new StringBuilder();
        fields.append("{\"name\":\"Player\",\"value\":\"").append(escape(playerName)).append("\",\"inline\":true},");
        fields.append("{\"name\":\"Check\",\"value\":\"").append(escape(checkName)).append("\",\"inline\":true},");
        fields.append("{\"name\":\"Action\",\"value\":\"").append(escape(action)).append("\",\"inline\":true},");
        if (banId != null) {
            fields.append("{\"name\":\"Ban ID\",\"value\":\"").append(escape(banId)).append("\",\"inline\":true},");
        }
        fields.append("{\"name\":\"Details\",\"value\":\"").append(escape(details)).append("\",\"inline\":false}");

        String json = "{"
                + "\"embeds\":[{"
                + "\"title\":\"CartelAntiCheat - " + title + "\","
                + "\"color\":" + color + ","
                + "\"fields\":[" + fields + "],"
                + "\"timestamp\":\"" + Instant.now().toString() + "\","
                + "\"footer\":{\"text\":\"CartelSMP Anticheat\"}"
                + "}]"
                + "}";

        // Send asynchronously so we never block the main server thread on network I/O
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> postJson(url, json));
    }

    private void postJson(String urlStr, String json) {
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create(urlStr).toURL().openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(json.getBytes(StandardCharsets.UTF_8));
            }

            int responseCode = conn.getResponseCode();
            if (responseCode >= 300 && plugin.getConfigManager().isLogToConsole()) {
                plugin.getLogger().warning("Discord webhook returned status " + responseCode);
            }
            conn.disconnect();
        } catch (Exception e) {
            if (plugin.getConfigManager().isLogToConsole()) {
                plugin.getLogger().warning("Failed to send Discord webhook: " + e.getMessage());
            }
        }
    }

    private String escape(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}
