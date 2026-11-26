package pggonda;

import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class Configuracao {

    private static final Pattern HEX = Pattern.compile("(?i)^#?[0-9a-f]{6}$");

    private final PGGonda plugin;
    private int duracaoSegundos;
    private int cooldownSegundos;
    private String titulo;
    private String subtitulo;
    private List<String> cores;
    private int atualizarTicks;
    private boolean usarTitulo;
    private boolean usarActionBar;
    private Sound somInicio;
    private Sound somGg;
    private Sound somFim;
    private boolean usarNChat;
    private List<String> palavras;
    private List<String> mensagensInicio;
    private List<String> mensagensFim;
    private String mensagemParticipante;
    private String mensagemRecompensa;
    private String mensagemInventarioCheio;
    private String mensagemSemPermissao;
    private String mensagemOndaAtiva;
    private String mensagemCooldown;
    private String mensagemIniciada;
    private String mensagemParada;
    private String mensagemRecarregado;
    private String mensagemStatus;
    private List<String> mensagemAjuda;
    private boolean usarVault;
    private boolean nchatBroadcast;
    private boolean usarCrates;
    private String comandoChave;
    private String comandoCaixa;

    public Configuracao(PGGonda plugin) {
        this.plugin = plugin;
    }

    public void carregar() {
        FileConfiguration config = plugin.getConfig();
        duracaoSegundos = Math.max(1, config.getInt("evento.duracao-segundos", 60));
        cooldownSegundos = Math.max(0, config.getInt("evento.cooldown-segundos", 30));
        titulo = config.getString("evento.titulo", "<b><gradient:#E7E1E1:#555555>ONDA GG</gradient></b>");
        subtitulo = config.getString("evento.subtitulo", "<gradient:#FFE600:#39FF14>FALE GG PARA GANHAR UMA RECOMPENSA</gradient>");
        cores = new ArrayList<>();
        for (String cor : config.getStringList("evento.cores-arco-iris")) {
            if (HEX.matcher(cor).matches()) {
                cores.add(cor.startsWith("#") ? cor : "#" + cor);
            }
        }
        if (cores.isEmpty()) {
            cores = List.of("#FF2D2D", "#FFE600", "#39FF14", "#00E5FF", "#2D6BFF", "#B026FF");
        }
        atualizarTicks = Math.max(1, config.getInt("evento.atualizar-a-cada-ticks", 2));
        usarTitulo = config.getBoolean("evento.usar-titulo", true);
        usarActionBar = config.getBoolean("evento.usar-actionbar", true);
        somInicio = som(config.getString("evento.som-inicio", "ENTITY_ENDER_DRAGON_GROWL"));
        somGg = som(config.getString("evento.som-gg", "ENTITY_PLAYER_LEVELUP"));
        somFim = som(config.getString("evento.som-fim", "ENTITY_FIREWORK_ROCKET_BLAST"));
        usarNChat = config.getBoolean("chat.usar-nchat", true);
        palavras = new ArrayList<>();
        for (String palavra : config.getStringList("chat.palavras")) {
            if (!palavra.trim().isEmpty()) {
                palavras.add(Texto.minusculas(Texto.limpo(palavra)));
            }
        }
        if (palavras.isEmpty()) {
            palavras.add("gg");
        }
        mensagensInicio = config.getStringList("chat.mensagem-inicio");
        mensagensFim = config.getStringList("chat.mensagem-fim");
        mensagemParticipante = config.getString("chat.mensagem-participante", "&aGG registrado! Você receberá a recompensa quando a onda acabar.");
        mensagemRecompensa = config.getString("chat.mensagem-recompensa", "&aVocê recebeu a recompensa da Onda GG!");
        mensagemInventarioCheio = config.getString("chat.mensagem-inventario-cheio", "&cSeu inventário está cheio! Você não recebeu a recompensa da Onda GG.");
        mensagemSemPermissao = config.getString("chat.mensagem-sem-permissao", "&cSem permissão.");
        mensagemOndaAtiva = config.getString("chat.mensagem-onda-ativa", "&cA Onda GG já está ativa.");
        mensagemCooldown = config.getString("chat.mensagem-cooldown", "&eAguarde %tempo%s.");
        mensagemIniciada = config.getString("chat.mensagem-iniciada", "&aOnda GG iniciada.");
        mensagemParada = config.getString("chat.mensagem-parada", "&eOnda GG encerrada.");
        mensagemRecarregado = config.getString("chat.mensagem-recarregado", "&aConfiguração recarregada.");
        mensagemStatus = config.getString("chat.mensagem-status", "&7Onda GG: %estado%");
        mensagemAjuda = config.getStringList("chat.mensagem-ajuda");
        usarVault = config.getBoolean("integracoes.vault", true);
        nchatBroadcast = config.getBoolean("integracoes.nchat-broadcast", false);
        usarCrates = config.getBoolean("integracoes.excellentcrates", true);
        comandoChave = config.getString("integracoes.comando-chave", "excellentcrates:key give %player% comum 1");
        comandoCaixa = config.getString("integracoes.comando-caixa", "crates give %player% %caixa% %quantidade%");
    }

    private Sound som(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return null;
        }
        try {
            return Sound.valueOf(nome.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException erro) {
            return null;
        }
    }

    public int duracaoSegundos() {
        return duracaoSegundos;
    }

    public int cooldownSegundos() {
        return cooldownSegundos;
    }

    public String titulo() {
        return titulo;
    }

    public String subtitulo() {
        return subtitulo;
    }

    public List<String> cores() {
        return cores;
    }

    public int atualizarTicks() {
        return atualizarTicks;
    }

    public boolean usarTitulo() {
        return usarTitulo;
    }

    public boolean usarActionBar() {
        return usarActionBar;
    }

    public Sound somInicio() {
        return somInicio;
    }

    public Sound somGg() {
        return somGg;
    }

    public Sound somFim() {
        return somFim;
    }

    public boolean usarNChat() {
        return usarNChat;
    }

    public List<String> palavras() {
        return palavras;
    }

    public List<String> mensagensInicio() {
        return mensagensInicio;
    }

    public List<String> mensagensFim() {
        return mensagensFim;
    }

    public String mensagemParticipante() {
        return mensagemParticipante;
    }

    public String mensagemRecompensa() {
        return mensagemRecompensa;
    }

    public String mensagemInventarioCheio() {
        return mensagemInventarioCheio;
    }

    public String mensagemSemPermissao() {
        return mensagemSemPermissao;
    }

    public String mensagemOndaAtiva() {
        return mensagemOndaAtiva;
    }

    public String mensagemCooldown() {
        return mensagemCooldown;
    }

    public String mensagemIniciada() {
        return mensagemIniciada;
    }

    public String mensagemParada() {
        return mensagemParada;
    }

    public String mensagemRecarregado() {
        return mensagemRecarregado;
    }

    public String mensagemStatus() {
        return mensagemStatus;
    }

    public List<String> mensagemAjuda() {
        return mensagemAjuda;
    }

    public boolean usarVault() {
        return usarVault;
    }

    public boolean nchatBroadcast() {
        return nchatBroadcast;
    }

    public boolean usarCrates() {
        return usarCrates;
    }

    public String comandoChave() {
        return comandoChave;
    }

    public String comandoCaixa() {
        return comandoCaixa;
    }
}
