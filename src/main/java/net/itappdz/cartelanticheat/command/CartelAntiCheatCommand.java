package net.itappdz.cartelanticheat.command;

import net.itappdz.cartelanticheat.CartelAntiCheat;
import net.itappdz.cartelanticheat.manager.PlayerData;
import net.itappdz.cartelanticheat.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CartelAntiCheatCommand implements CommandExecutor {

    private final CartelAntiCheat plugin;

    public CartelAntiCheatCommand(CartelAntiCheat plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String prefix = MessageUtil.color(plugin.getConfigManager().getPrefix());

        if (args.length == 0) {
            sendHelp(sender, prefix);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                if (!sender.hasPermission("cartelanticheat.command")) {
                    sender.sendMessage(prefix + MessageUtil.color("&cYou don't have permission."));
                    return true;
                }
                plugin.getConfigManager().reload();
                sender.sendMessage(prefix + MessageUtil.color("&aConfiguration reloaded."));
            }

            case "version" -> sender.sendMessage(prefix
                    + MessageUtil.color("&7CartelAntiCheat &fv" + plugin.getDescription().getVersion() + " &7by &ciTappdz"));

            case "vl" -> {
                if (args.length < 2) {
                    sender.sendMessage(prefix + MessageUtil.color("&cUsage: /cac vl <player>"));
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage(prefix + MessageUtil.color("&cPlayer not found or offline."));
                    return true;
                }
                PlayerData data = plugin.getPlayerDataManager().getOrCreate(target);
                sender.sendMessage(prefix + MessageUtil.color("&7Violation levels for &f" + target.getName() + "&7:"));
                for (String check : new String[]{
                        "killaura", "reach", "autoclicker", "velocity", "fly", "speed",
                        "triggerbot", "xray", "freecam-noclip", "baritone-unauthorized", "esp-related"
                }) {
                    double vl = data.getViolationLevel(check);
                    if (vl > 0) {
                        sender.sendMessage(MessageUtil.color("  &c" + check + "&7: &f" + vl));
                    }
                }
            }

            case "exempt" -> {
                if (!sender.hasPermission("cartelanticheat.command")) {
                    sender.sendMessage(prefix + MessageUtil.color("&cYou don't have permission."));
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(prefix + MessageUtil.color("&cUsage: /cac exempt <player>"));
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage(prefix + MessageUtil.color("&cPlayer not found or offline."));
                    return true;
                }
                PlayerData data = plugin.getPlayerDataManager().getOrCreate(target);
                data.setExempt(!data.isExempt());
                sender.sendMessage(prefix + MessageUtil.color(
                        "&f" + target.getName() + " &7exemption set to: &c" + data.isExempt()));
            }

            case "freeze" -> {
                if (!sender.hasPermission("cartelanticheat.command")) {
                    sender.sendMessage(prefix + MessageUtil.color("&cYou don't have permission."));
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(prefix + MessageUtil.color("&cUsage: /cac freeze <player>"));
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage(prefix + MessageUtil.color("&cPlayer not found or offline."));
                    return true;
                }
                PlayerData data = plugin.getPlayerDataManager().getOrCreate(target);
                boolean newState = !data.isFrozen();
                data.setFrozen(newState);
                data.setFreezeLocation(newState ? target.getLocation() : null);
                sender.sendMessage(prefix + MessageUtil.color(
                        "&f" + target.getName() + " &7freeze state: &c" + newState));
                target.sendMessage(MessageUtil.color(newState
                        ? "&c&lYou have been frozen by staff for investigation. Do not move."
                        : "&aYou have been unfrozen."));
            }

            default -> sendHelp(sender, prefix);
        }
        return true;
    }

    private void sendHelp(CommandSender sender, String prefix) {
        sender.sendMessage(prefix + MessageUtil.color("&7Commands:"));
        sender.sendMessage(MessageUtil.color("  &c/cac reload &7- Reload the configuration"));
        sender.sendMessage(MessageUtil.color("  &c/cac vl <player> &7- View violation levels"));
        sender.sendMessage(MessageUtil.color("  &c/cac exempt <player> &7- Toggle check bypass"));
        sender.sendMessage(MessageUtil.color("  &c/cac freeze <player> &7- Freeze a player for investigation"));
        sender.sendMessage(MessageUtil.color("  &c/cac version &7- Show plugin version"));
    }
}
