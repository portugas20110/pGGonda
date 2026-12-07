package pggonda;

import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class Onda {

    private final PGGonda plugin;
    private final Set<UUID> participantes = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Integer> pendentes = new ConcurrentHashMap<>();
    private boolean ativo;
    private long fimMs;
    private long proximoInicioMs;
    private long duracaoMs;
    private int ticks;
    private BukkitTask tarefa;

    public Onda(PGGonda plugin) {
        this.plugin = plugin;
    }

    public void iniciar() {
        tarefa = Bukkit.getScheduler().runTaskTimer(plugin, this::animar, 1L, 1L);
    }

    public void parar() {
        if (tarefa != null) {
            tarefa.cancel();
            tarefa = null;
        }
        ativo = false;
        participantes.clear();
    }

    public void iniciarOnda(CommandSender origem) {
        if (ativo) {
            plugin.enviar(origem, plugin.getConfiguracao().mensagemOndaAtiva(), Map.of());
            return;
        }
        long agora = System.currentTimeMillis();
        if (agora < proximoInicioMs) {
            long espera = (long) Math.ceil((proximoInicioMs - agora) / 1000.0D);
            plugin.enviar(origem, plugin.getConfiguracao().mensagemCooldown(), Map.of("tempo", espera));
            return;
        }
        Configuracao config = plugin.getConfiguracao();
        duracaoMs = Math.max(1L, config.duracaoSegundos()) * 1000L;
        fimMs = agora + duracaoMs;
        ticks = 0;
        participantes.clear();
        ativo = true;
        if (config.usarTitulo()) {
            Title titulo = Title.title(
                    Texto.arcoIris(config.titulo(), config.cores(), 0L),
                    Texto.arcoIris(config.subtitulo(), config.cores(), 4L),
                    Title.Times.times(Duration.ofMillis(200), Duration.ofMillis(2200), Duration.ofMillis(600))
            );
            for (Player jogador : Bukkit.getOnlinePlayers()) {
                jogador.showTitle(titulo);
            }
        }
        plugin.anunciar(config.mensagensInicio(), Map.of("tempo", config.duracaoSegundos(), "participantes", 0));
        tocar(config.somInicio());
    }

    public void encerrarOnda(CommandSender origem) {
        if (!ativo) {
            plugin.enviar(origem, plugin.getConfiguracao().mensagemStatus(), Map.of(
                    "estado", plugin.getConfiguracao().estadoParada(),
                    "participantes", participantes.size()
            ));
            return;
        }
        plugin.enviar(origem, plugin.getConfiguracao().mensagemParada(), Map.of("player", nome(origem)));
        finalizar();
    }

    public void registrarGg(Player jogador) {
        if (!ativo) {
            return;
        }
        if (!participantes.add(jogador.getUniqueId())) {
            return;
        }
        String modelo = Texto.limpo(plugin.getConfiguracao().mensagemParticipante());
        String mensagem = Texto.substituir(modelo, Map.of("player", jogador.getName()));
        jogador.sendMessage(Texto.cor("&#" + Texto.corJogador(jogador.getUniqueId(), plugin.getConfiguracao().cores()) + mensagem));
        if (plugin.getConfiguracao().somGg() != null) {
            jogador.playSound(jogador.getLocation(), plugin.getConfiguracao().somGg(), 1.0F, 1.0F);
        }
    }

    private void animar() {
        if (!ativo) {
            return;
        }
        long agora = System.currentTimeMillis();
        if (agora >= fimMs) {
            finalizar();
            return;
        }
        ticks++;
        Configuracao config = plugin.getConfiguracao();
        if (ticks % config.atualizarTicks() != 0L) {
            return;
        }
        long restante = (long) Math.ceil((fimMs - agora) / 1000.0D);
        if (config.usarActionBar()) {
            String rodape = config.subtitulo() + " &8| &aGG: " + participantes.size() + " &8| &e" + restante + "s";
            for (Player jogador : Bukkit.getOnlinePlayers()) {
                jogador.sendActionBar(Texto.arcoIris(Texto.limpo(rodape), config.cores(), ticks / 2L));
            }
        }
    }

    private void finalizar() {
        if (!ativo) {
            return;
        }
        ativo = false;
        Set<UUID> participantesFinais = Set.copyOf(participantes);
        participantes.clear();
        proximoInicioMs = System.currentTimeMillis() + Math.max(0L, plugin.getConfiguracao().cooldownSegundos()) * 1000L;
        for (UUID id : participantesFinais) {
            Player jogador = Bukkit.getPlayer(id);
            if (jogador != null && jogador.isOnline()) {
                plugin.getRecompensas().entregar(jogador);
            } else {
                pendentes.merge(id, 1, Integer::sum);
            }
        }
        plugin.anunciar(plugin.getConfiguracao().mensagensFim(), Map.of(
                "participantes", participantesFinais.size(),
                "tempo", plugin.getConfiguracao().duracaoSegundos()
        ));
        tocar(plugin.getConfiguracao().somFim());
    }

    public void aoEntrar(Player jogador) {
        Integer quantidade = pendentes.remove(jogador.getUniqueId());
        if (quantidade != null) {
            for (int indice = 0; indice < quantidade; indice++) {
                plugin.getRecompensas().entregar(jogador);
            }
        }
    }

    private void tocar(org.bukkit.Sound som) {
        if (som == null) {
            return;
        }
        for (Player jogador : Bukkit.getOnlinePlayers()) {
            jogador.playSound(jogador.getLocation(), som, 1.0F, 1.0F);
        }
    }

    private String nome(CommandSender origem) {
        return origem instanceof Player jogador ? jogador.getName() : "Console";
    }

    public boolean estaAtivo() {
        return ativo;
    }

    public int participantes() {
        return participantes.size();
    }

    public long tempoRestante() {
        return ativo ? Math.max(0L, (long) Math.ceil((fimMs - System.currentTimeMillis()) / 1000.0D)) : 0L;
    }

    public long cooldownRestante() {
        return Math.max(0L, (long) Math.ceil((proximoInicioMs - System.currentTimeMillis()) / 1000.0D));
    }
}
