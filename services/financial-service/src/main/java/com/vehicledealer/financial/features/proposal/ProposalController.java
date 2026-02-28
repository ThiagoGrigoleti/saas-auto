package com.vehicledealer.financial.features.proposal;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/finance/proposal")
@RequiredArgsConstructor
public class ProposalController {

    private final PdfGeneratorService pdfGeneratorService;

    @PostMapping("/pdf")
    public ResponseEntity<byte[]> generatePdf(@Valid @RequestBody ProposalRequest request) {
        Map<String, Object> variables = buildTemplateVariables(request);
        byte[] pdf = pdfGeneratorService.generateProposalPdf(variables);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=proposta.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdf.length)
                .body(pdf);
    }

    private Map<String, Object> buildTemplateVariables(ProposalRequest request) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("storeName", request.getStoreName());
        variables.put("customerName", request.getCustomerName());
        variables.put("customerDocument", request.getCustomerDocument());
        variables.put("customerPhone", request.getCustomerPhone());
        variables.put("vehicleMake", request.getVehicleMake());
        variables.put("vehicleModel", request.getVehicleModel());
        variables.put("vehicleYear", request.getVehicleYear());
        variables.put("vehiclePrice", request.getVehiclePrice());
        variables.put("downPayment", request.getDownPayment());
        variables.put("installments", request.getInstallments());
        variables.put("interestRate", request.getInterestRate());
        variables.put("monthlyInstallment", request.getMonthlyInstallment());
        variables.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        return variables;
    }
}
