package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Configuration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomPlateforme; // Ex: "Smartfuture CertiTrack"
    private String theme = "light";

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String logoSociete; // Le logo global en Base64



    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({
            "configurationsGerees",
            "contacts",
            "etablissements",
            "specialite",
            "tenant",
            "photo", "motDePasse", "dateNais", "emailProfessionnel","nom","prenom","role","statut",
            "dateCreation"
    })
    private Utilisateur user;

    @JsonProperty("user_id")
    public void setUserById(Long idUtilisateur) {
        if (idUtilisateur != null) {
            this.user = new Utilisateur();
            this.user.setIdUtilisateur(idUtilisateur); // Assure-toi que le nom du setter correspond à ton entité Utilisateur
        }
    }
}