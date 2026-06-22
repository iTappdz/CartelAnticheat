package net.itappdz.cartelanticheat.checks.combat;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import net.itappdz.cartelanticheat.manager.PlayerData;
import org.bukkit.entity.Player;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Detects AutoClickers and click-macros by tracking clicks-per-second over a
 * rolling 1-second window, and by analyzing the statistical variance of the
 * intervals between clicks. Real human clicking has naturally irregular
 * timing (high standard deviation); autoclickers and macros tend to produce
 * suspiciously uniform intervals.
 */
public class AutoClickerCheck {

    private final CartelAntiCheat plugin;

    public AutoClickerCheck(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    public void process(Player player) {
        if (!plugin.getConfigManager().isCheckEnabled("autoclicker")) return;

        PlayerData data = plugin.getPlayerDataManager().getOrCreate(player);
        Deque<Long> clicks = data.getRecentClickTimestamps();
        long now = System.currentTimeMillis();

        clicks.addLast(now);
        // keep only the last 1 second of clicks for CPS calculation
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) {
            clicks.pollFirst();
        }

        int cps = clicks.size();
        int maxCps = plugin.getConfigManager().getInt("checks.autoclicker.max-cps", 20);

        if (cps > maxCps) {
            plugin.getCheckManager().flag(
                    player,
                    "autoclicker",
                    "AutoClicker",
                    1.0,
                    "cps=" + cps + " (max=" + maxCps + ")"
            );
        }

        boolean varianceCheck = plugin.getConfigManager().getBool("checks.autoclicker.timing-variance-check", true);
        if (varianceCheck && clicks.size() >= 10) {
            double stdDev = calculateStdDeviation(clicks);
            double minStdDev = plugin.getConfigManager().getDouble("checks.autoclicker.min-std-deviation-ms", 8.0);

            // Only treat low variance as suspicious when CPS is also elevated;
            // slow, deliberate clicking can legitimately be very regular.
            if (stdDev < minStdDev && cps >= 8) {
                plugin.getCheckManager().flag(
                        player,
                        "autoclicker",
                        "AutoClicker",
                        1.0,
                        String.format("stddev=%.2fms (min=%.2fms) cps=%d", stdDev, minStdDev, cps)
                );
            }
        }
    }

    private double calculateStdDeviation(Deque<Long> timestamps) {
        Long[] arr = timestamps.toArray(new Long[0]);
        if (arr.length < 2) return Double.MAX_VALUE;

        double[] intervals = new double[arr.length - 1];
        for (int i = 1; i < arr.length; i++) {
            intervals[i - 1] = arr[i] - arr[i - 1];
        }

        double mean = 0;
        for (double v : intervals) mean += v;
        mean /= intervals.length;

        double variance = 0;
        for (double v : intervals) variance += Math.pow(v - mean, 2);
        variance /= intervals.length;

        return Math.sqrt(variance);
    }
}
