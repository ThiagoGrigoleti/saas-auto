package com.vehicledealer.inventory.features.vehicle;

import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;

public class VehicleSpecification {

    // TODO: TASK 2 - Implementar filtros dinâmicos
    // filterByPriceRange(BigDecimal min, BigDecimal max)
    // filterByStatus(VehicleStatus status)
    // filterByClassification(InventoryClassification classification)

    public static Specification<Vehicle> hasStatus(Vehicle.VehicleStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null)
                return null;
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }
}
