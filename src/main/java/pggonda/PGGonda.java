package pggonda;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;

public class PGGonda extends JavaPlugin {

    private static PGGonda instancia;
    private Configuracao configuracao;
    private Integracoes integracoes;
    private Recompensas recompensas;
    private Onda onda;

    @Override
    public void onEnable() {
        instancia = this;
        getDataFolder().mkdirs();
        saveDefaultConfig();
        configuracao = new Configuracao(this);
        configuracao.carregar();
        integracoes = new Integracoes(this);
        integracoes.carregar();
        recompensas = new Recompensas(this);
        recompensas.carregar();
        onda = new Onda(this);
        onda.iniciar();
        Bukkit.getPluginManager().registerEvents(new OuvinteChat(this), this);
        Bukkit.getPluginManager().registerEvents(new OuvinteJogador(this), this);
        ComandoGG comando = new ComandoGG(this);
        if (getCommand("ggwave") != null) {
            getCommand("ggwave").setExecutor(comando);
            getCommand("ggwave").setTabCompleter(comando);
        }
        getLogger().info("pGGonda ativado.");
    }

    @Override
    public void onDisable() {
        if (onda != null) {
            onda.parar();
        }
        instancia = null;
    }

    public void recarregar() {
        reloadConfig();
        configuracao.carregar();
        integracoes.carregar();
        recompensas.carregar();
    }

    public void anunciar(List<String> mensagens, Map<String, Object> valores) {
        for (String modelo : mensagens) {
            Component componente = Texto.cor(Texto.substituir(modelo, valores));
            if (!integracoes.anunciar(Texto.legado(componente))) {
                Bukkit.broadcast(componente);
            }
        }
    }

    public void enviar(CommandSender destinatario, String modelo, Map<String, Object> valores) {
        if (modelo == null || modelo.isBlank()) {
            return;
        }
        if (destinatario != null) {
            destinatario.sendMessage(Texto.cor(Texto.substituir(modelo, valores)));
        }
    }

    public static PGGonda getInstancia() {
        return instancia;
    }

    public Configuracao getConfiguracao() {
        return configuracao;
    }

    public Integracoes getIntegracoes() {
        return integracoes;
    }

    public Recompensas getRecompensas() {
        return recompensas;
    }

    public Onda getOnda() {
        return onda;
    }
}
