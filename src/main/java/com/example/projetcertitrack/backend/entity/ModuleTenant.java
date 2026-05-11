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
@Getter @Setter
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


    @ManyToOne
    @JoinColumn(name = "tenant_id", nullable = false)
    @JsonBackReference
    private Tenant tenant;

    @ManyToOne
    @JoinColumn(name = "module_id", nullable = false)
    @JsonIgnoreProperties({"moduleTenants", "hibernateLazyInitializer", "handler"})
    private Module module;


    @ManyToMany(mappedBy = "modulesTenants", fetch = FetchType.EAGER)
    @JsonIgnore
    private List<Session> sessions = new ArrayList<>();


    @OneToMany(mappedBy = "moduleTenant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SpecialiteModule> specialiteModules;


    //@ManyToMany(mappedBy = "modulesAutorises")
    /*@ManyToMany(mappedBy = "moduleAutorise")
    @JsonIgnore
    private List<SessionExamen> sessionsExamens;*/
}