package pggonda;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ComandoGG implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMANDOS = List.of("parar", "recarregar", "status", "ajuda");

    private final PGGonda plugin;

    public ComandoGG(PGGonda plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender remetente, Command comando, String rotulo, String[] argumentos) {
        Configuracao config = plugin.getConfiguracao();
        if (argumentos.length == 0) {
            if (!remetente.hasPermission("pggonda.start") && !remetente.hasPermission("pggonda.admin")) {
                plugin.enviar(remetente, config.mensagemSemPermissao(), Map.of());
                return true;
            }
            plugin.getOnda().iniciarOnda(remetente);
            return true;
        }
        String subcomando = argumentos[0].toLowerCase(Locale.ROOT);
        if (subcomando.equals("ajuda")) {
            for (String linha : config.mensagemAjuda()) {
                plugin.enviar(remetente, linha, Map.of());
            }
            return true;
        }
        if (!remetente.hasPermission("pggonda.admin")) {
            plugin.enviar(remetente, config.mensagemSemPermissao(), Map.of());
            return true;
        }
        switch (subcomando) {
            case "parar" -> plugin.getOnda().encerrarOnda(remetente);
            case "recarregar" -> {
                plugin.recarregar();
                plugin.enviar(remetente, config.mensagemRecarregado(), Map.of());
            }
            case "status" -> plugin.enviar(remetente, config.mensagemStatus(), Map.of(
                    "estado", plugin.getOnda().estaAtivo() ? config.estadoAtiva() : config.estadoDesligada(),
                    "participantes", plugin.getOnda().participantes()
            ));
            default -> {
                for (String linha : config.mensagemAjuda()) {
                    plugin.enviar(remetente, linha, Map.of());
                }
            }
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender remetente, Command comando, String rotulo, String[] argumentos) {
        if (argumentos.length != 1) {
            return List.of();
        }
        return SUBCOMANDOS.stream()
                .filter(opcao -> opcao.startsWith(argumentos[0].toLowerCase(Locale.ROOT)))
                .toList();
    }
}
