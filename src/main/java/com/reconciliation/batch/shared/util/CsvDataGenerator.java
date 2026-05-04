package com.reconciliation.batch.shared.util;

import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Utilitário de linha de comando para gerar dados de teste do batch.
 *
 * Uso: mvn exec:java -Dexec.mainClass="com.reconciliation.batch.shared.util.CsvDataGenerator" [-Dexec.args="20"]
 *
 * Gera dois arquivos:
 *   input/transactions.csv  — arquivo de entrada lido pelo batch
 *   data-seed.sql           — script SQL para popular a tabela transactions
 *
 * Distribuição dos cenários (com 10 registros, por exemplo):
 *   EXT-0001..0005  →  mesmo valor no banco e no mock SOAP  →  CONCILIADO
 *   EXT-0006..0008  →  valor R$ 999,00 no banco              →  DIVERGENCIA_VALOR
 *   EXT-0009..0010  →  sem registro no banco                  →  REGISTRO_NAO_ENCONTRADO
 */
public class CsvDataGenerator {

    public static void main(String[] args) throws IOException {
        int total = args.length > 0 ? Integer.parseInt(args[0]) : 10;

        Files.createDirectories(Path.of("input"));
        Files.createDirectories(Path.of("output"));

        generateCsv(total);
        generateSql(total);

        System.out.println("input/transactions.csv gerado com " + total + " registros");
        System.out.println("data-seed.sql gerado");
        System.out.println();
        System.out.println("Proximos passos:");
        System.out.println("  1. psql -h localhost -U postgres -d reconciliation -f data-seed.sql");
        System.out.println("  2. mvn spring-boot:run -Dspring-boot.run.profiles=local");
        System.out.println("  3. curl -X POST http://localhost:8080/batch/run");
        System.out.println("  4. cat output/reconciliation-result.csv");
    }

    private static void generateCsv(int total) throws IOException {
        try (var writer = new FileWriter("input/transactions.csv")) {
            writer.write("id,amount,status,date\n");
            for (int i = 1; i <= total; i++) {
                writer.write(externalId(i) + "," + csvAmount() + ",PAID," + LocalDate.now() + "\n");
            }
        }
    }

    private static void generateSql(int total) throws IOException {
        int conciliados = (int) Math.ceil(total * 0.5);
        int divergentes = (int) Math.ceil(total * 0.3);
        // restante sem INSERT → REGISTRO_NAO_ENCONTRADO

        try (var writer = new FileWriter("data-seed.sql")) {
            writer.write("-- Gerado por CsvDataGenerator\n");
            writer.write("-- Execute: psql -h localhost -U postgres -d reconciliation -f data-seed.sql\n\n");

            for (int i = 1; i <= total; i++) {
                if (i <= conciliados) {
                    // mesmo valor do CSV → CONCILIADO com o mock SOAP (que retorna 100.00)
                    writer.write(insertSql(externalId(i), csvAmount()));
                } else if (i <= conciliados + divergentes) {
                    // valor diferente → DIVERGENCIA_VALOR
                    writer.write(insertSql(externalId(i), new BigDecimal("999.00")));
                }
                // else: sem INSERT → REGISTRO_NAO_ENCONTRADO
            }
        }
    }

    private static String insertSql(String externalId, BigDecimal amount) {
        return String.format(
            "INSERT INTO transactions (id, external_id, amount, status, date) " +
            "VALUES (gen_random_uuid()::text, '%s', %s, 'PAID', NOW()) " +
            "ON CONFLICT (external_id) DO NOTHING;\n",
            externalId, amount.toPlainString()
        );
    }

    private static String externalId(int i) {
        return "EXT-" + String.format("%04d", i);
    }

    // O mock SOAP sempre retorna 100.00, então os registros "conciliados"
    // precisam ter este mesmo valor no banco.
    private static BigDecimal csvAmount() {
        return new BigDecimal("100.00");
    }
}
