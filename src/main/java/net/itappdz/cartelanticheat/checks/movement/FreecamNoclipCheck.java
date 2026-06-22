package net.itappdz.cartelanticheat.checks.movement;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import net.itappdz.cartelanticheat.manager.PlayerData;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;

/**
 * Freecam itself cannot be detected purely server-side during normal play,
 * because the freecam camera is a pure client-side render detached from the
 * player entity - the server never receives those camera packets. What CAN
 * be detected reliably:
 *
 *  1. Noclip: position packets that place the player's bounding box
 *     intersecting solid, occluding blocks for sustained periods. Several
 *     freecam implementations bundle a noclip-style movement bypass.
 *
 *  2. Frozen-state movement: when staff issue a manual freeze on a suspect
 *     (see CartelCommand "freeze"), any further movement packets while
 *     frozen indicate the client is not honestly representing player input -
 *     the strongest direct signal of a freecam/movement-bypass mod.
 */
public class FreecamNoclipCheck {

    private final CartelAntiCheat plugin;

    public FreecamNoclipCheck(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    public void processNoclip(Player player, Location to) {
        if (!plugin.getConfigManager().isCheckEnabled("freecam-noclip")) return;
        if (!plugin.getConfigManager().getBool("checks.freecam-noclip.noclip-check", true)) return;

        if (isInsideSolidBlock(to)) {
            plugin.getCheckManager().flag(
                    player,
                    "freecam-noclip",
                    "Noclip",
                    1.5,
                    "bounding box intersects solid block at " + formatLoc(to)
            );
        }
    }

    public void processFrozenMovement(Player player, Location to) {
        if (!plugin.getConfigManager().isCheckEnabled("freecam-noclip")) return;

        PlayerData data = plugin.getPlayerDataManager().getOrCreate(player);
        if (!data.isFrozen()) return;

        Location freezeLoc = data.getFreezeLocation();
        if (freezeLoc == null) return;

        double dist = freezeLoc.distance(to);
        if (dist > 0.3) {
            plugin.getCheckManager().flag(
                    player,
                    "freecam-noclip",
                    "Freecam/Frozen-Movement",
                    2.0,
                    String.format("moved %.2f blocks while frozen by staff", dist)
            );
        }
    }

    private boolean isInsideSolidBlock(Location loc) {
        Material type = loc.getBlock().getType();
        if (!type.isSolid() || !type.isOccluding()) return false;

        BoundingBox blockBox = BoundingBox.of(loc.getBlock());
        BoundingBox playerBox = BoundingBox.of(loc, 0.3, 0.9, 0.3);
        return blockBox.overlaps(playerBox);
    }

    private String formatLoc(Location loc) {
        return String.format("%.1f,%.1f,%.1f", loc.getX(), loc.getY(), loc.getZ());
    }
}
