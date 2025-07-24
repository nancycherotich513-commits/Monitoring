package com.quicksight.alerts.model;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AlertResolutionLogSpecifications {

    public static Specification<AlertResolutionLog> filterLogs(
            String actionType,
            String performedBy,
            LocalDate startDate,
            LocalDate endDate
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (actionType != null && !actionType.isBlank()) {
                if (actionType.equalsIgnoreCase("Acknowledged")) {
                    predicates.add(cb.like(root.get("resolutionNote"), "[ACK]%"));
                } else if (actionType.equalsIgnoreCase("Resolved")) {
                    predicates.add(cb.notLike(root.get("resolutionNote"), "[ACK]%"));
                }

            }

            if (performedBy != null && !performedBy.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("resolvedBy")), "%" + performedBy.toLowerCase() + "%"));
            }

            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("resolvedAt"), startDate.atStartOfDay()));
            }

            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("resolvedAt"), endDate.atTime(23, 59, 59)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}