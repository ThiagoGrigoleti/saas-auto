package com.vehicledealer.financial.features.audit.batch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReconciliationScheduler {

    private final JobLauncher jobLauncher;
    private final Job bankReconciliationJob;

    @Value("${batch.reconciliation.file-path:./batch/retorno_santander.csv}")
    private String defaultFilePath;

    @Scheduled(cron = "0 0 23 * * ?")
    public void runDailyReconciliation() {
        try {
            var params = new JobParametersBuilder()
                    .addString("filePath", defaultFilePath)
                    .addLocalDateTime("runDate", LocalDateTime.now())
                    .toJobParameters();
            jobLauncher.run(bankReconciliationJob, params);
        } catch (Exception e) {
            log.error("Bank reconciliation job failed", e);
        }
    }
}
