package com.quicksight.alerts.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertActionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alert_id", nullable = false)
    private Alert alert;


    @Enumerated(EnumType.STRING)
    private ActionType actionType;


    private LocalDateTime timestamp;

    private String actionBy;

    @Column(length = 1024)
    private String notes;
}
