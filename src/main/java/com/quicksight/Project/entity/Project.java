package com.quicksight.Project.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.quicksight.Service.entity.ServiceEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String projectName;

    private String ipAddress;

    private String projectStatus;

    private String description;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    @JsonManagedReference
    private Set<ServiceEntity> services = new HashSet<>();

    public void addService(ServiceEntity service) {
        services.add(service);
        service.setProject(this);
    }

    public void removeService(ServiceEntity service) {
        services.remove(service);
        service.setProject(null);
    }
}
