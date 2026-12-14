package ifpb.edu.br.main.dao;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public final class RepositorioDados {
    public static final String NOME_ARQUIVO = "dados.json";
    private static final int DIAS_DE_BACKUP = 30;
    private static final long ESPERA_MAXIMA_TRAVA_MS = 15_000;

    private final Path pasta;
    private final Path arquivo;
    private final Path arquivoTrava;
    private final Path pastaBackups;

    private Dados cache;
    private FileTime modificacaoCache;
    private long tamanhoCache = -1;

    public RepositorioDados(Path pasta) {
        this.pasta = pasta.toAbsolutePath().normalize();
        this.arquivo = this.pasta.resolve(NOME_ARQUIVO);
        this.arquivoTrava = this.pasta.resolve(".trava");
        this.pastaBackups = this.pasta.resolve("backups");
        try {
            Files.createDirectories(this.pasta);
        } catch (IOException e) {
            throw new ErroPersistencia("Não foi possível criar a pasta de dados: " + this.pasta, e);
        }
        if (Files.exists(arquivo)) {
            recarregar();
        } else {
            alterar(d -> null);
        }
    }

    public Path getPasta() {
        return pasta;
    }

    public Path getArquivo() {
        return arquivo;
    }

    public synchronized Dados ler() {
        atualizarSeMudou();
        return cache;
    }

    public synchronized boolean atualizarSeMudou() {
        try {
            if (!Files.exists(arquivo)) {
                return false;
            }
            if (Files.getLastModifiedTime(arquivo).equals(modificacaoCache) && Files.size(arquivo) == tamanhoCache) {
                return false;
            }
        } catch (IOException e) {
            return false;
        }
        recarregar();
        return true;
    }

    @SuppressWarnings("try")
    public synchronized <T> T alterar(Function<Dados, T> operacao) {
        try (FileChannel canal = FileChannel.open(arquivoTrava, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock trava = travar(canal)) {
            Dados trabalho = Files.exists(arquivo) ? lerDoDisco() : Dados.inicial();
            T resultado = operacao.apply(trabalho);
            gravar(trabalho);
            cache = trabalho;
            registrarVersaoDoDisco();
            return resultado;
        } catch (IOException e) {
            throw new ErroPersistencia("Não foi possível gravar os dados em " + arquivo + ": " + e.getMessage(), e);
        }
    }

    private FileLock travar(FileChannel canal) throws IOException {
        long limite = System.currentTimeMillis() + ESPERA_MAXIMA_TRAVA_MS;
        while (true) {
            try {
                FileLock trava = canal.tryLock();
                if (trava != null) {
                    return trava;
                }
            } catch (OverlappingFileLockException e) {
            }
            if (System.currentTimeMillis() > limite) {
                throw new ErroPersistencia("Os dados estão em uso por outro computador há muito tempo. "
                        + "Tente novamente em instantes.");
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new ErroPersistencia("Operação interrompida.");
            }
        }
    }

    private void recarregar() {
        cache = lerDoDisco();
        registrarVersaoDoDisco();
    }

    private Dados lerDoDisco() {
        String texto;
        try {
            texto = Files.readString(arquivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ErroPersistencia("Não foi possível ler o arquivo de dados " + arquivo + ": " + e.getMessage(), e);
        }
        try {
            return ConversorJson.deTexto(texto);
        } catch (RuntimeException e) {
            throw new ErroPersistencia("O arquivo de dados está danificado e NÃO foi alterado:\n" + arquivo
                    + "\n\nDetalhe: " + e.getMessage()
                    + "\n\nRestaure uma cópia da pasta 'backups' (renomeando-a para " + NOME_ARQUIVO + ").", e);
        }
    }

    private void registrarVersaoDoDisco() {
        try {
            modificacaoCache = Files.getLastModifiedTime(arquivo);
            tamanhoCache = Files.size(arquivo);
        } catch (IOException e) {
            modificacaoCache = null;
            tamanhoCache = -1;
        }
    }

    private void gravar(Dados dados) throws IOException {
        Path temporario = pasta.resolve(NOME_ARQUIVO + ".tmp");
        Files.writeString(temporario, ConversorJson.paraTexto(dados), StandardCharsets.UTF_8);
        if (Files.exists(arquivo)) {
            fazerBackupDiario();
        }
        try {
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void fazerBackupDiario() {
        try {
            Files.createDirectories(pastaBackups);
            Path backup = pastaBackups.resolve("dados-" + LocalDate.now() + ".json");
            if (!Files.exists(backup)) {
                Files.copy(arquivo, backup);
                apagarBackupsAntigos();
            }
        } catch (IOException e) {
            System.err.println("Aviso: não foi possível criar backup: " + e.getMessage());
        }
    }

    private void apagarBackupsAntigos() throws IOException {
        List<Path> backups = new ArrayList<>();
        try (DirectoryStream<Path> lista = Files.newDirectoryStream(pastaBackups, "dados-*.json")) {
            lista.forEach(backups::add);
        }
        Collections.sort(backups);
        for (int i = 0; i < backups.size() - DIAS_DE_BACKUP; i++) {
            Files.deleteIfExists(backups.get(i));
        }
    }
}
