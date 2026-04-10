package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "specialite_module")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpecialiteModule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "specialite_id")
    @JsonIgnoreProperties({"specialiteModules", "etablissement"})
    private Specialite specialite;

    @ManyToOne
    @JoinColumn(name = "module_tenant_id")
    @JsonIgnoreProperties("specialiteModules")
    private ModuleTenant moduleTenant;
    private String modeAffichage;
    private String ajoutePar;
}
