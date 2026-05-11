package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Etablissement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEtab;

    private String nom;
    private boolean statut;
    private String adresse;

    /*@ManyToMany(mappedBy = "etablissements")
    @JsonIgnore
    private List<Utilisateur> utilisateurs;*/
    @OneToMany(mappedBy = "etablissement")
    @JsonIgnore
    private List<Utilisateur> utilisateurs;

    @ManyToMany
    @JoinTable(
            name = "etablissement_specialite",
            joinColumns = @JoinColumn(name = "etablissement_id"),
            inverseJoinColumns = @JoinColumn(name = "specialite_id")
    )
    private List<Specialite> specialites;

    @ManyToOne
    @JoinColumn(name = "tenant_id", nullable = true)
    //@JsonBackReference
    @JsonIgnoreProperties({"etablissements", "utilisateurs", "moduleTenants"})
    private Tenant tenant;


    @JsonProperty("idTenant")
    public void setIdTenant(Long idTenant) {
        if (idTenant != null) {
            this.tenant = new Tenant();
            this.tenant.setIdTenant(idTenant);
        }
    }


    @JsonProperty("idTenant")
    public Long getIdTenant() {
        return (tenant != null) ? tenant.getIdTenant() : null;
    }

    @OneToMany(mappedBy = "etablissement", cascade = CascadeType.ALL)
    @JsonIgnore // Pour éviter les boucles infinies lors de la sérialisation JSON
    private List<SessionExamen> sessionsExamens;
}
