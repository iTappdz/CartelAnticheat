package net.itappdz.cartelanticheat.listener;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import net.itappdz.cartelanticheat.manager.PlayerData;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class CombatListener implements Listener {

    private final CartelAntiCheat plugin;

    public CombatListener(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        Entity target = event.getEntity();
        if (attacker.hasPermission(plugin.getConfigManager().getExemptPermission())) return;

        PlayerData data = plugin.getPlayerDataManager().getOrCreate(attacker);
        long now = System.currentTimeMillis();
        long deltaTime = now - data.getLastAttackTime();
        data.setLastAttackTime(now);

        // ---- Reach ----
        double distance = attacker.getEyeLocation().distance(getClosestPoint(attacker, target));
        plugin.getReachCheck().process(attacker, distance);

        // ---- Killaura: angle between look direction and actual direction to target ----
        Vector toTarget = target.getLocation().toVector().subtract(attacker.getEyeLocation().toVector()).normalize();
        Vector look = attacker.getEyeLocation().getDirection().normalize();
        double angle = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, look.dot(toTarget)))));
        plugin.getKillauraCheck().process(attacker, angle, deltaTime);

        // ---- AutoClicker / click timing ----
        plugin.getAutoClickerCheck().process(attacker);

        // ---- TriggerBot: compare the moment the crosshair first acquired this exact
        // target (tracked every tick by CrosshairTrackerTask) against the moment of
        // attack. Only evaluated when the attacked entity matches the currently
        // tracked crosshair target, so a deliberate re-aim isn't misread as a snap.
        if (target.getUniqueId().equals(data.getCurrentCrosshairTarget())) {
            plugin.getTriggerBotCheck().process(attacker, data.getCrosshairAcquiredTime());
        }

        // ---- ESP correlation: was the target visible to the attacker before this hit? ----
        boolean hasLineOfSight = attacker.hasLineOfSight(target);
        if (!hasLineOfSight) {
            plugin.getEspCorrelationCheck().process(attacker, true, angle, false);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onVelocity(PlayerVelocityEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission(plugin.getConfigManager().getExemptPermission())) return;

        PlayerData data = plugin.getPlayerDataManager().getOrCreate(player);
        Vector expected = event.getVelocity();
        data.setLastKnockbackTime(System.currentTimeMillis());
        data.setKnockbackVelocityExpected(Math.sqrt(expected.getX() * expected.getX() + expected.getZ() * expected.getZ()));

        Location before = player.getLocation().clone();

        // Measure actual movement 3 ticks later to see how much of the expected
        // knockback was actually applied to the player's position.
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) return;
                Location after = player.getLocation();
                Vector observed = after.toVector().subtract(before.toVector());
                plugin.getVelocityCheck().process(player, expected, observed);
            }
        }.runTaskLater(plugin, 3L);
    }

    private Location getClosestPoint(Player attacker, Entity target) {
        // Approximate using target's bounding box center adjusted toward the attacker;
        // sufficient precision for reach detection without full AABB raycasting.
        return target.getLocation().add(0, target.getHeight() / 2.0, 0);
    }
}
