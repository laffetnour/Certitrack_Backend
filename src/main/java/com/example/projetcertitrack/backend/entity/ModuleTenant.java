package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.example.projetcertitrack.backend.entity.Module;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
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
public class ModuleTenant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean avecTest;
    private boolean estActif;

    @Temporal(TemporalType.DATE)
    private Date dateAjout;

    private Integer seuilScore;
    private Integer capacite;


    // 🔹 relation avec Tenant (1 Tenant -> 0..* ModuleTenant)
    @ManyToOne
    @JoinColumn(name = "tenant_id", nullable = false)
    @JsonBackReference
    private Tenant tenant;

    // 🔹 relation avec Module (1 Module -> 0..* ModuleTenant)
    @ManyToOne
    @JoinColumn(name = "module_id", nullable = false)
    @JsonIgnoreProperties({"moduleTenants", "hibernateLazyInitializer", "handler"})
    private Module module;

    /*@OneToMany(mappedBy = "moduleTenant", cascade = CascadeType.ALL, orphanRemoval = true)

    @JsonIgnore
    private List<SessionTest> sessions = new ArrayList<>();*/

    //@OneToMany(mappedBy = "moduleTenant", cascade = CascadeType.ALL)
    @OneToMany(mappedBy = "moduleTenant", cascade = CascadeType.ALL, orphanRemoval = true)
    //@JsonIgnore
    @JsonIgnoreProperties({"moduleTenant", "inscriptions"})
    private List<Session> sessions;


    @OneToMany(mappedBy = "moduleTenant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SpecialiteModule> specialiteModules;
}