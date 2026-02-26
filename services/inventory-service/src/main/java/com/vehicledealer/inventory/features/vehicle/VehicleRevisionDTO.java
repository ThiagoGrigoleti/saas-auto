package com.vehicledealer.inventory.features.vehicle;

import org.springframework.data.history.Revision;
import org.springframework.data.history.RevisionMetadata;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

public record VehicleRevisionDTO(
        int revisionNumber,
        LocalDateTime revisionDate,
        String revisionType,
        String userId,
        String tenantId,
        UUID vehicleId,
        String make,
        String model,
        String version,
        Integer modelYear,
        BigDecimal price,
        String status
) {

    public static VehicleRevisionDTO from(
            Revision<Integer, Vehicle> revision,
            String userId,
            String tenantId) {

        Vehicle v = revision.getEntity();
        return new VehicleRevisionDTO(
                revision.getRequiredRevisionNumber(),
                LocalDateTime.ofInstant(
                        revision.getRequiredRevisionInstant(),
                        ZoneId.systemDefault()),
                mapRevisionType(revision.getMetadata().getRevisionType()),
                userId,
                tenantId,
                v.getId(),
                v.getMake(),
                v.getModel(),
                v.getVersion(),
                v.getModelYear(),
                v.getPrice(),
                v.getStatus() != null ? v.getStatus().name() : null
        );
    }

    private static String mapRevisionType(RevisionMetadata.RevisionType revType) {
        return switch (revType) {
            case INSERT -> "CREATED";
            case UPDATE -> "MODIFIED";
            case DELETE -> "DELETED";
            default -> "UNKNOWN";
        };
    }
}
