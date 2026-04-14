package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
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
public class SessionTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSessionTest;

    private String titre;

    @Temporal(TemporalType.DATE)
    private Date dateDebut;

    @Temporal(TemporalType.DATE)
    private Date dateFin;

    @Enumerated(EnumType.STRING)
    private EtatSession etat; // Enum : enCours, cloturee

    private int dureeMax; // en minutes ou heures selon besoin

    private int nbreQuestionTechnique;

    private int nbreQuestionComportementale;

    // 🔹 Relation avec ModuleTenant (1 SessionTest → 1 ModuleTenant)
    /*@ManyToOne
    @JoinColumn(name = "module_tenant_id", nullable = false)
    @JsonBackReference
    private ModuleTenant moduleTenant;*/

    /*@ManyToOne
    @JoinColumn(name = "module_tenant_id", nullable = false)
    @JsonIgnoreProperties("sessions") // On ignore juste la liste des sessions dans ModuleTenant
    private ModuleTenant moduleTenant;*/
    @ManyToOne
    @JoinColumn(name = "module_tenant_id", nullable = false)
    @JsonIgnoreProperties({"sessions", "tenant"}) // Empêche de charger les listes du parent
    private ModuleTenant moduleTenant;

    /*@OneToMany(mappedBy = "sessionTest", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore // ou JsonManagedReference si tu veux gérer la sérialisation
    private List<Inscription> inscriptions;*/
}
