package br.edu.eventif.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Converte os valores textuais usados pelas versões anteriores sem apagar registros. */
@Component
@Order(0)
public class LegacyDataMigrationRunner implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    public LegacyDataMigrationRunner(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        jdbc.update("UPDATE evento SET status = 'ENCERRADO' WHERE status = 'EVENTO_ENCERRADO'");
        jdbc.update("UPDATE evento SET status = 'PUBLICADO' WHERE status = 'EVENTO_INICIADO'");
        jdbc.update("UPDATE atividade SET tipo = CASE "
                + "WHEN LOWER(tipo) LIKE '%palestr%' THEN 'PALESTRA' "
                + "WHEN LOWER(tipo) LIKE '%minicurso%' THEN 'MINICURSO' "
                + "WHEN LOWER(tipo) LIKE '%oficina%' THEN 'OFICINA' ELSE 'OFICINA' END "
                + "WHERE tipo IS NULL OR tipo NOT IN ('PALESTRA', 'MINICURSO', 'OFICINA')");
    }
}
