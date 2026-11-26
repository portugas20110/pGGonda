package pggonda;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OuvinteChat implements Listener {

    private final PGGonda plugin;
    private final Map<UUID, String> ultimasMensagens = new ConcurrentHashMap<>();
    private final Map<UUID, Long> ultimosInstantes = new ConcurrentHashMap<>();

    public OuvinteChat(PGGonda plugin) {
        this.plugin = plugin;
        for (Class<? extends Event> classe : plugin.getIntegracoes().eventosNChat()) {
            Bukkit.getPluginManager().registerEvent(classe, this, EventPriority.NORMAL,
                    (ouvinte, evento) -> aoEventoNChat(evento), plugin);
        }
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void aoChat(AsyncChatEvent evento) {
        String mensagem = PlainTextComponentSerializer.plainText().serialize(evento.message());
        String colorida = processar(evento.getPlayer(), mensagem);
        if (colorida != null) {
            evento.message(Texto.cor(colorida));
        }
    }

    private void aoEventoNChat(Event evento) {
        if (!ehEventoNChat(evento)) {
            return;
        }
        if (evento instanceof Cancellable cancelavel && cancelavel.isCancelled()) {
            return;
        }
        try {
            Method metodoRemetente = evento.getClass().getMethod("getSender");
            Method metodoMensagem = evento.getClass().getMethod("getMessage");
            Object remetente = metodoRemetente.invoke(evento);
            Object mensagem = metodoMensagem.invoke(evento);
            if (remetente instanceof Player jogador && mensagem != null) {
                String colorida = processar(jogador, mensagem.toString());
                if (colorida != null) {
                    evento.getClass().getMethod("setMessage", String.class)
                            .invoke(evento, Texto.legado(Texto.cor(colorida)));
                }
            }
        } catch (ReflectiveOperationException ignorado) {
            return;
        }
    }

    private boolean ehEventoNChat(Event evento) {
        for (Class<? extends Event> classe : plugin.getIntegracoes().eventosNChat()) {
            if (classe.isInstance(evento)) {
                return true;
            }
        }
        return false;
    }

    private String processar(Player jogador, String mensagem) {
        if (!plugin.getOnda().estaAtivo()) {
            return null;
        }
        String texto = Texto.minusculas(Texto.limpo(mensagem)).replaceAll("\\s+", " ").trim();
        if (!ehGg(texto)) {
            return null;
        }
        long agora = System.currentTimeMillis();
        String anterior = ultimasMensagens.get(jogador.getUniqueId());
        Long instante = ultimosInstantes.get(jogador.getUniqueId());
        if (texto.equals(anterior) && instante != null && agora - instante < 1200L) {
            return null;
        }
        ultimasMensagens.put(jogador.getUniqueId(), texto);
        ultimosInstantes.put(jogador.getUniqueId(), agora);
        Bukkit.getScheduler().runTask(plugin, () -> plugin.getOnda().registrarGg(jogador));
        return colorir(mensagem, Texto.corJogador(jogador.getUniqueId(), plugin.getConfiguracao().cores()));
    }

    private String colorir(String mensagem, String hex) {
        String resultado = mensagem;
        for (String palavra : plugin.getConfiguracao().palavras()) {
            if (palavra.isBlank()) {
                continue;
            }
            Matcher correspondencia = Pattern.compile("(?i)\\b(" + Pattern.quote(palavra) + ")\\b").matcher(resultado);
            StringBuffer substituido = new StringBuffer();
            while (correspondencia.find()) {
                correspondencia.appendReplacement(substituido,
                        Matcher.quoteReplacement("&#" + hex + correspondencia.group(1)));
            }
            correspondencia.appendTail(substituido);
            resultado = substituido.toString();
        }
        return resultado;
    }

    private boolean ehGg(String texto) {
        if (plugin.getConfiguracao().palavras().contains(texto)) {
            return true;
        }
        for (String parte : texto.split("[^a-z0-9]+")) {
            if (!parte.isEmpty() && plugin.getConfiguracao().palavras().contains(parte)) {
                return true;
            }
        }
        return false;
    }
}
