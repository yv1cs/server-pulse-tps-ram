package it.lunaris.tpsram.listener;

import it.lunaris.tpsram.manager.BarManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerListener implements Listener {

    private final BarManager barManager;

    public PlayerListener(BarManager barManager) {
        this.barManager = barManager;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        barManager.remove(event.getPlayer().getUniqueId());
    }
}
