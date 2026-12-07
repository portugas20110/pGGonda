package pggonda;

import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class Configuracao {

    private static final Pattern HEX = Pattern.compile("(?i)^#?[0-9a-f]{6}$");

    private final PGGonda plugin;
    private String idioma;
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
    private String estadoAtiva;
    private String estadoDesligada;
    private String estadoParada;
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
        idioma = config.getString("idioma", "en").trim().toLowerCase(Locale.ROOT);
        duracaoSegundos = Math.max(1, config.getInt("evento.duracao-segundos", 60));
        cooldownSegundos = Math.max(0, config.getInt("evento.cooldown-segundos", 30));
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
        usarVault = config.getBoolean("integracoes.vault", true);
        nchatBroadcast = config.getBoolean("integracoes.nchat-broadcast", false);
        usarCrates = config.getBoolean("integracoes.excellentcrates", true);
        comandoChave = config.getString("integracoes.comando-chave", "excellentcrates:key give %player% comum 1");
        comandoCaixa = config.getString("integracoes.comando-caixa", "crates give %player% %caixa% %quantidade%");
        carregarMensagens();
    }

    private void carregarMensagens() {
        File arquivo = new File(plugin.getDataFolder(), "menssage.yml");
        if (!arquivo.exists()) {
            plugin.saveResource("menssage.yml", false);
        }
        FileConfiguration mensagens = YamlConfiguration.loadConfiguration(arquivo);
        String secao = idioma.startsWith("pt") ? "pt_br" : "en";
        ConfigurationSection m = mensagens.getConfigurationSection(secao);
        if (m == null) {
            m = mensagens.getConfigurationSection("en");
        }
        if (m == null) {
            m = new YamlConfiguration();
        }
        titulo = m.getString("titulo", "<b><gradient:#E7E1E1:#555555>GG WAVE</gradient></b>");
        subtitulo = m.getString("subtitulo", "<gradient:#FFE600:#39FF14>TYPE GG TO WIN A REWARD</gradient>");
        mensagensInicio = m.getStringList("mensagem-inicio");
        if (mensagensInicio.isEmpty()) {
            mensagensInicio = List.of("&c&lGG WAVE &7started! &fType &a&lGG &fto win a reward.");
        }
        mensagensFim = m.getStringList("mensagem-fim");
        if (mensagensFim.isEmpty()) {
            mensagensFim = List.of("&c&lGG WAVE &7ended! &a%participantes% &7players participated.");
        }
        mensagemParticipante = m.getString("mensagem-participante", "&aGG registered! You will receive your reward when the wave ends.");
        mensagemRecompensa = m.getString("mensagem-recompensa", "&aYou received the GG Wave reward!");
        mensagemInventarioCheio = m.getString("mensagem-inventario-cheio", "&cYour inventory is full! You did not receive the GG Wave reward.");
        mensagemSemPermissao = m.getString("mensagem-sem-permissao", "&cYou do not have permission for this.");
        mensagemOndaAtiva = m.getString("mensagem-onda-ativa", "&cA GG Wave is already active.");
        mensagemCooldown = m.getString("mensagem-cooldown", "&eWait &a%tempo%s &ebefore starting another GG Wave.");
        mensagemIniciada = m.getString("mensagem-iniciada", "&aGG Wave started by &f%player%&a.");
        mensagemParada = m.getString("mensagem-parada", "&eGG Wave ended by &f%player%&e.");
        mensagemRecarregado = m.getString("mensagem-recarregado", "&aConfiguration reloaded.");
        mensagemStatus = m.getString("mensagem-status", "&7GG Wave: %estado% &7| Participants: &a%participantes%");
        mensagemAjuda = m.getStringList("mensagem-ajuda");
        if (mensagemAjuda.isEmpty()) {
            mensagemAjuda = List.of("&e/ggwave &7- start the GG Wave", "&e/ggwave stop &7- end the GG Wave and deliver rewards", "&e/ggwave reload &7- reload files", "&e/ggwave status &7- show current status", "&e/ggwave help &7- show this help");
        }
        estadoAtiva = m.getString("estado-ativa", "&aactive");
        estadoDesligada = m.getString("estado-desligada", "&cinactive");
        estadoParada = m.getString("estado-parada", "&cstopped");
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

    public String idioma() {
        return idioma;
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

    public String estadoAtiva() {
        return estadoAtiva;
    }

    public String estadoDesligada() {
        return estadoDesligada;
    }

    public String estadoParada() {
        return estadoParada;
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
