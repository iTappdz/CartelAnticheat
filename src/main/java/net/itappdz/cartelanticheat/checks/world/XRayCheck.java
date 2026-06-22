package net.itappdz.cartelanticheat.checks.world;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import net.itappdz.cartelanticheat.manager.PlayerData;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.EnumSet;
import java.util.Set;

/**
 * Detects X-Ray by analyzing mining patterns rather than trying to detect the
 * texture pack/client modification itself (which is invisible to the server -
 * X-Ray simply makes certain blocks transparent client-side). The reliable
 * server-side signal is behavioral: X-Ray users mine a disproportionate ratio
 * of valuable ores relative to "blind" stone/dirt, and frequently tunnel in
 * efficient straight lines directly toward ore veins instead of exploring.
 */
public class XRayCheck {

    private static final Set<Material> VALUABLE_ORES = EnumSet.of(
            Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
            Material.ANCIENT_DEBRIS,
            Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
            Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE, Material.NETHER_GOLD_ORE,
            Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
            Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE
    );

    private final CartelAntiCheat plugin;

    public XRayCheck(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    public void processBlockBreak(Player player, Material brokenBlock, boolean isStraightLineTunnel) {
        if (!plugin.getConfigManager().isCheckEnabled("xray")) return;

        PlayerData data = plugin.getPlayerDataManager().getOrCreate(player);
        data.incrementTotalBlocksMined();

        if (VALUABLE_ORES.contains(brokenBlock)) {
            data.incrementValuableOresMined();
        }

        boolean straightLineCheck = plugin.getConfigManager().getBool("checks.xray.straight-line-tunneling-check", true);
        if (straightLineCheck) {
            if (isStraightLineTunnel) {
                data.setConsecutiveStraightLineBlocks(data.getConsecutiveStraightLineBlocks() + 1);
            } else {
                data.setConsecutiveStraightLineBlocks(0);
            }
        }

        int sampleSize = plugin.getConfigManager().getInt("checks.xray.min-blocks-mined-sample", 40);
        if (data.getTotalBlocksMined() < sampleSize) return;

        double ratioThreshold = plugin.getConfigManager().getDouble("checks.xray.valuable-ore-ratio-threshold", 0.55);
        double ratio = (double) data.getValuableOresMined() / data.getTotalBlocksMined();

        if (ratio >= ratioThreshold) {
            plugin.getCheckManager().flag(
                    player,
                    "xray",
                    "X-Ray",
                    1.0,
                    String.format("oreRatio=%.0f%% over %d blocks (threshold=%.0f%%)",
                            ratio * 100, data.getTotalBlocksMined(), ratioThreshold * 100)
            );
            // Reset the sample after flagging so we measure a fresh window rather
            // than re-triggering instantly on the same historical data.
            resetSample(data);
        }
    }

    private void resetSample(PlayerData data) {
        // Resets the rolling mining sample after a confirmed flag so the next
        // detection window measures fresh data instead of re-triggering
        // instantly off the same historical ratio.
        data.resetMiningStats();
    }
}
