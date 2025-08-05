package com.quicksight.services.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.quicksight.project.entity.Project;
import com.quicksight.healthcheck.entity.HealthCheckLog;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "services")
public class ServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String serviceName;

    @NotBlank
    private String host;

    @NotNull
    private Integer port;

    private String status;

    private Integer lastLatency;

    private Boolean useProjectIp = false;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;


    @Column(nullable = false)
    private Integer consecutiveFailures = 0;

    private Integer consecutiveHighLatencyCount;

    @Column(nullable = false)
    private Integer consecutiveTimeouts = 0;


    private String lastNotifiedStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    @ToString.Exclude
    @JsonBackReference
    private Project project;

    @OneToMany(
            mappedBy = "service",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @JsonManagedReference
    @Builder.Default
    private List<HealthCheckLog> healthCheckLogs = new ArrayList<>();


    public ServiceEntity(Long id) {
        this.id = id;
    }
}