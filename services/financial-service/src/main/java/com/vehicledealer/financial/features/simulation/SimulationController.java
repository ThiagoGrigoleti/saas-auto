package com.vehicledealer.financial.features.simulation;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;
import com.vehicledealer.core.context.TenantContext;

@RestController
@RequestMapping("/api/finance/simulation")
@RequiredArgsConstructor
public class SimulationController {

    private final SimulationService simulationService;
    

    private final io.github.bucket4j.distributed.proxy.ProxyManager<String> proxyManager;

    @PostMapping
    public ResponseEntity<List<SimulationResult>> simulate(
            @Valid @RequestBody SimulationRequest request) {
        
        String tenantId = TenantContext.getTenantId();
        // Fallback for dev/test if context is empty (optional, but good for safety)
        if (tenantId == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Tenant ID missing from Token");

        Bucket bucket = resolveBucket(tenantId);
        if (bucket.tryConsume(1)) {
            return ResponseEntity.ok(simulationService.simulate(request, tenantId));
        } else {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
    }

    private Bucket resolveBucket(String tenantId) {
        String key = "rate_limit:simulation:" + tenantId;
        Bandwidth limit = Bandwidth.builder().capacity(60).refillGreedy(60, Duration.ofMinutes(1)).build();
        
        return proxyManager.builder().build(key, () -> io.github.bucket4j.BucketConfiguration.builder()
                .addLimit(limit)
                .build());
    }
}
