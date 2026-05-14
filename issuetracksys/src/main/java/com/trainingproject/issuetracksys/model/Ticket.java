package com.trainingproject.issuetracksys.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket extends BaseEntity {

    private String title;
    
    @Column(length = 2000)
    private String description;
    
    private String category;
    private String priority; // HIGH, MEDIUM, LOW
    private String status;   // OPEN, IN_PROGRESS, CLOSED

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    private Integer rating; // 1-5 stars
    private String workerStatus; // PENDING, COMPLETED

    @OneToMany(mappedBy = "ticket", fetch = FetchType.EAGER)
    private java.util.List<Comment> comments;
}
