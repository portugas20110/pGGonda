package pggonda;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class OuvinteJogador implements Listener {

    private final PGGonda plugin;

    public OuvinteJogador(PGGonda plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void aoEntrar(PlayerJoinEvent evento) {
        Player jogador = evento.getPlayer();
        plugin.getOnda().aoEntrar(jogador);
    }
}
