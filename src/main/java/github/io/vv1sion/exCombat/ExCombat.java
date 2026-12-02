package github.io.vv1sion.exCombat;

import github.io.vv1sion.exCombat.api.ExCombatApi;
import github.io.vv1sion.exCombat.cache.CombatCache;
import github.io.vv1sion.exCombat.combat.CombatService;
import github.io.vv1sion.exCombat.command.ExCombatCommand;
import github.io.vv1sion.exCombat.config.ConfigUpdater;
import github.io.vv1sion.exCombat.listener.CommandListener;
import github.io.vv1sion.exCombat.listener.DamageListener;
import github.io.vv1sion.exCombat.listener.DeathListener;
import github.io.vv1sion.exCombat.listener.MountListener;
import github.io.vv1sion.exCombat.listener.MoveListener;
import github.io.vv1sion.exCombat.listener.QuitListener;
import github.io.vv1sion.exCombat.listener.TeleportListener;
import github.io.vv1sion.exCombat.network.ProxyBridge;
import github.io.vv1sion.exCombat.placeholder.ExCombatExpansion;
import github.io.vv1sion.exCombat.safezone.ForceField;
import github.io.vv1sion.exCombat.safezone.SafezoneService;
import github.io.vv1sion.exCombat.text.Language;
import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class ExCombat extends JavaPlugin {

    private static final int BSTATS_PLUGIN_ID = 35350;

    private Language language;
    private CombatCache cache;
    private Runnable placeholderCleanup = () -> { };
    private ProxyBridge proxyBridge;
    private CombatService combatService;
    private SafezoneService safezoneService;
    private ForceField forceField;

    @Override
    public void onEnable() {
        ConfigUpdater.update(this, "config.yml");
        reloadConfig();

        language = new Language(this);
        cache = new CombatCache();
        proxyBridge = new ProxyBridge(this);
        combatService = new CombatService(this);
        getServer().getServicesManager().register(ExCombatApi.class, combatService, this, ServicePriority.Normal);
        safezoneService = new SafezoneService(this);
        forceField = new ForceField(this);

        getServer().getPluginManager().registerEvents(new DamageListener(this), this);
        getServer().getPluginManager().registerEvents(new MoveListener(this), this);
        getServer().getPluginManager().registerEvents(new TeleportListener(this), this);
        getServer().getPluginManager().registerEvents(new CommandListener(this), this);
        getServer().getPluginManager().registerEvents(new QuitListener(this), this);
        getServer().getPluginManager().registerEvents(new DeathListener(this), this);

        getServer().getPluginManager().registerEvents(new MountListener(this), this);

        ExCombatCommand exCombatCommand = new ExCombatCommand(this);
        var command = getCommand("excombat");
        if (command == null) {
            throw new IllegalStateException("Command 'excombat' is not declared in plugin.yml");
        }
        command.setExecutor(exCombatCommand);
        command.setTabCompleter(exCombatCommand);

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            registerPlaceholders();
        }

        new Metrics(this, BSTATS_PLUGIN_ID);
    }

    private void registerPlaceholders() {
        ExCombatExpansion expansion = new ExCombatExpansion(this);
        expansion.register();
        placeholderCleanup = expansion::unregister;
    }

    public void reload() {
        ConfigUpdater.update(this, "config.yml");
        reloadConfig();
        language.reload();
        combatService.reload();
        safezoneService.reload();
    }

    @Override
    public void onDisable() {
        placeholderCleanup.run();
        if (combatService != null) {
            combatService.clear();
        }
    }

    public Language getLanguage() {
        return language;
    }

    public CombatCache getCache() {
        return cache;
    }

    public ProxyBridge getProxyBridge() {
        return proxyBridge;
    }

    public CombatService getCombatService() {
        return combatService;
    }

    public SafezoneService getSafezoneService() {
        return safezoneService;
    }

    public ForceField getForceField() {
        return forceField;
    }
}
