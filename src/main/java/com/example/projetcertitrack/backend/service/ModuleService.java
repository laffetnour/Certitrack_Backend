package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.ImportResponse;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.entity.Module;
import com.example.projetcertitrack.backend.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModuleService
{
    private final ModuleRepository repository;
    private final CategorieModuleRepository catModRepo;
    private final MotCleRepository motCleRepo;
    @Autowired
    private NotificationService notificationService;


    public List<Module> getAll() { return repository.findAll(); }

    @Transactional
    public Module save(Module module)
    {
        boolean isNew = (module.getIdModule() == null);
        if (module.getMotCles() != null)
        {
            List<MotCle> managed = module.getMotCles().stream()
                    .map(mc ->
                    {
                        if (mc.getIdMotcle() != null)
                        {
                            return motCleRepo.findById(mc.getIdMotcle()).orElse(mc);
                        }
                        else
                        {
                            return motCleRepo.findByDescription(mc.getDescription())
                                    .orElseGet(() -> motCleRepo.save(mc));
                        }
                    })
                    .collect(Collectors.toList());
            module.setMotCles(managed);
        }
        Module savedModule = repository.save(module);
        if (isNew)
        {
            notificationService.notifyAllAdminTenants(
                    "Nouveau module ajouté",
                    "Un nouveau module nommé '" + savedModule.getNom() + "' est désormais disponible."
            );
        }

        return  savedModule;
    }

    public Module update(Long id, Module details)
    {
        Module m = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Module non trouvé"));

        m.setNom(details.getNom());
        m.setDisponibilite(details.isDisponibilite());
        m.setCategorieModule(details.getCategorieModule());

        if (details.getMotCles() != null)
        {
            m.getMotCles().clear();
            m.getMotCles().addAll(details.getMotCles());
        }

        return repository.save(m);
    }


    @Transactional
    public void delete(Long id)
    {
        Module module = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Module non trouvé"));

        module.getMotCles().clear();

        repository.save(module);
        repository.delete(module);
    }


    public Module toggleStatus(Long id)
    {
        Module m = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Module non trouvé"));
        m.setDisponibilite(!m.isDisponibilite());
        return repository.save(m);
    }

    public void activateModules(List<Long> ids)
    {
        List<Module> modules = repository.findAllById(ids);
        modules.forEach(m -> m.setDisponibilite(true));
        repository.saveAll(modules);
    }

    public void deactivateModules(List<Long> ids)
    {
        List<Module> modules = repository.findAllById(ids);
        modules.forEach(m -> m.setDisponibilite(false));
        repository.saveAll(modules);
    }

    @Transactional
    public ImportResponse importModulesExcel(MultipartFile file) throws Exception
    {
        ImportResponse response = new ImportResponse();
        int rowNumber = 0;
        boolean addedNewModules = false;

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream()))
        {
            Sheet sheet = workbook.getSheetAt(0);

            for (Row currentRow : sheet)
            {
                rowNumber++;

                if (rowNumber == 1) continue;

                try
                {
                    String nomModule = getCellValue(currentRow.getCell(0));
                    String nomCategorie = getCellValue(currentRow.getCell(1));
                    String motsClesRaw = getCellValue(currentRow.getCell(2));

                    if (nomModule == null || nomModule.isEmpty()) continue;

                    Optional<Module> existing = repository.findByNom(nomModule.trim());
                    if (existing.isEmpty())
                    {
                        addedNewModules = true;
                    }

                    Module module = repository.findByNom(nomModule.trim()).orElse(new Module());
                    module.setNom(nomModule.trim());
                    module.setDisponibilite(true);

                    if (nomCategorie != null && !nomCategorie.isEmpty())
                    {
                        categorieModule cat = catModRepo.findByNom(nomCategorie.trim())
                                .orElseGet(() -> {
                                    categorieModule newCat = new categorieModule();
                                    newCat.setNom(nomCategorie.trim());
                                    return catModRepo.save(newCat);
                                });
                        module.setCategorieModule(cat);
                    }

                    if (motsClesRaw != null && !motsClesRaw.isEmpty())
                    {
                        List<MotCle> mcs = Arrays.stream(motsClesRaw.split(";"))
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
                    response.addIgnoredLine(rowNumber);
                }
            }
        }
        if (addedNewModules && response.getSuccessCount() > 0)
        {
            notificationService.notifyAllAdminTenants(
                    "Nouveaux modules importés",
                    response.getSuccessCount() + " nouveaux modules ont été ajoutés via import Excel."
            );
        }
        return response;
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue().trim();
            case NUMERIC: return String.valueOf((int) cell.getNumericCellValue());
            default: return "";
        }
    }

}