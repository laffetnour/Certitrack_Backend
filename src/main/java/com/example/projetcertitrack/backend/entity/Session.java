package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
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

    private Integer dureeMax;
    private Integer nbreQuestionTechnique;

    @PrePersist
    @PreUpdate
    public void updateEtat() {
        // Si les dates sont nulles à ce stade, on ne fait rien pour éviter le crash
        if (this.dateDebut == null || this.dateFin == null) {
            return;
        }

        Date today = new Date();
        // On compare sans les millisecondes pour éviter les bugs de précision
        if (today.before(this.dateDebut)) {
            this.etat = EtatSession.planifiee;
        } else if (today.after(this.dateFin)) {
            this.etat = EtatSession.cloturee;
        } else {
            this.etat = EtatSession.enCours;
        }
    }


    @ManyToMany
    @JoinTable(
            name = "session_module_tenants",
            joinColumns = @JoinColumn(name = "session_id"),
            inverseJoinColumns = @JoinColumn(name = "module_tenant_id")
    )
    @JsonIgnoreProperties("sessions")
    private List<ModuleTenant> modulesTenants = new ArrayList<>();

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Inscription> inscriptions;



    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Epreuve> epreuves;


}

