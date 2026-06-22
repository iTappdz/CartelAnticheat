package net.itappdz.cartelanticheat.listener;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import net.itappdz.cartelanticheat.manager.PlayerData;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.potion.PotionEffectType;

public class MovementListener implements Listener {

    private final CartelAntiCheat plugin;

    public MovementListener(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission(plugin.getConfigManager().getExemptPermission())) return;

        // Exempt legitimate flight/no-gravity states entirely - these are NOT cheating
        // and must never feed into the fly/speed checks.
        if (player.getAllowFlight() || player.isFlying()
                || player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR
                || player.isGliding() // elytra
                || player.isInsideVehicle()
                || player.isSwimming()
                || player.hasPotionEffect(PotionEffectType.LEVITATION)
                || player.hasPotionEffect(PotionEffectType.SLOW_FALLING)) {
            resetMovementState(player);
            return;
        }

        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) return;

        PlayerData data = plugin.getPlayerDataManager().getOrCreate(player);

        // ---- Freeze enforcement (manual staff investigation) ----
        if (data.isFrozen()) {
            plugin.getFreecamNoclipCheck().processFrozenMovement(player, to);
        }

        // ---- Noclip: is the player's bounding box intersecting a solid block? ----
        plugin.getFreecamNoclipCheck().processNoclip(player, to);

        boolean onGround = player.isOnGround();

        // ---- Fly check: only evaluate while airborne and not exempted above ----
        if (!onGround && !data.wasOnGroundLastTick()) {
            double verticalDelta = to.getY() - from.getY();
            double priorVelocityY = player.getVelocity().getY();
            // Vanilla gravity: velocity reduces by ~0.08 blocks/tick (with drag ~0.98 multiplier)
            double expectedFallDelta = (priorVelocityY - 0.08) * 0.98;
            plugin.getFlyCheck().process(player, verticalDelta, expectedFallDelta);
        } else {
            data.setAirTicksNoGravity(0);
        }
        data.setWasOnGroundLastTick(onGround);

        // ---- Speed check ----
        double horizontalDistance = Math.sqrt(
                Math.pow(to.getX() - from.getX(), 2) + Math.pow(to.getZ() - from.getZ(), 2)
        );
        double maxLegitSpeed = calculateMaxLegitSpeed(player);
        plugin.getSpeedCheck().process(player, horizontalDistance, maxLegitSpeed);

        // ---- Baritone-style perfect-node movement detection ----
        boolean perfectNode = isPerfectNodeMovement(from, to, onGround);
        plugin.getBaritoneCheck().process(player, perfectNode);

        data.setLastLocation(to);
    }

    private void resetMovementState(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getOrCreate(player);
        data.setAirTicksNoGravity(0);
        data.setConsecutivePerfectNodes(0);
    }

    private double calculateMaxLegitSpeed(Player player) {
        double base = player.isSprinting() ? 0.286 : 0.215; // approximate vanilla blocks/tick
        if (player.hasPotionEffect(PotionEffectType.SPEED)) {
            int amplifier = player.getPotionEffect(PotionEffectType.SPEED).getAmplifier() + 1;
            base *= 1 + (0.2 * amplifier);
        }
        if (player.isSneaking()) {
            base *= 0.3;
        }
        return base;
    }

    private boolean isPerfectNodeMovement(Location from, Location to, boolean onGround) {
        if (!onGround) return false;
        double dx = Math.abs(to.getX() - from.getX());
        double dz = Math.abs(to.getZ() - from.getZ());
        // Grid-perfect diagonal or axis-aligned movement at consistent magnitude,
        // with sub-pixel-perfect alignment to block centers, is the bot fingerprint.
        boolean axisAligned = (dx < 0.001 || dz < 0.001);
        boolean diagonalPerfect = Math.abs(dx - dz) < 0.0005 && dx > 0.01;
        double fracX = to.getX() - Math.floor(to.getX());
        double fracZ = to.getZ() - Math.floor(to.getZ());
        boolean centeredOnBlock = Math.abs(fracX - 0.5) < 0.02 && Math.abs(fracZ - 0.5) < 0.02;

        return (axisAligned || diagonalPerfect) && centeredOnBlock;
    }
}
