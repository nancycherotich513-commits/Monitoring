package com.quicksight.alerts.specs;

import com.quicksight.alerts.entity.Alert;
import com.quicksight.alerts.entity.AlertStatus;
import org.springframework.data.jpa.domain.Specification;

public class AlertSpecifications {

    public static Specification<Alert> hasProjectId(Long projectId) {
        return (root, query, cb) ->
            cb.equal(root.get("service").get("project").get("id"), projectId);
    }

    public static Specification<Alert> hasStatus(AlertStatus status) {
        return (root, query, cb) ->
            cb.equal(root.get("status"), status);
    }

    public static Specification<Alert> hasProjectName(String projectName) {
        return (root, query, cb) -> {
            if (projectName == null || projectName.trim().isEmpty()) {
                return cb.conjunction();
            }
            String pattern = "%" + projectName.toLowerCase() + "%";
            return cb.like(cb.lower(root.get("project").get("projectName")), pattern);
        };
    }

}
