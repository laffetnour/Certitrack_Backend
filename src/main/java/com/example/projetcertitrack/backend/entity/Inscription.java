package com.example.projetcertitrack.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Inscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idInscription;

    @CreationTimestamp
    private LocalDateTime dhCreation;

    private Date dateApprobation;
    private boolean approuvee;

    @ManyToOne
    @JoinColumn(name = "candidat_id")
    private Utilisateur candidat;

    /*@ManyToOne
    @JoinColumn(name = "session_insc_id")
    private SessionInscription sessionInscription;*/
    @ManyToOne
    @JoinColumn(name = "session_id")
    private Session session;
}
