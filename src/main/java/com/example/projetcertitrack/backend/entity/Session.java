package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;

    @Temporal(TemporalType.DATE)
    private Date dateDebut;

    @Temporal(TemporalType.DATE)
    private Date dateFin;

    @Enumerated(EnumType.STRING)
    private EtatSession etat;

    // 🔹 seulement si module avec test
    private Integer dureeMax;
    private Integer nbreQuestionTechnique;

    @ManyToOne
    @JoinColumn(name = "module_tenant_id")
    @JsonIgnoreProperties({"sessions", "tenant"})
    private ModuleTenant moduleTenant;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Inscription> inscriptions;
}

