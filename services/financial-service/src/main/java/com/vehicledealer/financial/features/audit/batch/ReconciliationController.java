package com.vehicledealer.financial.features.audit.batch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/batch")
@RequiredArgsConstructor
public class ReconciliationController {

    private final JobLauncher jobLauncher;
    private final Job bankReconciliationJob;

    @PostMapping("/reconciliation")
    public ResponseEntity<Map<String, Object>> triggerReconciliation(
            @RequestParam String filePath) {
        try {
            var params = new JobParametersBuilder()
                    .addString("filePath", filePath)
                    .addLocalDateTime("runDate", LocalDateTime.now())
                    .toJobParameters();

            var execution = jobLauncher.run(bankReconciliationJob, params);

            var startTime = execution.getStartTime();
            var endTime = execution.getEndTime();

            return ResponseEntity.ok(Map.of(
                    "jobId", execution.getJobId(),
                    "status", execution.getStatus().name(),
                    "startTime", startTime != null ? startTime.toString() : "",
                    "endTime", endTime != null ? endTime.toString() : ""
            ));
        } catch (Exception e) {
            log.error("Failed to trigger reconciliation job", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
