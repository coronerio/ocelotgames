package br.edu.unoesc.springboot.ocelotGames.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Gera backups do PostgreSQL e controla a retenção dos arquivos automáticos.
 */
@Service
public class BackupService {

    private static final Logger logger =
            LoggerFactory.getLogger(BackupService.class);

    @Value("${backup.pg-dump-path}")
    private String caminhoPgDump;

    @Value("${backup.directory}")
    private String diretorioBackup;

    @Value("${backup.database}")
    private String bancoDeDados;

    @Value("${backup.host}")
    private String host;

    @Value("${backup.port}")
    private String porta;

    @Value("${spring.datasource.username}")
    private String usuario;

    @Value("${spring.datasource.password}")
    private String senha;

    @Value("${backup.retention:7}")
    private int quantidadeBackups;

    /**
     * Gera o backup diário, evitando duplicatas e removendo backups antigos após o sucesso.
     */
    public synchronized void gerarBackup() {

        Path arquivoTemporario = null;
        Path arquivoLog = null;
        Process processo = null;

        try {

            Path diretorio = Path.of(diretorioBackup);

            Files.createDirectories(diretorio);

            String nomeArquivo = "ocelotGames_auto_"
                    + LocalDate.now() + ".backup";

            Path arquivoBackup = diretorio.resolve(nomeArquivo);

            if (Files.isRegularFile(arquivoBackup)
                    && Files.size(arquivoBackup) > 0) {

                logger.info("O backup de hoje ja foi realizado.");

                return;
            }

            arquivoTemporario = Files.createTempFile(
                    diretorio, "ocelotGames_", ".tmp");

            arquivoLog = Files.createTempFile(
                    diretorio, "ocelotGames_", ".log");

            ProcessBuilder processBuilder = new ProcessBuilder(
                    caminhoPgDump,
                    "--host", host,
                    "--port", porta,
                    "--username", usuario,
                    "--dbname", bancoDeDados,
                    "--format=custom",
                    "--encoding=UTF8",
                    "--no-password",
                    "--file", arquivoTemporario.toString()
            );

            processBuilder.environment().put("PGPASSWORD", senha);

            processBuilder.redirectErrorStream(true);

            processBuilder.redirectOutput(arquivoLog.toFile());

            logger.info("Iniciando backup do banco de dados.");

            processo = processBuilder.start();

            boolean finalizado = processo.waitFor(
                    5, TimeUnit.MINUTES);

            if (!finalizado) {

                processo.destroyForcibly();

                logger.error("Tempo limite do backup excedido.");

                return;
            }

            if (processo.exitValue() != 0) {

                logger.error(
                        "Falha ao gerar backup. Codigo: {}. Log: {}",
                        processo.exitValue(),
                        Files.readString(arquivoLog)
                );

                return;
            }

            if (Files.size(arquivoTemporario) == 0) {

                logger.error("O arquivo de backup esta vazio.");

                return;
            }

            Files.move(
                    arquivoTemporario,
                    arquivoBackup,
                    StandardCopyOption.REPLACE_EXISTING
            );

            logger.info(
                    "Backup realizado com sucesso: {}",
                    arquivoBackup
            );

            removerBackupsAntigos(diretorio);

        } catch (InterruptedException e) {

            if (processo != null && processo.isAlive()) {
                processo.destroyForcibly();
            }

            Thread.currentThread().interrupt();

            logger.error("A execucao do backup foi interrompida.", e);

        } catch (IOException | RuntimeException e) {

            logger.error("Erro durante a geracao do backup.", e);

        } finally {

            excluirArquivoTemporario(arquivoTemporario);
            excluirArquivoTemporario(arquivoLog);
        }
    }

    private void removerBackupsAntigos(Path diretorio)
            throws IOException {

        if (quantidadeBackups < 1) {
            return;
        }

        List<Path> backups;

        try (Stream<Path> arquivos = Files.list(diretorio)) {

            backups = arquivos
                    .filter(Files::isRegularFile)
                    .filter(arquivo -> arquivo.getFileName()
                            .toString()
                            .matches(
                                "ocelotGames_auto_\\d{4}-\\d{2}-\\d{2}\\.backup"
                            ))
                    .sorted(
                            Comparator.comparing(
                                    (Path arquivo) ->
                                            arquivo.getFileName().toString()
                            ).reversed()
                    )
                    .toList();
        }

        for (int i = quantidadeBackups; i < backups.size(); i++) {

            Files.deleteIfExists(backups.get(i));

            logger.info(
                    "Backup antigo removido: {}",
                    backups.get(i).getFileName()
            );
        }
    }

    private void excluirArquivoTemporario(Path arquivo) {

        if (arquivo == null) {
            return;
        }

        try {

            Files.deleteIfExists(arquivo);

        } catch (IOException e) {

            logger.warn(
                    "Nao foi possivel excluir o arquivo temporario: {}",
                    arquivo
            );
        }
    }
}