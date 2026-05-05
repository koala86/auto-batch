package com.example.autobatch;

import com.example.autobatch.config.AppConfig;
import com.example.autobatch.config.ConfigLoader;
import com.example.autobatch.excel.ExcelReportWriter;
import com.example.autobatch.mail.MailNotifier;
import com.example.autobatch.model.BatchResult;
import com.example.autobatch.model.CustomerResult;
import com.example.autobatch.sql.CustomerTask;
import com.example.autobatch.sql.SqlFileLoader;
import com.example.autobatch.sql.SqlScript;
import com.example.autobatch.util.CustomerCsvReader;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class AutoBatchApplication {
    private static final DateTimeFormatter OUTPUT_TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public static void main(String[] args) {
        int exitCode = new AutoBatchApplication().run(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    int run(String[] args) {
        // Accept 0 or 1 argument(s): optional [config-file]. First argument (suffix) is no longer used.
        if (args.length > 1) {
            System.err.println("Usage: java -jar app.jar [config-file]");
            return 1;
        }

        LocalDateTime startedAt = LocalDateTime.now();
        BatchResult batchResult = new BatchResult();
        batchResult.setStartedAt(startedAt);

        File outputFile = null;
        try {
            Path baseDir = ConfigLoader.resolveBaseDir();
            Path configPath = args.length == 1 ? resolveConfigPath(baseDir, args[0]) : baseDir.resolve("config").resolve("app.properties");
            AppConfig config = ConfigLoader.load(configPath);
            List<String> customers = CustomerCsvReader.read(config.getCustomerCsvPath());
            if (customers.isEmpty()) {
                throw new IllegalStateException("Customer CSV has no customer codes.");
            }

            List<SqlScript> sql1 = SqlFileLoader.load(config.getSqlDir().resolve("sql1.sql"));
            List<SqlScript> sql2 = SqlFileLoader.load(config.getSqlDir().resolve("sql2.sql"));
            List<SqlScript> sql3 = SqlFileLoader.load(config.getSqlDir().resolve("sql3.sql"));

            int threads = config.getParallelThreads() <= 0 ? customers.size() : Math.min(config.getParallelThreads(), customers.size());
            ExecutorService executor = Executors.newFixedThreadPool(threads);
            List<Future<CustomerResult>> futures = new ArrayList<Future<CustomerResult>>();
            for (String customer : customers) {
                Callable<CustomerResult> task = new CustomerTask(customer, config, sql1, sql2, sql3);
                futures.add(executor.submit(task));
            }
            executor.shutdown();

            for (Future<CustomerResult> future : futures) {
                batchResult.addCustomerResult(future.get());
            }

            batchResult.setEndedAt(LocalDateTime.now());
            // Output file name: always use timestamp suffix
            String suffix = startedAt.format(OUTPUT_TIMESTAMP_FORMATTER);
            outputFile = config.getOutputDir().resolve("インデックス再構築_" + suffix + ".xlsx").toFile();
            System.out.println("Writing Excel: " + outputFile.getAbsolutePath());
            ExcelReportWriter.write(outputFile, batchResult.getCustomerResults());
            batchResult.setOutputFile(outputFile);

            System.out.println("Sending notification mail.");
            MailNotifier.send(config, batchResult);
            printSummary(batchResult);
            return batchResult.getFailureCount() == 0 ? 0 : 2;
        } catch (Throwable e) {
            batchResult.setEndedAt(LocalDateTime.now());
            batchResult.setFatalError(e);
            if (outputFile != null) {
                batchResult.setOutputFile(outputFile);
            }
            e.printStackTrace(System.err);
            try {
                Path baseDir = ConfigLoader.resolveBaseDir();
                Path configPath = args.length == 1 ? resolveConfigPath(baseDir, args[0]) : baseDir.resolve("config").resolve("app.properties");
                AppConfig config = ConfigLoader.load(configPath);
                MailNotifier.send(config, batchResult);
            } catch (Exception mailError) {
                System.err.println("Failed to send error notification: " + mailError.getMessage());
            }
            return 1;
        }
    }

    private static void printSummary(BatchResult result) {
        System.out.println("Output: " + result.getOutputFile().getAbsolutePath());
        System.out.println("Success: " + result.getSuccessCount());
        System.out.println("Failure: " + result.getFailureCount());
    }

    private static Path resolveConfigPath(Path baseDir, String value) {
        Path path = java.nio.file.Paths.get(value);
        if (path.isAbsolute()) {
            return path;
        }
        return baseDir.resolve(path).normalize();
    }
}
