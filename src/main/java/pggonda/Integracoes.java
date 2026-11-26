package pggonda;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class Integracoes {

    private static final List<String> CLASSES_API_CRATES = List.of(
            "su.nightexpress.excellentcrates.api.ExcellentCratesAPI",
            "su.nightexpress.excellentcrates.ExcellentCratesAPI"
    );

    private static final List<String> CLASSES_EVENTO_NCHAT = List.of(
            "com.nickuc.chat.api.events.PublicMessageEvent",
            "com.nickuc.chat.api.events.ProxyPublicMessageEvent"
    );

    private final PGGonda plugin;
    private Object economia;
    private Method depositar;
    private Object apiNChat;
    private Method mensagemVirtual;
    private Object canalNChat;
    private Object apiCrates;
    private Method gerenciadorChaves;
    private boolean vaultAtivo;
    private boolean nchatAtivo;
    private boolean cratesAtivo;
    private final List<Class<? extends Event>> eventosNChat = new java.util.ArrayList<>();

    public Integracoes(PGGonda plugin) {
        this.plugin = plugin;
    }

    public void carregar() {
        economia = null;
        depositar = null;
        apiNChat = null;
        mensagemVirtual = null;
        canalNChat = null;
        apiCrates = null;
        gerenciadorChaves = null;
        vaultAtivo = false;
        nchatAtivo = false;
        cratesAtivo = false;
        eventosNChat.clear();
        if (plugin.getConfiguracao().usarVault()) {
            carregarVault();
        }
        if (plugin.getConfiguracao().usarNChat()) {
            carregarNChat();
        }
        if (plugin.getConfiguracao().usarCrates()) {
            carregarCrates();
        }
    }

    private void carregarVault() {
        try {
            Class<?> classe = Class.forName("net.milkbowl.vault.economy.Economy");
            RegisteredServiceProvider<?> registro = Bukkit.getServicesManager().getRegistration(classe);
            if (registro == null || registro.getProvider() == null) {
                return;
            }
            economia = registro.getProvider();
            depositar = classe.getMethod("depositPlayer", OfflinePlayer.class, double.class);
            vaultAtivo = true;
            plugin.getLogger().info("Vault conectado.");
        } catch (ReflectiveOperationException | LinkageError erro) {
            vaultAtivo = false;
        }
    }

    private void carregarNChat() {
        try {
            Class<?> classe = Class.forName("com.nickuc.chat.api.nChatAPI");
            Object api = null;
            try {
                api = classe.getMethod("getApi").invoke(null);
            } catch (ReflectiveOperationException ignorado) {
                api = null;
            }
            if (api == null) {
                RegisteredServiceProvider<?> registro = Bukkit.getServicesManager().getRegistration(classe);
                if (registro != null) {
                    api = registro.getProvider();
                }
            }
            if (api == null) {
                return;
            }
            apiNChat = api;
            try {
                Object canais = classe.getMethod("getPublicChannels").invoke(api);
                if (canais instanceof Collection<?> colecao && !colecao.isEmpty()) {
                    canalNChat = colecao.iterator().next();
                }
            } catch (ReflectiveOperationException ignorado) {
                canalNChat = null;
            }
            for (Method metodo : classe.getMethods()) {
                Class<?>[] parametros = metodo.getParameterTypes();
                if (metodo.getName().equals("handleVirtualMessage") && parametros.length == 4
                        && parametros[2] == boolean.class && Consumer.class.isAssignableFrom(parametros[3])
                        && canalNChat != null && parametros[1].isInstance(canalNChat)) {
                    mensagemVirtual = metodo;
                    break;
                }
            }
            nchatAtivo = mensagemVirtual != null && canalNChat != null;
            for (String nome : CLASSES_EVENTO_NCHAT) {
                try {
                    Class<?> classeEvento = Class.forName(nome);
                    if (Event.class.isAssignableFrom(classeEvento)) {
                        eventosNChat.add(classeEvento.asSubclass(Event.class));
                    }
                } catch (ReflectiveOperationException | LinkageError ignorado) {
                    continue;
                }
            }
            if (nchatAtivo) {
                plugin.getLogger().info("nChat conectado.");
            }
        } catch (ReflectiveOperationException | LinkageError erro) {
            nchatAtivo = false;
        }
    }

    private void carregarCrates() {
        for (String nome : CLASSES_API_CRATES) {
            try {
                Class<?> classe = Class.forName(nome);
                Object api = null;
                try {
                    api = classe.getMethod("getApi").invoke(null);
                } catch (ReflectiveOperationException ignorado) {
                    api = null;
                }
                if (api == null) {
                    for (String campo : List.of("PLUGIN", "API", "INSTANCE")) {
                        try {
                            Field atributo = classe.getField(campo);
                            api = atributo.get(null);
                            if (api != null) {
                                break;
                            }
                        } catch (ReflectiveOperationException ignorado) {
                            continue;
                        }
                    }
                }
                if (api == null) {
                    RegisteredServiceProvider<?> registro = Bukkit.getServicesManager().getRegistration(classe);
                    if (registro != null) {
                        api = registro.getProvider();
                    }
                }
                if (api == null) {
                    continue;
                }
                for (Method metodo : api.getClass().getMethods()) {
                    if (metodo.getName().equals("getKeyManager") && metodo.getParameterCount() == 0) {
                        apiCrates = api;
                        gerenciadorChaves = metodo;
                        cratesAtivo = true;
                        plugin.getLogger().info("ExcellentCrates conectado.");
                        return;
                    }
                }
            } catch (ReflectiveOperationException | LinkageError erro) {
                continue;
            }
        }
    }

    public boolean pagar(Player jogador, double valor) {
        if (!vaultAtivo || economia == null || depositar == null || valor <= 0.0D) {
            return false;
        }
        try {
            Object resposta = depositar.invoke(economia, jogador, valor);
            if (resposta == null) {
                return true;
            }
            try {
                Object sucesso = resposta.getClass().getMethod("transactionSuccess").invoke(resposta);
                return sucesso instanceof Boolean ativo && ativo;
            } catch (ReflectiveOperationException erro) {
                return true;
            }
        } catch (ReflectiveOperationException erro) {
            return false;
        }
    }

    public boolean anunciar(String mensagem) {
        if (!plugin.getConfiguracao().nchatBroadcast() || !nchatAtivo) {
            return false;
        }
        try {
            mensagemVirtual.invoke(apiNChat, mensagem, canalNChat, true, null);
            return true;
        } catch (ReflectiveOperationException erro) {
            return false;
        }
    }

    public boolean darChave(Player jogador, String id, int quantidade) {
        if (!cratesAtivo || gerenciadorChaves == null || quantidade <= 0) {
            return false;
        }
        try {
            Object gerenciador = gerenciadorChaves.invoke(apiCrates);
            Method busca = metodo(gerenciador.getClass(), "getKeyById", 1);
            if (busca == null) {
                busca = metodo(gerenciador.getClass(), "getKey", 1);
            }
            if (busca == null) {
                return false;
            }
            Object chave = busca.invoke(gerenciador, id.toLowerCase(Locale.ROOT));
            if (chave == null) {
                return false;
            }
            Method entrega = metodo(gerenciador.getClass(), "giveKey", 3);
            if (entrega == null) {
                return false;
            }
            entrega.invoke(gerenciador, jogador, chave, quantidade);
            return true;
        } catch (ReflectiveOperationException erro) {
            return false;
        }
    }

    private Method metodo(Class<?> classe, String nome, int quantidade) {
        for (Method candidato : classe.getMethods()) {
            if (candidato.getName().equals(nome) && candidato.getParameterCount() == quantidade) {
                return candidato;
            }
        }
        return null;
    }

    public void comando(String comando) {
        CommandSender remetente = Bukkit.getConsoleSender();
        if (!Bukkit.dispatchCommand(remetente, comando)) {
            plugin.getLogger().warning("Comando de recompensa falhou: " + comando);
        }
    }

    public boolean temVault() {
        return vaultAtivo;
    }

    public boolean temNChat() {
        return nchatAtivo;
    }

    public boolean temCrates() {
        return cratesAtivo;
    }

    public List<Class<? extends Event>> eventosNChat() {
        return eventosNChat;
    }
}
