package net.itappdz.cartelanticheat.manager;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Holds all per-player runtime state used by the various detection checks.
 * One instance exists per online player for the duration of their session.
 */
public class PlayerData {

    private final UUID uuid;
    private final String name;

    // Violation levels per check name
    private final Map<String, Double> violationLevels = new HashMap<>();
    private final Map<String, Long> lastViolationTime = new HashMap<>();

    // Combat tracking
    private long lastAttackTime = 0L;
    private float lastYawAtAttack = 0f;
    private float lastPitchAtAttack = 0f;
    private final Deque<Long> recentClickTimestamps = new ArrayDeque<>();
    private double lastTargetDistance = 0.0;
    private UUID currentCrosshairTarget = null;
    private long crosshairAcquiredTime = 0L;

    // Movement tracking
    private Location lastLocation;
    private long lastGroundedTime = System.currentTimeMillis();
    private int airTicksNoGravity = 0;
    private int consecutivePerfectNodes = 0;
    private double lastHorizontalSpeed = 0.0;
    private boolean wasOnGroundLastTick = true;
    private long lastKnockbackTime = 0L;
    private double knockbackVelocityExpected = 0.0;

    // Mining tracking (X-Ray)
    private int totalBlocksMined = 0;
    private int valuableOresMined = 0;
    private int consecutiveStraightLineBlocks = 0;

    // Client brand
    private String clientBrand = "unknown";

    // Frozen state (used by freecam/noclip check, e.g. during manual /cac check)
    private boolean frozen = false;
    private Location freezeLocation;

    // Bypass cache
    private boolean exempt = false;

    public PlayerData(Player player) {
        this.uuid = player.getUniqueId();
        this.name = player.getName();
        this.lastLocation = player.getLocation();
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public double getViolationLevel(String check) {
        return violationLevels.getOrDefault(check, 0.0);
    }

    public void addViolation(String check, double amount) {
        double current = violationLevels.getOrDefault(check, 0.0);
        violationLevels.put(check, current + amount);
        lastViolationTime.put(check, System.currentTimeMillis());
    }

    public void resetViolation(String check) {
        violationLevels.put(check, 0.0);
    }

    public void decayViolation(String check, long decaySeconds) {
        if (decaySeconds <= 0) return;
        Long last = lastViolationTime.get(check);
        if (last == null) return;
        long elapsed = System.currentTimeMillis() - last;
        if (elapsed >= decaySeconds * 1000L) {
            double current = violationLevels.getOrDefault(check, 0.0);
            if (current > 0) {
                violationLevels.put(check, Math.max(0, current - 1));
                lastViolationTime.put(check, System.currentTimeMillis());
            }
        }
    }

    public long getLastAttackTime() {
        return lastAttackTime;
    }

    public void setLastAttackTime(long lastAttackTime) {
        this.lastAttackTime = lastAttackTime;
    }

    public float getLastYawAtAttack() {
        return lastYawAtAttack;
    }

    public void setLastYawAtAttack(float lastYawAtAttack) {
        this.lastYawAtAttack = lastYawAtAttack;
    }

    public float getLastPitchAtAttack() {
        return lastPitchAtAttack;
    }

    public void setLastPitchAtAttack(float lastPitchAtAttack) {
        this.lastPitchAtAttack = lastPitchAtAttack;
    }

    public Deque<Long> getRecentClickTimestamps() {
        return recentClickTimestamps;
    }

    public double getLastTargetDistance() {
        return lastTargetDistance;
    }

    public void setLastTargetDistance(double lastTargetDistance) {
        this.lastTargetDistance = lastTargetDistance;
    }

    public UUID getCurrentCrosshairTarget() {
        return currentCrosshairTarget;
    }

    public void setCurrentCrosshairTarget(UUID currentCrosshairTarget) {
        this.currentCrosshairTarget = currentCrosshairTarget;
    }

    public long getCrosshairAcquiredTime() {
        return crosshairAcquiredTime;
    }

    public void setCrosshairAcquiredTime(long crosshairAcquiredTime) {
        this.crosshairAcquiredTime = crosshairAcquiredTime;
    }

    public Location getLastLocation() {
        return lastLocation;
    }

    public void setLastLocation(Location lastLocation) {
        this.lastLocation = lastLocation;
    }

    public long getLastGroundedTime() {
        return lastGroundedTime;
    }

    public void setLastGroundedTime(long lastGroundedTime) {
        this.lastGroundedTime = lastGroundedTime;
    }

    public int getAirTicksNoGravity() {
        return airTicksNoGravity;
    }

    public void setAirTicksNoGravity(int airTicksNoGravity) {
        this.airTicksNoGravity = airTicksNoGravity;
    }

    public int getConsecutivePerfectNodes() {
        return consecutivePerfectNodes;
    }

    public void setConsecutivePerfectNodes(int consecutivePerfectNodes) {
        this.consecutivePerfectNodes = consecutivePerfectNodes;
    }

    public double getLastHorizontalSpeed() {
        return lastHorizontalSpeed;
    }

    public void setLastHorizontalSpeed(double lastHorizontalSpeed) {
        this.lastHorizontalSpeed = lastHorizontalSpeed;
    }

    public boolean wasOnGroundLastTick() {
        return wasOnGroundLastTick;
    }

    public void setWasOnGroundLastTick(boolean wasOnGroundLastTick) {
        this.wasOnGroundLastTick = wasOnGroundLastTick;
    }

    public long getLastKnockbackTime() {
        return lastKnockbackTime;
    }

    public void setLastKnockbackTime(long lastKnockbackTime) {
        this.lastKnockbackTime = lastKnockbackTime;
    }

    public double getKnockbackVelocityExpected() {
        return knockbackVelocityExpected;
    }

    public void setKnockbackVelocityExpected(double knockbackVelocityExpected) {
        this.knockbackVelocityExpected = knockbackVelocityExpected;
    }

    public int getTotalBlocksMined() {
        return totalBlocksMined;
    }

    public void incrementTotalBlocksMined() {
        this.totalBlocksMined++;
    }

    public int getValuableOresMined() {
        return valuableOresMined;
    }

    public void incrementValuableOresMined() {
        this.valuableOresMined++;
    }

    public void resetMiningStats() {
        this.totalBlocksMined = 0;
        this.valuableOresMined = 0;
    }

    public int getConsecutiveStraightLineBlocks() {
        return consecutiveStraightLineBlocks;
    }

    public void setConsecutiveStraightLineBlocks(int consecutiveStraightLineBlocks) {
        this.consecutiveStraightLineBlocks = consecutiveStraightLineBlocks;
    }

    public String getClientBrand() {
        return clientBrand;
    }

    public void setClientBrand(String clientBrand) {
        this.clientBrand = clientBrand;
    }

    public boolean isFrozen() {
        return frozen;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    public Location getFreezeLocation() {
        return freezeLocation;
    }

    public void setFreezeLocation(Location freezeLocation) {
        this.freezeLocation = freezeLocation;
    }

    public boolean isExempt() {
        return exempt;
    }

    public void setExempt(boolean exempt) {
        this.exempt = exempt;
    }
}
