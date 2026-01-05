package com.vehicledealer.inventory.features.vehicle;

import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;

public class VehicleSpecification {

    public static Specification<Vehicle> filterByPriceRange(BigDecimal min, BigDecimal max) {
        return (root, query, criteriaBuilder) -> {
            if (min != null && max != null) {
                return criteriaBuilder.between(root.get("price"), min, max);
            } else if (min != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("price"), min);
            } else if (max != null) {
                return criteriaBuilder.lessThanOrEqualTo(root.get("price"), max);
            }
            return null;
        };
    }

    public static Specification<Vehicle> filterByStatus(Vehicle.VehicleStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null)
                return null;
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    public static Specification<Vehicle> filterByClassification(Vehicle.InventoryClassification classification) {
        return (root, query, criteriaBuilder) -> {
            if (classification == null)
                return null;
            return criteriaBuilder.equal(root.get("classification"), classification);
        };
    }
}
