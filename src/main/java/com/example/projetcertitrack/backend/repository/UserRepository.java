package com.example.projetcertitrack.backend.repository;


import com.example.projetcertitrack.backend.entity.User;
import org.springframework.context.annotation.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    List<User> findByRoleAndNomEtablissement(com.example.projetcertitrack.backend.entity.Role role, String nomEtablissement);
}