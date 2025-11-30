package com.vehicledealer.leadservice.controller;

import com.vehicledealer.leadservice.dto.LeadCreateRequest;
import com.vehicledealer.leadservice.dto.LeadResponse;
import com.vehicledealer.leadservice.dto.LeadUpdateRequest;
import com.vehicledealer.leadservice.dto.LeadFilterRequest;
import com.vehicledealer.leadservice.entity.Lead;
import com.vehicledealer.leadservice.service.LeadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/leads")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Lead Management", description = "API para gestão de leads")
public class LeadController {

    private final LeadService leadService;

    @PostMapping
    @Operation(summary = "Criar novo lead", description = "Cria um novo lead no sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Lead criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "409", description = "Lead já existe com este email")
    })
    public ResponseEntity<LeadResponse> createLead(@Valid @RequestBody LeadCreateRequest request) {
        log.info("Criando novo lead: {}", request.getEmail());
        LeadResponse lead = leadService.createLead(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(lead);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar lead por ID", description = "Retorna os detalhes de um lead específico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lead encontrado"),
            @ApiResponse(responseCode = "404", description = "Lead não encontrado")
    })
    public ResponseEntity<LeadResponse> getLeadById(
            @Parameter(description = "ID do lead") @PathVariable String id) {
        log.info("Buscando lead por ID: {}", id);
        LeadResponse lead = leadService.getLeadById(id);
        return ResponseEntity.ok(lead);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar lead", description = "Atualiza os dados de um lead existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lead atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Lead não encontrado")
    })
    public ResponseEntity<LeadResponse> updateLead(
            @PathVariable String id,
            @Valid @RequestBody LeadUpdateRequest request) {
        log.info("Atualizando lead: {}", id);
        LeadResponse lead = leadService.updateLead(id, request);
        return ResponseEntity.ok(lead);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar lead", description = "Remove um lead do sistema (soft delete)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Lead deletado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Lead não encontrado")
    })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteLead(@PathVariable String id) {
        log.info("Deletando lead: {}", id);
        leadService.deleteLead(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Listar leads", description = "Lista todos os leads com paginação e filtros")
    public ResponseEntity<Page<LeadResponse>> listLeads(
            @Parameter(description = "Status do lead")
            @RequestParam(required = false) Lead.LeadStatus status,

            @Parameter(description = "Fonte do lead")
            @RequestParam(required = false) Lead.LeadSource source,

            @Parameter(description = "Qualificação do lead")
            @RequestParam(required = false) Lead.LeadQualification qualification,

            @Parameter(description = "ID do vendedor responsável")
            @RequestParam(required = false) String assignedToId,

            @Parameter(description = "Data de criação inicial")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdFrom,

            @Parameter(description = "Data de criação final")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdTo,

            @Parameter(description = "Termo de busca")
            @RequestParam(required = false) String search,

            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {

        log.info("Listando leads com filtros - Status: {}, Source: {}, Page: {}",
                status, source, pageable.getPageNumber());

        LeadFilterRequest filter = LeadFilterRequest.builder()
                .status(status)
                .source(source)
                .qualification(qualification)
                .assignedToId(assignedToId)
                .createdFrom(createdFrom)
                .createdTo(createdTo)
                .search(search)
                .build();

        Page<LeadResponse> leads = leadService.listLeads(filter, pageable);
        return ResponseEntity.ok(leads);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Atualizar status do lead", description = "Altera apenas o status de um lead")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Status inválido"),
            @ApiResponse(responseCode = "404", description = "Lead não encontrado")
    })
    public ResponseEntity<LeadResponse> updateLeadStatus(
            @PathVariable String id,
            @RequestParam Lead.LeadStatus status,
            @RequestParam(required = false) String notes) {
        log.info("Atualizando status do lead {} para {}", id, status);
        LeadResponse lead = leadService.updateLeadStatus(id, status, notes);
        return ResponseEntity.ok(lead);
    }

    @PatchMapping("/{id}/assign")
    @Operation(summary = "Atribuir lead a vendedor", description = "Atribui um lead a um vendedor específico")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<LeadResponse> assignLead(
            @PathVariable String id,
            @RequestParam String sellerId) {
        log.info("Atribuindo lead {} ao vendedor {}", id, sellerId);
        LeadResponse lead = leadService.assignLead(id, sellerId);
        return ResponseEntity.ok(lead);
    }

    @PostMapping("/{id}/tags")
    @Operation(summary = "Adicionar tags ao lead", description = "Adiciona tags para categorização do lead")
    public ResponseEntity<LeadResponse> addTags(
            @PathVariable String id,
            @RequestBody List<String> tags) {
        log.info("Adicionando {} tags ao lead {}", tags.size(), id);
        LeadResponse lead = leadService.addTags(id, tags);
        return ResponseEntity.ok(lead);
    }

    @DeleteMapping("/{id}/tags")
    @Operation(summary = "Remover tags do lead", description = "Remove tags específicas do lead")
    public ResponseEntity<LeadResponse> removeTags(
            @PathVariable String id,
            @RequestBody List<String> tags) {
        log.info("Removendo {} tags do lead {}", tags.size(), id);
        LeadResponse lead = leadService.removeTags(id, tags);
        return ResponseEntity.ok(lead);
    }

    @PostMapping("/{id}/follow-up")
    @Operation(summary = "Agendar follow-up", description = "Agenda uma data de follow-up para o lead")
    public ResponseEntity<LeadResponse> scheduleFollowUp(
            @PathVariable String id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime followUpDate,
            @RequestParam(required = false) String notes) {
        log.info("Agendando follow-up para lead {} em {}", id, followUpDate);
        LeadResponse lead = leadService.scheduleFollowUp(id, followUpDate, notes);
        return ResponseEntity.ok(lead);
    }

    @GetMapping("/follow-ups/pending")
    @Operation(summary = "Listar follow-ups pendentes", description = "Lista todos os leads com follow-up pendente")
    public ResponseEntity<List<LeadResponse>> getPendingFollowUps(
            @RequestParam(required = false) String assignedToId) {
        log.info("Buscando follow-ups pendentes para vendedor: {}", assignedToId);
        List<LeadResponse> leads = leadService.getPendingFollowUps(assignedToId);
        return ResponseEntity.ok(leads);
    }

    @GetMapping("/statistics")
    @Operation(summary = "Estatísticas de leads", description = "Retorna estatísticas gerais dos leads")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> getLeadStatistics(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        log.info("Gerando estatísticas de leads de {} até {}", from, to);
        Map<String, Object> stats = leadService.getLeadStatistics(from, to);
        return ResponseEntity.ok(stats);
    }

    @PostMapping("/bulk/import")
    @Operation(summary = "Importar leads em massa", description = "Importa múltiplos leads de uma vez")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> bulkImportLeads(
            @Valid @RequestBody List<LeadCreateRequest> leads) {
        log.info("Importando {} leads em massa", leads.size());
        Map<String, Object> result = leadService.bulkImportLeads(leads);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/{id}/convert")
    @Operation(summary = "Converter lead", description = "Marca um lead como convertido em cliente")
    public ResponseEntity<Map<String, Object>> convertLead(
            @PathVariable String id,
            @RequestParam(required = false) String vehicleId,
            @RequestParam(required = false) String notes) {
        log.info("Convertendo lead {} em cliente", id);
        Map<String, Object> result = leadService.convertLead(id, vehicleId, notes);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}/history")
    @Operation(summary = "Histórico do lead", description = "Retorna o histórico completo de interações do lead")
    public ResponseEntity<Map<String, Object>> getLeadHistory(@PathVariable String id) {
        log.info("Buscando histórico do lead: {}", id);
        Map<String, Object> history = leadService.getLeadHistory(id);
        return ResponseEntity.ok(history);
    }

    @PostMapping("/{id}/score")
    @Operation(summary = "Recalcular score do lead", description = "Recalcula o score de qualificação do lead")
    public ResponseEntity<LeadResponse> recalculateScore(@PathVariable String id) {
        log.info("Recalculando score do lead: {}", id);
        LeadResponse lead = leadService.recalculateScore(id);
        return ResponseEntity.ok(lead);
    }
}