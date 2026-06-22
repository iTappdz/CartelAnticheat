package net.itappdz.cartelanticheat.manager;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;

/**
 * Runs every tick and records, per player, which living entity (if any) is
 * currently under their crosshair, and the timestamp at which that target
 * was first acquired (i.e. the tick the crosshair moved onto a NEW entity,
 * as opposed to continuing to track one it was already on).
 *
 * This timestamp is what TriggerBotCheck compares against the moment of
 * attack: a human needs measurable time between "crosshair lands on target"
 * and "click", while a triggerbot fires within a handful of milliseconds,
 * consistently, across many engagements.
 */
public class CrosshairTrackerTask implements Runnable {

    private static final double MAX_TRACE_DISTANCE = 5.0;

    private final CartelAntiCheat plugin;

    public CrosshairTrackerTask(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    public void start() {
        Bukkit.getScheduler().runTaskTimer(plugin, this, 1L, 1L);
    }

    @Override
    public void run() {
        long now = System.currentTimeMillis();
        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerData data = plugin.getPlayerDataManager().getOrCreate(player);

            RayTraceResult result = player.getWorld().rayTraceEntities(
                    player.getEyeLocation(),
                    player.getEyeLocation().getDirection(),
                    MAX_TRACE_DISTANCE,
                    0.2,
                    entity -> entity instanceof LivingEntity && !entity.equals(player)
            );

            Entity hit = result != null ? result.getHitEntity() : null;

            if (hit == null) {
                data.setCurrentCrosshairTarget(null);
                continue;
            }

            if (!hit.getUniqueId().equals(data.getCurrentCrosshairTarget())) {
                // Crosshair just moved onto a different (or first) entity this tick
                data.setCurrentCrosshairTarget(hit.getUniqueId());
                data.setCrosshairAcquiredTime(now);
            }
            // If it's the same entity as last tick, acquiredTime is left untouched -
            // we only care about the moment of first acquisition.
        }
    }
}
