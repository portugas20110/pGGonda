package pggonda;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.Registry;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Recompensas {

    private final PGGonda plugin;
    private final List<Map<?, ?>> recompensas = new ArrayList<>();

    public Recompensas(PGGonda plugin) {
        this.plugin = plugin;
    }

    public void carregar() {
        recompensas.clear();
        File arquivo = new File(plugin.getDataFolder(), "recompensas.yml");
        if (!arquivo.exists()) {
            plugin.saveResource("recompensas.yml", false);
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(arquivo);
        for (Object entrada : yaml.getList("recompensas", new ArrayList<>())) {
            if (entrada instanceof Map<?, ?> mapa) {
                recompensas.add(mapa);
            }
        }
    }

    public void entregar(Player jogador) {
        boolean semEspaco = false;
        for (Map<?, ?> recompensa : recompensas) {
            String tipo = Texto.minusculas(texto(recompensa, "tipo", ""));
            if (usaInventario(tipo) && !temEspaco(jogador, recompensa, tipo)) {
                semEspaco = true;
                continue;
            }
            switch (tipo) {
                case "dinheiro", "money", "vault" -> dinheiro(jogador, recompensa);
                case "item", "itens", "itemstack" -> itens(jogador, recompensa.get("itens"));
                case "chave", "key", "keys" -> chave(jogador, recompensa);
                case "caixa", "crate", "caixaexcellent" -> caixa(jogador, recompensa);
                case "comando", "comandos", "command" -> comandos(jogador, recompensa.get("comandos"));
                default -> plugin.getLogger().warning("Tipo de recompensa desconhecido: " + tipo);
            }
        }
        String mensagem = semEspaco
                ? plugin.getConfiguracao().mensagemInventarioCheio()
                : plugin.getConfiguracao().mensagemRecompensa();
        jogador.sendMessage(Texto.cor(mensagem));
    }

    private boolean usaInventario(String tipo) {
        return tipo.equals("item") || tipo.equals("itens") || tipo.equals("itemstack")
                || tipo.equals("chave") || tipo.equals("key") || tipo.equals("keys")
                || tipo.equals("caixa") || tipo.equals("crate") || tipo.equals("caixaexcellent");
    }

    private boolean temEspaco(Player jogador, Map<?, ?> recompensa, String tipo) {
        int necessarios;
        if (tipo.equals("item") || tipo.equals("itens") || tipo.equals("itemstack")) {
            necessarios = recompensa.get("itens") instanceof List<?> lista ? Math.max(1, lista.size()) : 1;
        } else {
            necessarios = Math.max(1, inteiro(recompensa.get("quantidade"), 1));
        }
        int livres = 0;
        for (ItemStack slot : jogador.getInventory().getContents()) {
            if (slot == null || slot.getType() == Material.AIR) {
                livres++;
            }
        }
        return livres >= necessarios;
    }

    private void dinheiro(Player jogador, Map<?, ?> recompensa) {
        double quantidade = numero(recompensa.get("quantidade"), 0.0D);
        if (quantidade <= 0.0D) {
            return;
        }
        if (!plugin.getIntegracoes().pagar(jogador, quantidade)) {
            plugin.getLogger().warning("Vault indisponivel para pagar " + quantidade + " a " + jogador.getName() + ".");
        }
    }

    private void itens(Player jogador, Object bruto) {
        if (!(bruto instanceof List<?> lista)) {
            return;
        }
        for (Object entrada : lista) {
            if (!(entrada instanceof Map<?, ?> mapa)) {
                continue;
            }
            Material material = Material.matchMaterial(String.valueOf(mapa.get("material")));
            if (material == null) {
                plugin.getLogger().warning("Material invalido: " + mapa.get("material"));
                continue;
            }
            int quantidade = Math.max(1, inteiro(mapa.get("quantidade"), 1));
            ItemStack item = new ItemStack(material, quantidade);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                if (mapa.get("nome") != null) {
                    meta.displayName(Texto.cor(String.valueOf(mapa.get("nome"))));
                }
                if (mapa.get("lore") instanceof List<?> lore) {
                    meta.lore(lore.stream().map(linha -> Texto.cor(String.valueOf(linha))).toList());
                }
                if (mapa.get("encantamentos") instanceof Map<?, ?> encantamentos) {
                    for (Map.Entry<?, ?> encantamento : encantamentos.entrySet()) {
                        NamespacedKey chave = NamespacedKey.minecraft(String.valueOf(encantamento.getKey()).toLowerCase(Locale.ROOT));
                        Enchantment encanto = Registry.ENCHANTMENT.get(chave);
                        if (encanto != null) {
                            meta.addEnchant(encanto, Math.max(1, inteiro(encantamento.getValue(), 1)), true);
                        }
                    }
                }
                item.setItemMeta(meta);
            }
            for (ItemStack sobra : jogador.getInventory().addItem(item).values()) {
                jogador.getWorld().dropItemNaturally(jogador.getLocation(), sobra);
            }
        }
    }

    private void chave(Player jogador, Map<?, ?> recompensa) {
        String comando = texto(recompensa, "comando", plugin.getConfiguracao().comandoChave());
        if (comando.isBlank()) {
            return;
        }
        Map<String, Object> extras = new HashMap<>();
        extras.put("chave", texto(recompensa, "id", ""));
        extras.put("quantidade", Math.max(1, inteiro(recompensa.get("quantidade"), 1)));
        comando(jogador, comando, extras);
    }

    private void caixa(Player jogador, Map<?, ?> recompensa) {
        String comando = texto(recompensa, "comando", plugin.getConfiguracao().comandoCaixa());
        if (comando.isBlank()) {
            return;
        }
        Map<String, Object> extras = new HashMap<>();
        extras.put("caixa", texto(recompensa, "id", ""));
        extras.put("quantidade", Math.max(1, inteiro(recompensa.get("quantidade"), 1)));
        comando(jogador, comando, extras);
    }

    private void comandos(Player jogador, Object bruto) {
        if (!(bruto instanceof List<?> lista)) {
            return;
        }
        for (Object entrada : lista) {
            comando(jogador, String.valueOf(entrada), Map.of());
        }
    }

    private void comando(Player jogador, String modelo, Map<String, Object> extras) {
        Map<String, Object> valores = new HashMap<>(extras);
        valores.put("player", jogador.getName());
        valores.put("nome", jogador.getName());
        valores.put("uuid", jogador.getUniqueId().toString());
        String comando = Texto.substituir(modelo, valores).trim();
        if (comando.startsWith("/")) {
            comando = comando.substring(1);
        }
        if (!comando.isBlank()) {
            plugin.getIntegracoes().comando(comando);
        }
    }

    private String texto(Map<?, ?> mapa, String chave, String padrao) {
        Object valor = mapa.get(chave);
        return valor == null ? padrao : String.valueOf(valor);
    }

    private int inteiro(Object valor, int padrao) {
        if (valor instanceof Number numero) {
            return numero.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(valor));
        } catch (NumberFormatException erro) {
            return padrao;
        }
    }

    private double numero(Object valor, double padrao) {
        if (valor instanceof Number numero) {
            return numero.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(valor));
        } catch (NumberFormatException erro) {
            return padrao;
        }
    }
}
