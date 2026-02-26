package com.vehicledealer.financial.features.audit.batch;

import com.vehicledealer.financial.features.audit.AuditCalculator;
import com.vehicledealer.financial.features.audit.FinancingAudit;
import com.vehicledealer.financial.features.audit.FinancingAuditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.UUID;

@Configuration
@RequiredArgsConstructor
public class BankReconciliationJobConfig {

    private final FinancingAuditRepository auditRepository;
    private final AuditCalculator auditCalculator;

    @Bean
    public Job bankReconciliationJob(JobRepository jobRepository, Step reconciliationStep) {
        return new JobBuilder("bankReconciliationJob", jobRepository)
                .start(reconciliationStep)
                .build();
    }

    @Bean
    public Step reconciliationStep(JobRepository jobRepository,
                                   PlatformTransactionManager transactionManager) {
        return new StepBuilder("reconciliationStep", jobRepository)
                .<BankReturnRecord, FinancingAudit>chunk(50, transactionManager)
                .reader(bankReturnReader(null))
                .processor(reconciliationProcessor())
                .writer(auditWriter())
                .build();
    }

    @Bean
    @StepScope
    public FlatFileItemReader<BankReturnRecord> bankReturnReader(
            @Value("#{jobParameters['filePath']}") String filePath) {
        return new FlatFileItemReaderBuilder<BankReturnRecord>()
                .name("bankReturnReader")
                .resource(new FileSystemResource(filePath))
                .delimited()
                .names("contratoId", "valorFinanciado", "prazo", "comissaoEsperada", "valorPago")
                .fieldSetMapper(fieldSet -> new BankReturnRecord(
                        fieldSet.readString("contratoId"),
                        fieldSet.readBigDecimal("valorFinanciado"),
                        fieldSet.readInt("prazo"),
                        fieldSet.readBigDecimal("comissaoEsperada"),
                        fieldSet.readBigDecimal("valorPago")
                ))
                .linesToSkip(1)
                .build();
    }

    @Bean
    public ItemProcessor<BankReturnRecord, FinancingAudit> reconciliationProcessor() {
        return record -> {
            var existing = auditRepository.findById(UUID.fromString(record.contratoId()));
            if (existing.isPresent()) {
                FinancingAudit audit = existing.get();
                audit.setReceivedCommission(record.valorPago());
                audit.setDelta(audit.getExpectedCommission().subtract(record.valorPago()));
                audit.setStatus(auditCalculator.determineStatus(
                        audit.getExpectedCommission(), record.valorPago()));
                return audit;
            }

            FinancingAudit audit = new FinancingAudit();
            audit.setContractReference(record.contratoId());
            audit.setSaleDate(java.time.LocalDate.now());
            audit.setFinancedAmount(record.valorFinanciado());
            audit.setTerms(record.prazo());
            audit.setExpectedCommission(record.comissaoEsperada());
            audit.setReceivedCommission(record.valorPago());
            audit.setDelta(record.comissaoEsperada().subtract(record.valorPago()));
            audit.setStatus(auditCalculator.determineStatus(
                    record.comissaoEsperada(), record.valorPago()));
            return audit;
        };
    }

    @Bean
    public ItemWriter<FinancingAudit> auditWriter() {
        return chunk -> auditRepository.saveAll(chunk.getItems());
    }
}
