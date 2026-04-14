package com.example.projetcertitrack.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionInscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomSession;
    private LocalDateTime dateDebutInsc;
    private LocalDateTime dateFinInsc;

    @ManyToOne
    @JoinColumn(name = "module_tenant_id")
    private ModuleTenant moduleTenant;

    @JsonIgnore
    @OneToMany(mappedBy = "sessionInscription", cascade = CascadeType.ALL)
    private List<Inscription> inscriptions;
}
