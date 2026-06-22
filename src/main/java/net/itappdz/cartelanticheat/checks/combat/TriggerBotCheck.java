package net.itappdz.cartelanticheat.checks.combat;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import org.bukkit.entity.Player;

/**
 * Detects TriggerBot: a script that auto-fires the attack the instant the
 * crosshair crosses an entity. The key signal is consistently sub-human
 * reaction time between "crosshair lands on entity" and "attack packet sent",
 * repeated across multiple engagements (a single fast click can be luck;
 * dozens in a row cannot).
 */
public class TriggerBotCheck {

    private final CartelAntiCheat plugin;

    public TriggerBotCheck(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    /**
     * @param player              the attacker
     * @param crosshairOnTargetMs timestamp (ms) when the player's crosshair first
     *                            landed on the target entity this engagement
     */
    public void process(Player player, long crosshairOnTargetMs) {
        if (!plugin.getConfigManager().isCheckEnabled("triggerbot")) return;

        long now = System.currentTimeMillis();
        long reactionTime = now - crosshairOnTargetMs;
        long maxReaction = plugin.getConfigManager().getInt("checks.triggerbot.max-reaction-ms", 40);

        if (reactionTime >= 0 && reactionTime < maxReaction) {
            plugin.getCheckManager().flag(
                    player,
                    "triggerbot",
                    "TriggerBot",
                    1.0,
                    "reaction=" + reactionTime + "ms (min=" + maxReaction + "ms)"
            );
        }
    }
}
