package net.itappdz.cartelanticheat.listener;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import net.itappdz.cartelanticheat.manager.PlayerData;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class BlockListener implements Listener {

    private final CartelAntiCheat plugin;

    public BlockListener(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission(plugin.getConfigManager().getExemptPermission())) return;
        if (player.getGameMode().name().equals("CREATIVE")) return;

        Block block = event.getBlock();
        boolean straightLine = isStraightLineTunneling(player, block.getLocation());

        plugin.getXRayCheck().processBlockBreak(player, block.getType(), straightLine);
    }

    /**
     * Approximates straight-line tunneling by checking whether the broken block
     * lies directly along the player's current facing direction at a consistent
     * Y-level, which is typical of X-Ray users beelining toward a known ore vein
     * rather than exploring naturally.
     */
    private boolean isStraightLineTunneling(Player player, Location blockLoc) {
        PlayerData data = plugin.getPlayerDataManager().getOrCreate(player);
        Location playerLoc = player.getLocation();

        double dx = blockLoc.getX() - playerLoc.getX();
        double dz = blockLoc.getZ() - playerLoc.getZ();
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);
        if (horizontalDist < 0.5) return false;

        double angleToBlock = Math.toDegrees(Math.atan2(-dx, dz));
        float yaw = playerLoc.getYaw();
        double diff = Math.abs(((angleToBlock - yaw + 540) % 360) - 180);

        return diff < 10.0; // breaking blocks almost exactly in the look direction repeatedly
    }
}
