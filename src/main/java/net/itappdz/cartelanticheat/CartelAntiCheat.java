package net.itappdz.cartelanticheat;

import net.itappdz.cartelanticheat.ban.BanManager;
import net.itappdz.cartelanticheat.checks.combat.AutoClickerCheck;
import net.itappdz.cartelanticheat.checks.combat.KillauraCheck;
import net.itappdz.cartelanticheat.checks.combat.ReachCheck;
import net.itappdz.cartelanticheat.checks.combat.TriggerBotCheck;
import net.itappdz.cartelanticheat.checks.combat.VelocityCheck;
import net.itappdz.cartelanticheat.checks.movement.BaritoneCheck;
import net.itappdz.cartelanticheat.checks.movement.FlyCheck;
import net.itappdz.cartelanticheat.checks.movement.FreecamNoclipCheck;
import net.itappdz.cartelanticheat.checks.movement.SpeedCheck;
import net.itappdz.cartelanticheat.checks.world.ClientBrandCheck;
import net.itappdz.cartelanticheat.checks.world.EspCorrelationCheck;
import net.itappdz.cartelanticheat.checks.world.XRayCheck;
import net.itappdz.cartelanticheat.command.CartelAntiCheatCommand;
import net.itappdz.cartelanticheat.config.ConfigManager;
import net.itappdz.cartelanticheat.listener.BlockListener;
import net.itappdz.cartelanticheat.listener.BrandListener;
import net.itappdz.cartelanticheat.listener.CombatListener;
import net.itappdz.cartelanticheat.listener.ConnectionListener;
import net.itappdz.cartelanticheat.listener.MovementListener;
import net.itappdz.cartelanticheat.manager.AlertManager;
import net.itappdz.cartelanticheat.manager.CheckManager;
import net.itappdz.cartelanticheat.manager.CrosshairTrackerTask;
import net.itappdz.cartelanticheat.manager.PlayerDataManager;
import net.itappdz.cartelanticheat.manager.WebhookManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class CartelAntiCheat extends JavaPlugin {

    private static CartelAntiCheat instance;

    // Core managers
    private ConfigManager configManager;
    private PlayerDataManager playerDataManager;
    private CheckManager checkManager;
    private BanManager banManager;
    private WebhookManager webhookManager;
    private AlertManager alertManager;

    // Combat checks
    private KillauraCheck killauraCheck;
    private ReachCheck reachCheck;
    private AutoClickerCheck autoClickerCheck;
    private TriggerBotCheck triggerBotCheck;
    private VelocityCheck velocityCheck;

    // Movement checks
    private FlyCheck flyCheck;
    private SpeedCheck speedCheck;
    private FreecamNoclipCheck freecamNoclipCheck;
    private BaritoneCheck baritoneCheck;

    // World / misc checks
    private XRayCheck xRayCheck;
    private EspCorrelationCheck espCorrelationCheck;
    private ClientBrandCheck clientBrandCheck;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        // ---- Managers ----
        this.configManager = new ConfigManager(this);
        this.playerDataManager = new PlayerDataManager();
        this.checkManager = new CheckManager(this);
        this.banManager = new BanManager(this);
        this.webhookManager = new WebhookManager(this);
        this.alertManager = new AlertManager(this);

        // ---- Checks ----
        this.killauraCheck = new KillauraCheck(this);
        this.reachCheck = new ReachCheck(this);
        this.autoClickerCheck = new AutoClickerCheck(this);
        this.triggerBotCheck = new TriggerBotCheck(this);
        this.velocityCheck = new VelocityCheck(this);

        this.flyCheck = new FlyCheck(this);
        this.speedCheck = new SpeedCheck(this);
        this.freecamNoclipCheck = new FreecamNoclipCheck(this);
        this.baritoneCheck = new BaritoneCheck(this);

        this.xRayCheck = new XRayCheck(this);
        this.espCorrelationCheck = new EspCorrelationCheck(this);
        this.clientBrandCheck = new ClientBrandCheck(this);

        // ---- Listeners ----
        Bukkit.getPluginManager().registerEvents(new ConnectionListener(this), this);
        Bukkit.getPluginManager().registerEvents(new CombatListener(this), this);
        Bukkit.getPluginManager().registerEvents(new MovementListener(this), this);
        Bukkit.getPluginManager().registerEvents(new BlockListener(this), this);

        // Plugin messaging channel for client brand detection
        getServer().getMessenger().registerIncomingPluginChannel(this, "minecraft:brand", new BrandListener(this));

        // ---- Commands ----
        var commandExecutor = new CartelAntiCheatCommand(this);
        getCommand("cartelanticheat").setExecutor(commandExecutor);

        // ---- Violation decay task (runs every second) ----
        Bukkit.getScheduler().runTaskTimer(this, () -> checkManager.decayAll(), 20L, 20L);

        // ---- Crosshair tracking task for TriggerBot reaction-time detection ----
        new CrosshairTrackerTask(this).start();

        getLogger().info("=================================================");
        getLogger().info(" CartelAntiCheat v" + getDescription().getVersion() + " enabled.");
        getLogger().info(" Author: iTappdz | Server: CartelSMP");
        getLogger().info("=================================================");
    }

    @Override
    public void onDisable() {
        getServer().getMessenger().unregisterIncomingPluginChannel(this);
        getLogger().info("CartelAntiCheat disabled.");
    }

    public static CartelAntiCheat getInstance() {
        return instance;
    }

    // ---- Getters ----
    public ConfigManager getConfigManager() {
        return configManager;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public CheckManager getCheckManager() {
        return checkManager;
    }

    public BanManager getBanManager() {
        return banManager;
    }

    public WebhookManager getWebhookManager() {
        return webhookManager;
    }

    public AlertManager getAlertManager() {
        return alertManager;
    }

    public KillauraCheck getKillauraCheck() {
        return killauraCheck;
    }

    public ReachCheck getReachCheck() {
        return reachCheck;
    }

    public AutoClickerCheck getAutoClickerCheck() {
        return autoClickerCheck;
    }

    public TriggerBotCheck getTriggerBotCheck() {
        return triggerBotCheck;
    }

    public VelocityCheck getVelocityCheck() {
        return velocityCheck;
    }

    public FlyCheck getFlyCheck() {
        return flyCheck;
    }

    public SpeedCheck getSpeedCheck() {
        return speedCheck;
    }

    public FreecamNoclipCheck getFreecamNoclipCheck() {
        return freecamNoclipCheck;
    }

    public BaritoneCheck getBaritoneCheck() {
        return baritoneCheck;
    }

    public XRayCheck getXRayCheck() {
        return xRayCheck;
    }

    public EspCorrelationCheck getEspCorrelationCheck() {
        return espCorrelationCheck;
    }

    public ClientBrandCheck getClientBrandCheck() {
        return clientBrandCheck;
    }
}
