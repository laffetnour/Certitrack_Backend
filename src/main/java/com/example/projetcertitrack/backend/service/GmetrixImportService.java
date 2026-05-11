

package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.ImportGmetrixResult;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.text.SimpleDateFormat;
import java.util.*;

@Service
@RequiredArgsConstructor
public class GmetrixImportService {

    private final CandidatRepository candidatRepo;
    private final UserRepository userRepository;
    private final InscriptionRepository inscriptionRepo;
    private final ScoreGMetrixRepository scoreRepo;
    private final EtablissementRepository etablissementRepo;

    @Transactional
    public ImportGmetrixResult importExcel(MultipartFile file, Long etabId) throws Exception {

        Etablissement etab = etablissementRepo.findById(etabId)
                .orElseThrow(() -> new RuntimeException("Établissement introuvable"));

        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);


        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");

        ImportGmetrixResult result = new ImportGmetrixResult();
        result.setTotal(sheet.getLastRowNum());

        int success = 0;
        int errors = 0;

        // Pour détecter les doublons au sein même du fichier Excel (Candidat + Module)
        Map<String, Integer> countsInFile = new HashMap<>();
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String testName = getCell(row.getCell(1));
            String email = getCell(row.getCell(5)).toLowerCase();

            if (!email.isEmpty() && !testName.isEmpty()) {
                String key = email + "|" + testName.toLowerCase();
                countsInFile.put(key, countsInFile.getOrDefault(key, 0) + 1);
            }
        }

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {

            Row row = sheet.getRow(i);
            if (row == null) continue;

            try {
                String testName = getCell(row.getCell(1));
                String email = getCell(row.getCell(5));
                String dateStr = getCell(row.getCell(6));
                String mode = getCell(row.getCell(7));
                float percent = parsePercent(row.getCell(8));
                float scoreVal = parseNumeric(row.getCell(9));
                String classroom = getCell(row.getCell(10));
                String code = getCell(row.getCell(11));
                String duration = getCell(row.getCell(12));

                // 1. VERIFICATION MODE TRAINING
                if ("Training".equalsIgnoreCase(mode)) {
                    errors++;
                    result.getErrorLines().add("Ligne " + (i) + " : est en mode training (Import refusé)");
                    continue;
                }

                // 2. VERIFICATION DOUBLON DANS LE FICHIER
                String key = email.toLowerCase() + "|" + testName.toLowerCase();
                if (countsInFile.getOrDefault(key, 0) > 1) {
                    errors++;
                    result.getErrorLines().add("Ligne " + i + " : il y a doublon pour le candidat " + email + " dans le module " + testName + " (Présent plusieurs fois dans le fichier).");
                    continue;
                }

                if (email == null || email.trim().isEmpty()) {
                    errors++;
                    result.getErrorLines().add("Ligne " + i + " : email vide");
                    continue;
                }

                Utilisateur user = userRepository.findByEmailProfessionnel(email)
                        .orElse(null);

                if (user == null) {
                    errors++;
                    result.getErrorLines().add("Ligne " + i + " : utilisateur introuvable (" + email + ")");
                    continue;
                }

                if (!(user instanceof Candidat candidat)) {
                    errors++;
                    result.getErrorLines().add("Ligne " + i + " : cet utilisateur n'est pas un candidat (" + email + ")");
                    continue;
                }

                boolean belongsToEtab = candidat.getEtablissements().stream()
                        .anyMatch(e -> e.getIdEtab().equals(etabId));

                if (!belongsToEtab) {
                    errors++;
                    result.getErrorLines().add("Ligne " + i + " : le candidat " + email + " n'appartient pas à cet établissement.");
                    continue;
                }

                /*List<Inscription> inscriptionsModule = inscriptionRepo.findByCandidat_IdUtilisateur(candidat.getIdUtilisateur())
                        .stream()
                        .filter(ins -> ins.getModuleTenant() != null &&
                                ins.getModuleTenant().getModule().getNom().equalsIgnoreCase(testName))
                        .sorted(Comparator.comparing(Inscription::getIdInscription))
                        .toList();

                if (inscriptionsModule.isEmpty()) {
                    errors++;
                    result.getErrorLines().add("Ligne " + i + " : aucune inscription trouvée pour le module " + testName);
                    continue;
                }

                Inscription inscriptionCible = null;

                for (Inscription ins : inscriptionsModule) {
                    boolean estCloturee = ins.getSession() != null && ins.getSession().getEtat() == EtatSession.cloturee;

                    boolean nApasDeScore = !scoreRepo.existsByInscription_IdInscription(ins.getIdInscription());

                    if (estCloturee && nApasDeScore) {
                        inscriptionCible = ins;
                        break;
                    }
                }

                if (inscriptionCible == null) {
                    errors++;
                    result.getErrorLines().add("Ligne " + i + " : Import impossible. Aucune session clôturée disponible sans score pour " + testName);
                    continue;
                }*/


                // 3. RECHERCHE DE L'INSCRIPTION UNIQUE (SANS CONDITION DE SESSION)
                // On cherche l'inscription du candidat pour ce module dans cet établissement
                Inscription inscriptionCible = inscriptionRepo.findByCandidat_IdUtilisateur(candidat.getIdUtilisateur())
                        .stream()
                        .filter(ins -> ins.getModuleTenant() != null &&
                                ins.getModuleTenant().getModule().getNom().equalsIgnoreCase(testName))
                        .findFirst() // On prend la seule et unique inscription
                        .orElse(null);

                if (inscriptionCible == null) {
                    errors++;
                    result.getErrorLines().add("Ligne " + (i + 1) + " : aucune inscription trouvée pour le candidat " + email + " au module " + testName);
                    continue;
                }

                ScoreGMetrix entity = new ScoreGMetrix();

                entity.setInscription(inscriptionCible);
                entity.setCandidat(candidat);
                entity.setEtablissement(etab);
                entity.setNomSimulateur(testName);
                entity.setMode(mode);
                entity.setScore(scoreVal);
                entity.setScorePercent(percent);
                entity.setClassroom(classroom);
                entity.setCodeGmetrix(code);
                entity.setDuree(duration);

                entity.setDatePassage(
                        dateStr.isEmpty()
                                ? new Date()
                                : dateFormat.parse(dateStr)
                );

                scoreRepo.save(entity);

                success++;

            } catch (Exception e) {
                errors++;
                result.getErrorLines().add("Ligne " + i + " : " + e.getMessage());
                e.printStackTrace();
            }
        }

        workbook.close();

        result.setSuccess(success);
        result.setErrors(errors);

        return result;
    }

    private String getCell(Cell cell) {
        if (cell == null) return "";

        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
            return sdf.format(cell.getDateCellValue());
        }

        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue().trim();
    }

    private float parsePercent(Cell cell) {
        if (cell == null) return 0f;
        try {
            if (cell.getCellType() == CellType.NUMERIC)
                return (float) cell.getNumericCellValue() * 100;

            return Float.parseFloat(cell.getStringCellValue().replace("%", ""));
        } catch (Exception e) {
            return 0f;
        }
    }

    private float parseNumeric(Cell cell) {
        if (cell == null) return 0f;
        try {
            if (cell.getCellType() == CellType.NUMERIC)
                return (float) cell.getNumericCellValue();

            return Float.parseFloat(cell.getStringCellValue());
        } catch (Exception e) {
            return 0f;
        }
    }
}