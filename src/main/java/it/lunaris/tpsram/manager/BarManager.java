package it.lunaris.tpsram.manager;

import it.lunaris.tpsram.TpsRamPlugin;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

public final class BarManager {

    private final TpsRamPlugin plugin;
    private final Map<UUID, ActiveBar> activeBars = new HashMap<>();
    private BukkitTask updateTask;

    public BarManager(TpsRamPlugin plugin) {
        this.plugin = plugin;
    }

    public void start() {
        long interval = Math.max(1L, plugin.getConfig().getLong("update-interval-ticks", 20L));
        updateTask = Bukkit.getScheduler().runTaskTimer(plugin, this::updateBars, 0L, interval);
    }

    public boolean toggle(Player player, BarType type) {
        ActiveBar current = activeBars.get(player.getUniqueId());
        if (current != null && current.type == type) {
            remove(player.getUniqueId());
            return false;
        }

        if (current != null) {
            current.bar.removePlayer(player);
        }

        BossBar bar = Bukkit.createBossBar("", BarColor.GREEN, BarStyle.SOLID);
        bar.addPlayer(player);
        activeBars.put(player.getUniqueId(), new ActiveBar(type, bar));
        update(type, bar);
        return true;
    }

    public void remove(UUID playerId) {
        ActiveBar activeBar = activeBars.remove(playerId);
        if (activeBar != null) {
            activeBar.bar.removeAll();
        }
    }

    public void shutdown() {
        if (updateTask != null) {
            updateTask.cancel();
        }
        for (ActiveBar activeBar : activeBars.values()) {
            activeBar.bar.removeAll();
        }
        activeBars.clear();
    }

    private void updateBars() {
        for (Map.Entry<UUID, ActiveBar> entry : activeBars.entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null || !player.isOnline()) {
                entry.getValue().bar.removeAll();
                continue;
            }
            update(entry.getValue().type, entry.getValue().bar);
        }
        activeBars.entrySet().removeIf(entry -> Bukkit.getPlayer(entry.getKey()) == null);
    }

    private void update(BarType type, BossBar bar) {
        if (type == BarType.TPS) {
            updateTps(bar);
        } else {
            updateRam(bar);
        }
    }

    private void updateTps(BossBar bar) {
        double[] recentTps = Bukkit.getServer().getTPS();
        double tps = Math.max(0.0, recentTps[0]);
        double yellowAt = plugin.getConfig().getDouble("tps.yellow-at", 15.0);
        double greenAt = plugin.getConfig().getDouble("tps.green-at", 18.0);

        bar.setTitle(String.format(Locale.ROOT, "§fTPS: §e%.2f§7/20", tps));
        bar.setProgress(clamp(tps / 20.0));
        bar.setColor(tps >= greenAt
                ? BarColor.GREEN
                : tps >= yellowAt ? BarColor.YELLOW : BarColor.RED);
    }

    private void updateRam(BossBar bar) {
        Runtime runtime = Runtime.getRuntime();
        long maxBytes = runtime.maxMemory();
        long usedBytes = runtime.totalMemory() - runtime.freeMemory();
        double usedPercent = maxBytes <= 0L ? 0.0 : usedBytes * 100.0 / maxBytes;
        double yellowAt = plugin.getConfig().getDouble("ram.yellow-at-percent", 70.0);
        double redAt = plugin.getConfig().getDouble("ram.red-at-percent", 85.0);

        bar.setTitle(String.format(
                Locale.ROOT,
                "§fRAM: §e%s§7/§e%s MB §7(%.1f%%)",
                toMegabytes(usedBytes),
                toMegabytes(maxBytes),
                usedPercent
        ));
        bar.setProgress(clamp(usedPercent / 100.0));
        bar.setColor(usedPercent >= redAt
                ? BarColor.RED
                : usedPercent >= yellowAt ? BarColor.YELLOW : BarColor.GREEN);
    }

    private String toMegabytes(long bytes) {
        return String.format(Locale.ROOT, "%.0f", bytes / (1024.0 * 1024.0));
    }

    private double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    public enum BarType {
        TPS,
        RAM
    }

    private static final class ActiveBar {
        private final BarType type;
        private final BossBar bar;

        private ActiveBar(BarType type, BossBar bar) {
            this.type = type;
            this.bar = bar;
        }
    }
}
