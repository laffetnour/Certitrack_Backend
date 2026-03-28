package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
    @Lob // Indique un objet volumineux
    @Column(name = "image", columnDefinition = "LONGTEXT") // Spécifique pour MySQL
    private String image;
    private String adresse;

    @ManyToMany(mappedBy = "etablissements")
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
    @JoinColumn(name = "tenant_id", nullable = false)
    @JsonBackReference
    private Tenant tenant;

    // Pour afficher l'ID du Tenant dans le JSON de sortie
    @JsonProperty("idTenant")
    public void setIdTenant(Long idTenant) {
        if (idTenant != null) {
            this.tenant = new Tenant();
            this.tenant.setIdTenant(idTenant); // Assurez-vous que le nom du setter correspond
        }
    }

    // OPTIONNEL : Pour renvoyer l'ID vers Angular si besoin
    @JsonProperty("idTenant")
    public Long getIdTenant() {
        return (tenant != null) ? tenant.getIdTenant() : null;
    }
}
