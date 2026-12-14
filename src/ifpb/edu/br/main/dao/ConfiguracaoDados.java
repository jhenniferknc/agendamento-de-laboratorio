package ifpb.edu.br.main.dao;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ConfiguracaoDados {
    public static final String ARQUIVO_CONFIGURACAO = "agendamento.properties";

    private ConfiguracaoDados() {
    }

    public static Path resolverPastaDados() {
        String pasta = System.getProperty("agendamento.dados");
        if (vazio(pasta)) {
            pasta = System.getenv("AGENDAMENTO_DADOS");
        }
        if (vazio(pasta)) {
            pasta = lerDoArquivoDeConfiguracao();
        }
        return Path.of(vazio(pasta) ? "dados" : pasta.trim());
    }

    private static String lerDoArquivoDeConfiguracao() {
        Path config = Path.of(ARQUIVO_CONFIGURACAO);
        if (!Files.isRegularFile(config)) {
            return null;
        }
        Properties props = new Properties();
        try (Reader leitor = Files.newBufferedReader(config, StandardCharsets.UTF_8)) {
            props.load(leitor);
        } catch (IOException e) {
            System.err.println("Aviso: não foi possível ler " + config.toAbsolutePath() + ": " + e.getMessage());
            return null;
        }
        return props.getProperty("pasta.dados");
    }

    private static boolean vazio(String s) {
        return s == null || s.isBlank();
    }
}
