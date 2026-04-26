/*package com.example.projetcertitrack.backend.service;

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
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GmetrixImportService {

    private final CandidatRepository candidatRepo;
    private final InscriptionRepository inscriptionRepo;
    private final ScoreGMetrixRepository scoreRepo;

    @Transactional
    public ImportGmetrixResult importExcel(MultipartFile file) throws Exception {

        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");

        ImportGmetrixResult result = new ImportGmetrixResult();
        result.setTotal(sheet.getLastRowNum());

        int success = 0;
        int errors = 0;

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

                // =========================
                // 1. CHECK CANDIDAT
                // =========================
                Candidat candidat = candidatRepo.findByEmailProfessionnel(email)
                        .orElse(null);

                if (candidat == null) {
                    errors++;
                    result.getErrorLines().add("Ligne " + i + " : candidat introuvable (" + email + ")");
                    continue;
                }

                // =========================
                // 2. CHECK INSCRIPTION
                // =========================
                List<Inscription> inscriptions =
                        inscriptionRepo.findByCandidat_IdUtilisateur(candidat.getIdUtilisateur());

                Inscription match = inscriptions.stream()
                        .filter(ins -> ins.getModuleTenant()
                                .getModule()
                                .getNom()
                                .equalsIgnoreCase(testName))
                        .findFirst()
                        .orElse(null);

                if (match == null) {
                    errors++;
                    result.getErrorLines().add("Ligne " + i + " : inscription non trouvée pour test " + testName);
                    continue;
                }

                // =========================
                // 3. SAVE SCORE
                // =========================
                ScoreGMetrix entity = new ScoreGMetrix();
                entity.setInscription(match);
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
                result.getErrorLines().add("Ligne " + i + " : erreur technique");
            }
        }

        workbook.close();

        result.setSuccess(success);
        result.setErrors(errors);

        return result;
    }

    // =========================
    // HELPERS
    // =========================
    private String getCell(Cell cell) {
        if (cell == null) return "";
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
}*/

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
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GmetrixImportService {

    private final CandidatRepository candidatRepo;
    private final UserRepository userRepository;
    private final InscriptionRepository inscriptionRepo;
    private final ScoreGMetrixRepository scoreRepo;

    @Transactional
    public ImportGmetrixResult importExcel(MultipartFile file) throws Exception {

        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        /*SimpleDateFormat dateFormat =
                new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");*/

        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");

        ImportGmetrixResult result = new ImportGmetrixResult();
        result.setTotal(sheet.getLastRowNum());

        int success = 0;
        int errors = 0;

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

                // =========================
                // 1. EMAIL CHECK (UTILISATEUR)
                // =========================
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

                // =========================
                // 2. INSCRIPTIONS
                // =========================
                List<Inscription> inscriptions =
                        inscriptionRepo.findByCandidat_IdUtilisateur(candidat.getIdUtilisateur());

                Inscription match = inscriptions.stream()
                        .filter(ins ->
                                ins.getModuleTenant() != null &&
                                        ins.getModuleTenant().getModule() != null &&
                                        ins.getModuleTenant().getModule().getNom() != null &&
                                        ins.getModuleTenant().getModule().getNom().equalsIgnoreCase(testName)
                        )
                        .findFirst()
                        .orElse(null);

                if (match == null) {
                    errors++;
                    result.getErrorLines().add(
                            "Ligne " + i +
                                    " : inscription introuvable pour " + email +
                                    " et test " + testName
                    );
                    continue;
                }

                // =========================
                // 3. SAVE SCORE
                // =========================
                ScoreGMetrix entity = new ScoreGMetrix();
                entity.setInscription(match);
                entity.setCandidat(candidat);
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
                //result.getErrorLines().add("Ligne " + i + " : erreur technique");
                result.getErrorLines().add("Ligne " + i + " : " + e.getMessage());
                e.printStackTrace(); // Pour voir l'erreur exacte dans la console Spring
            }
        }

        workbook.close();

        result.setSuccess(success);
        result.setErrors(errors);

        return result;
    }

    // =========================
    // HELPERS
    // =========================
    /*private String getCell(Cell cell) {
        if (cell == null) return "";
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue().trim();
    }*/
    private String getCell(Cell cell) {
        if (cell == null) return "";

        // SI c'est une date numérique dans Excel
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            // On définit le format que l'on veut récupérer en String
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
            return sdf.format(cell.getDateCellValue());
        }

        // Sinon, comportement normal (transformation en String)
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