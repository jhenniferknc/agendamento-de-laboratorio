package ifpb.edu.br.main.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class Json {
    private Json() {
    }

    static Object ler(String texto) {
        Leitor leitor = new Leitor(texto);
        leitor.pularEspacos();
        Object valor = leitor.valor();
        leitor.pularEspacos();
        if (leitor.pos < texto.length()) {
            throw leitor.erro("conteúdo inesperado após o fim do documento");
        }
        return valor;
    }

    static String escrever(Object valor) {
        StringBuilder sb = new StringBuilder();
        escrever(sb, valor, 0);
        return sb.append('\n').toString();
    }

    private static void escrever(StringBuilder sb, Object valor, int nivel) {
        if (valor == null) {
            sb.append("null");
        } else if (valor instanceof String s) {
            escreverTexto(sb, s);
        } else if (valor instanceof Boolean || valor instanceof Number) {
            sb.append(valor);
        } else if (valor instanceof Map<?, ?> mapa) {
            if (mapa.isEmpty()) {
                sb.append("{}");
                return;
            }
            sb.append("{\n");
            Iterator<? extends Map.Entry<?, ?>> it = mapa.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<?, ?> e = it.next();
                recuar(sb, nivel + 1);
                escreverTexto(sb, String.valueOf(e.getKey()));
                sb.append(": ");
                escrever(sb, e.getValue(), nivel + 1);
                sb.append(it.hasNext() ? ",\n" : "\n");
            }
            recuar(sb, nivel);
            sb.append('}');
        } else if (valor instanceof Collection<?> lista) {
            if (lista.isEmpty()) {
                sb.append("[]");
                return;
            }
            sb.append("[\n");
            Iterator<?> it = lista.iterator();
            while (it.hasNext()) {
                recuar(sb, nivel + 1);
                escrever(sb, it.next(), nivel + 1);
                sb.append(it.hasNext() ? ",\n" : "\n");
            }
            recuar(sb, nivel);
            sb.append(']');
        } else {
            throw new IllegalArgumentException("Tipo não suportado em JSON: " + valor.getClass());
        }
    }

    private static void recuar(StringBuilder sb, int nivel) {
        sb.append("  ".repeat(nivel));
    }

    private static void escreverTexto(StringBuilder sb, String s) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }

    private static final class Leitor {
        private final String s;
        private int pos;

        Leitor(String s) {
            this.s = s;
        }

        Object valor() {
            if (pos >= s.length()) {
                throw erro("fim inesperado");
            }
            char c = s.charAt(pos);
            return switch (c) {
                case '{' -> objeto();
                case '[' -> lista();
                case '"' -> texto();
                case 't' -> literal("true", Boolean.TRUE);
                case 'f' -> literal("false", Boolean.FALSE);
                case 'n' -> literal("null", null);
                default -> numero();
            };
        }

        private Map<String, Object> objeto() {
            Map<String, Object> mapa = new LinkedHashMap<>();
            pos++;
            pularEspacos();
            if (consumir('}')) {
                return mapa;
            }
            while (true) {
                pularEspacos();
                String chave = texto();
                pularEspacos();
                esperar(':');
                pularEspacos();
                mapa.put(chave, valor());
                pularEspacos();
                if (consumir(',')) {
                    continue;
                }
                esperar('}');
                return mapa;
            }
        }

        private List<Object> lista() {
            List<Object> lista = new ArrayList<>();
            pos++;
            pularEspacos();
            if (consumir(']')) {
                return lista;
            }
            while (true) {
                pularEspacos();
                lista.add(valor());
                pularEspacos();
                if (consumir(',')) {
                    continue;
                }
                esperar(']');
                return lista;
            }
        }

        private String texto() {
            esperar('"');
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                if (pos >= s.length()) {
                    break;
                }
                char esc = s.charAt(pos++);
                switch (esc) {
                    case '"', '\\', '/' -> sb.append(esc);
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        if (pos + 4 > s.length()) {
                            throw erro("escape unicode incompleto");
                        }
                        sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                        pos += 4;
                    }
                    default -> throw erro("escape inválido: \\" + esc);
                }
            }
            throw erro("texto não terminado");
        }

        private Object literal(String palavra, Object valor) {
            if (!s.startsWith(palavra, pos)) {
                throw erro("valor inválido");
            }
            pos += palavra.length();
            return valor;
        }

        private Number numero() {
            int inicio = pos;
            while (pos < s.length() && "+-0123456789.eE".indexOf(s.charAt(pos)) >= 0) {
                pos++;
            }
            String num = s.substring(inicio, pos);
            if (num.isEmpty()) {
                throw erro("valor inválido");
            }
            try {
                if (num.contains(".") || num.contains("e") || num.contains("E")) {
                    return Double.parseDouble(num);
                }
                return Long.parseLong(num);
            } catch (NumberFormatException e) {
                throw erro("número inválido: " + num);
            }
        }

        void pularEspacos() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) {
                pos++;
            }
        }

        private boolean consumir(char c) {
            if (pos < s.length() && s.charAt(pos) == c) {
                pos++;
                return true;
            }
            return false;
        }

        private void esperar(char c) {
            if (!consumir(c)) {
                throw erro("esperava '" + c + "'");
            }
        }

        IllegalArgumentException erro(String mensagem) {
            return new IllegalArgumentException("JSON inválido (posição " + pos + "): " + mensagem);
        }
    }
}
