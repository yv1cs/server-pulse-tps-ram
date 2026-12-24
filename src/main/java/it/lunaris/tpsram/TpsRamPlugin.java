package it.lunaris.tpsram;

import it.lunaris.tpsram.command.BarCommand;
import it.lunaris.tpsram.listener.PlayerListener;
import it.lunaris.tpsram.manager.BarManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class TpsRamPlugin extends JavaPlugin {

    private BarManager barManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        barManager = new BarManager(this);

        registerCommand("bartps", BarManager.BarType.TPS);
        registerCommand("barram", BarManager.BarType.RAM);
        getServer().getPluginManager().registerEvents(new PlayerListener(barManager), this);
        barManager.start();
    }

    @Override
    public void onDisable() {
        if (barManager != null) {
            barManager.shutdown();
        }
    }

    private void registerCommand(String name, BarManager.BarType type) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            throw new IllegalStateException("Comando /" + name + " non definito in plugin.yml");
        }
        BarCommand executor = new BarCommand(barManager, type);
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }
}
