package net.itappdz.cartelanticheat.listener;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.ByteArrayInputStream;

public class BrandListener implements PluginMessageListener {

    private final CartelAntiCheat plugin;

    public BrandListener(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!channel.equals("minecraft:brand")) return;

        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(message))) {
            String brand = in.readUTF();
            plugin.getPlayerDataManager().getOrCreate(player).setClientBrand(brand);
            plugin.getClientBrandCheck().process(player, brand);
        } catch (IOException e) {
            if (plugin.getConfigManager().isLogToConsole()) {
                plugin.getLogger().warning("Failed to read client brand for " + player.getName() + ": " + e.getMessage());
            }
        }
    }
}
