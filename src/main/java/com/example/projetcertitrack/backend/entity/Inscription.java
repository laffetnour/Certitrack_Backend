package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(uniqueConstraints = {
        // Un candidat s'inscrit à un module spécifique au sein d'une session
        @UniqueConstraint(columnNames = {"candidat_id", "session_id", "module_tenant_id"})
})
public class Inscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idInscription;

    @CreationTimestamp
    private LocalDateTime dhCreation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidat_id")
    private Utilisateur candidat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private Session session;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_tenant_id")
    private ModuleTenant moduleTenant;;

    //ajouter gmetrix
    /*@OneToMany(mappedBy = "inscription", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ScoreGMetrix> scoresGmetrix;*/
    @OneToMany(mappedBy = "inscription")
    @JsonIgnore
    private List<ScoreGMetrix> scoresGmetrix;

    // 🔥 AJOUT IMPORTANT
    @OneToOne(mappedBy = "inscription", cascade = CascadeType.ALL)
    private ReservationExamen reservationExamen;
}
