package com.reconciliation.batch.entrypoint.controller;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/batch")
public class BatchController {

    private final JobLauncher jobLauncher;
    private final Job reconciliationJob;

    public BatchController(JobLauncher jobLauncher, Job reconciliationJob) {
        this.jobLauncher = jobLauncher;
        this.reconciliationJob = reconciliationJob;
    }

    @PostMapping("/run")
    public ResponseEntity<String> run() {
        try {
            JobParameters params = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters();
            var execution = jobLauncher.run(reconciliationJob, params);
            return ResponseEntity.ok("Batch executado com status: " + execution.getStatus());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erro ao iniciar batch: " + e.getMessage());
        }
    }
}
