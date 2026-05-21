package com.example.projetcertitrack.backend.service;


import com.example.projetcertitrack.backend.entity.Module;
import com.example.projetcertitrack.backend.repository.ModuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService
{

    @Autowired
    private ModuleRepository moduleRepository;

    public List<Map<String, Object>> getLeastPopularModules()
    {
        List<Object[]> results = moduleRepository.findBottom5Modules(PageRequest.of(0, 5));

        return results.stream().map(result ->
        {
            Module module = (Module) result[0];
            Long count = (Long) result[1];

            Map<String, Object> data = new HashMap<>();
            data.put("id", module.getIdModule());
            data.put("nom", module.getNom());
            data.put("nombreInscrits", count);
            data.put("categorie", module.getNomCategorie());
            return data;
        }).collect(Collectors.toList());
    }
}
