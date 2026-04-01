package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.CSVModuleDTO;
import com.example.projetcertitrack.backend.dto.ImportResponse;
import com.example.projetcertitrack.backend.entity.CategorieQuestion;
import com.example.projetcertitrack.backend.entity.Module;
import com.example.projetcertitrack.backend.entity.MotCle;
import com.example.projetcertitrack.backend.entity.categorieModule;
import com.example.projetcertitrack.backend.repository.CategorieModuleRepository;
import com.example.projetcertitrack.backend.repository.CategorieQuestionRepository;
import com.example.projetcertitrack.backend.repository.ModuleRepository;
import com.example.projetcertitrack.backend.repository.MotCleRepository;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModuleService {
    private final ModuleRepository repository;
    private final CategorieModuleRepository catModRepo;
    private final CategorieQuestionRepository catQueRepo;
    private final MotCleRepository motCleRepo;

    public List<Module> getAll() { return repository.findAll(); }

    public List<Module> getByCategorie(Long idCat) {
        return repository.findByCategorieModuleId(idCat);
    }


    public Module save(Module module) {
        return repository.save(module);
    }

    public Module update(Long id, Module details) {
        Module m = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Module non trouvé"));

        m.setNom(details.getNom());
        m.setSeuilScore(details.getSeuilScore());
        m.setDureeQCM(details.getDureeQCM());
        m.setDisponibilite(details.isDisponibilite());
        m.setCategorieModule(details.getCategorieModule());


        if (details.getMotCles() != null) {
            m.getMotCles().clear();
            m.getMotCles().addAll(details.getMotCles());
        }

        return repository.save(m);
    }


    @Transactional
    public void delete(Long id) {
        Module module = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));


        module.getMotCles().clear();
        module.getCategories().clear();

        repository.save(module);
        repository.delete(module);
    }



    public Module toggleStatus(Long id) {
        Module m = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Module non trouvé"));
        m.setDisponibilite(!m.isDisponibilite());
        return repository.save(m);
    }


    public void activateModules(List<Long> ids) {
        List<Module> modules = repository.findAllById(ids);
        modules.forEach(m -> m.setDisponibilite(true));
        repository.saveAll(modules);
    }

    public void deactivateModules(List<Long> ids) {
        List<Module> modules = repository.findAllById(ids);
        modules.forEach(m -> m.setDisponibilite(false));
        repository.saveAll(modules);
    }


    @Transactional


    public ImportResponse importModulesCSV(MultipartFile file) throws Exception {
        ImportResponse response = new ImportResponse();
        int currentLine = 1;

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            CsvToBean<CSVModuleDTO> csvToBean = new CsvToBeanBuilder<CSVModuleDTO>(reader)
                    .withType(CSVModuleDTO.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();

            List<CSVModuleDTO> dtos = csvToBean.parse();

            for (CSVModuleDTO dto : dtos) {
                currentLine++;
                try {

                    String[] catNames = dto.getCatQuestions().split(";");
                    List<CategorieQuestion> categoriesFound = new ArrayList<>();

                    for (String name : catNames) {
                        Optional<CategorieQuestion> cq = catQueRepo.findByNom(name.trim());

                        cq.ifPresent(categoriesFound::add);
                    }


                    if (categoriesFound.isEmpty()) {
                        response.addIgnoredLine(currentLine);
                        continue;
                    }


                    Module module = repository.findByNom(dto.getNom().trim())
                            .orElse(new Module());

                    module.setNom(dto.getNom().trim());
                    module.setSeuilScore(dto.getSeuilScore());
                    module.setDureeQCM(dto.getDureeQCM());
                    module.setDisponibilite(true);


                    module.setCategories(categoriesFound);


                    categorieModule catMod = catModRepo.findByNom(dto.getCategorieNom().trim())
                            .orElseGet(() -> {
                                categorieModule newCat = new categorieModule();
                                newCat.setNom(dto.getCategorieNom().trim());
                                return catModRepo.save(newCat);
                            });
                    module.setCategorieModule(catMod);


                    if (dto.getMotsCles() != null && !dto.getMotsCles().isEmpty()) {
                        List<MotCle> mcs = Arrays.stream(dto.getMotsCles().split(";"))
                                .map(String::trim)
                                .filter(s -> !s.isEmpty())
                                .map(desc -> motCleRepo.findByDescription(desc)
                                        .orElseGet(() -> {
                                            MotCle nm = new MotCle();
                                            nm.setDescription(desc);
                                            return motCleRepo.save(nm);
                                        }))
                                .collect(Collectors.toList());
                        module.setMotCles(mcs);
                    }

                    repository.save(module);
                    response.setSuccessCount(response.getSuccessCount() + 1);

                } catch (Exception e) {
                    response.addIgnoredLine(currentLine);
                }
            }
        }
        return response;
    }
}