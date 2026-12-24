package it.lunaris.tpsram.command;

import it.lunaris.tpsram.manager.BarManager;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class BarCommand implements CommandExecutor, TabCompleter {

    private final BarManager barManager;
    private final BarManager.BarType type;

    public BarCommand(BarManager barManager, BarManager.BarType type) {
        this.barManager = barManager;
        this.type = type;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Questo comando può essere usato solo da un giocatore.");
            return true;
        }

        boolean enabled = barManager.toggle(player, type);
        if (enabled) {
            player.sendMessage(type == BarManager.BarType.TPS
                    ? "§aBossbar TPS attivata. Usa /bartps di nuovo per nasconderla."
                    : "§aBossbar RAM attivata. Usa /barram di nuovo per nasconderla.");
        } else {
            player.sendMessage("§eBossbar nascosta.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {
        return List.of();
    }
}
