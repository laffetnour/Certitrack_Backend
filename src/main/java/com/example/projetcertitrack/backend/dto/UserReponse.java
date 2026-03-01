package com.example.projetcertitrack.backend.dto;

import com.example.projetcertitrack.backend.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserReponse {
    private Long id;
    private String nom;
    private String prenom;
    private String username;
    private String nomEtablissement;
    private Role role;
    private boolean enabled;

}
