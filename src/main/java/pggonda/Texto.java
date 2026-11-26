package pggonda;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

public final class Texto {

    private static final MiniMessage MINI = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer AMPERSAND = LegacyComponentSerializer.builder().character('&').hexColors().build();
    private static final LegacyComponentSerializer SECTION = LegacyComponentSerializer.builder().character('§').hexColors().build();
    private static final Pattern TAG_MINI = Pattern.compile("(?s)<[A-Za-z#][^>]*>");
    private static final Pattern FORMATACAO = Pattern.compile("(?is)<[A-Za-z#][^>]*>|&#[0-9a-fA-F]{6}|&[0-9a-fk-or]|§[0-9a-fk-or]");
    private static final Pattern CORES = Pattern.compile("(?i)<[^>]+>|&#[0-9a-f]{6}|&[0-9a-fk-or]|§x(?:§[0-9a-f]){6}|§[0-9a-fk-or]|#[0-9a-f]{6}");
    private static final Pattern LEGADO = Pattern.compile("(?i)&[0-9a-fk-or]|§[0-9a-fk-or]");
    private static final Pattern NEGRITO = Pattern.compile("(?i)&l|§l|<b>");

    private Texto() {
    }

    public static Component cor(String texto) {
        if (texto == null) {
            return Component.empty();
        }
        if (TAG_MINI.matcher(texto).find()) {
            try {
                return MINI.deserialize(texto);
            } catch (RuntimeException erro) {
                return AMPERSAND.deserialize(texto);
            }
        }
        return AMPERSAND.deserialize(texto);
    }

    public static boolean temFormatacao(String texto) {
        return texto != null && FORMATACAO.matcher(texto).find();
    }

    public static String legado(Component componente) {
        return SECTION.serialize(componente);
    }

    public static String limpo(String texto) {
        if (texto == null) {
            return "";
        }
        return CORES.matcher(texto).replaceAll("").trim();
    }

    public static String substituir(String texto, Map<String, Object> valores) {
        if (texto == null) {
            return "";
        }
        String resultado = texto;
        for (Map.Entry<String, Object> entrada : valores.entrySet()) {
            resultado = resultado.replace("%" + entrada.getKey() + "%", String.valueOf(entrada.getValue()));
        }
        return resultado;
    }

    public static Component arcoIris(String texto, List<String> cores, long deslocamento) {
        if (texto == null || texto.isEmpty()) {
            return cor(texto);
        }
        if (TAG_MINI.matcher(texto).find() || texto.contains("&#")) {
            return cor(texto);
        }
        if (cores.isEmpty()) {
            return cor(texto);
        }
        boolean legado = LEGADO.matcher(texto).find();
        boolean negrito = NEGRITO.matcher(texto).find();
        String limpo = legado ? CORES.matcher(texto).replaceAll("") : texto;
        Component resultado = gradiente(limpo, cores, deslocamento);
        return negrito ? resultado.decoration(TextDecoration.BOLD, TextDecoration.State.TRUE) : resultado;
    }

    private static Component gradiente(String texto, List<String> cores, long deslocamento) {
        TextComponent.Builder construtor = Component.text();
        int[] anterior = rgb(cores.get(0));
        for (int indice = 0; indice < texto.length(); indice++) {
            long posicao = (indice + deslocamento) % ((long) cores.size() * 8L);
            int atual = (int) (posicao / 8L);
            double proporcao = (posicao % 8L) / 8.0D;
            int[] proximo = rgb(cores.get((atual + 1) % cores.size()));
            int misturado = misturar(anterior, proximo, proporcao);
            construtor.append(Component.text(String.valueOf(texto.charAt(indice))).color(TextColor.color(misturado)));
            anterior = proximo;
        }
        return construtor.build();
    }

    private static int[] rgb(String hexadecimal) {
        String valor = hexadecimal.replace("#", "");
        return new int[]{
                Integer.parseInt(valor.substring(0, 2), 16),
                Integer.parseInt(valor.substring(2, 4), 16),
                Integer.parseInt(valor.substring(4, 6), 16)
        };
    }

    private static int misturar(int[] inicio, int[] fim, double proporcao) {
        int vermelho = (int) Math.round(inicio[0] + (fim[0] - inicio[0]) * proporcao);
        int verde = (int) Math.round(inicio[1] + (fim[1] - inicio[1]) * proporcao);
        int azul = (int) Math.round(inicio[2] + (fim[2] - inicio[2]) * proporcao);
        return (vermelho << 16) | (verde << 8) | azul;
    }

    public static String corJogador(UUID id, List<String> cores) {
        if (cores.isEmpty()) {
            return "FFFFFF";
        }
        return cores.get(Math.floorMod(id.hashCode(), cores.size())).replace("#", "");
    }

    public static String minusculas(String texto) {
        return texto.toLowerCase(Locale.ROOT);
    }
}
