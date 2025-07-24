package com.quicksight.alerts.model;

import org.springframework.data.jpa.domain.Specification;

public class AlertSpecifications {

    public static Specification<Alert> hasProjectId(Long projectId) {
        return (root, query, cb) -> cb.equal(root.get("service").get("project").get("id"), projectId);
    }

    public static Specification<Alert> hasServiceId(Long serviceId) {
        return (root, query, cb) -> cb.equal(root.get("service").get("id"), serviceId);
    }

    public static Specification<Alert> hasStatus(AlertStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Alert> hasSeverity(AlertSeverity severity) {
        return (root, query, cb) -> cb.equal(root.get("severity"), severity);
    }
}
