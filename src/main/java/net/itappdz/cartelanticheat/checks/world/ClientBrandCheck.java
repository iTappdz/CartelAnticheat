package net.itappdz.cartelanticheat.checks.world;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * Most Minecraft clients (vanilla and modified) report a "brand" string over
 * the minecraft:brand plugin channel during login (e.g. "vanilla", "fabric",
 * "forge"). Many popular cheat clients either don't bother spoofing this
 * value or report their own name unmodified, making this one of the few
 * direct (non-behavioral) signals available server-side.
 *
 * Note: this is trivially spoofable by a deliberately modified client, so it
 * should never be the only line of defense - it's a fast first net that
 * catches unmodified or careless cheat client installs, while the behavioral
 * checks (Killaura, Reach, Speed, etc.) cover clients that DO spoof brand.
 */
public class ClientBrandCheck {

    private final CartelAntiCheat plugin;

    public ClientBrandCheck(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    public void process(Player player, String brand) {
        if (!plugin.getConfigManager().isClientBrandCheckEnabled()) return;
        if (brand == null) return;

        String normalized = brand.toLowerCase().trim();
        List<String> blocked = plugin.getConfigManager().getBlockedBrands();

        for (String blockedBrand : blocked) {
            if (normalized.contains(blockedBrand.toLowerCase())) {
                String action = plugin.getConfigManager().getClientBrandAction();
                plugin.getBanManager().punish(
                        player,
                        action,
                        "Disallowed Client (" + brand + ")",
                        "client brand matched blocked entry: " + blockedBrand
                );
                return;
            }
        }
    }
}
