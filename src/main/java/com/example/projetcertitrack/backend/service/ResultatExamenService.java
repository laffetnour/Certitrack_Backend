package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.ResultatExamenDisplayDTO;
import com.example.projetcertitrack.backend.entity.ReservationExamen;
import com.example.projetcertitrack.backend.entity.ResultatExamen;
import com.example.projetcertitrack.backend.entity.SessionExamen;
import com.example.projetcertitrack.backend.repository.ReservationExamenRepository;
import com.example.projetcertitrack.backend.repository.ResultatExamenRepository;
import com.example.projetcertitrack.backend.repository.SessionExamenRepository;
import jakarta.transaction.Transactional;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ResultatExamenService {

    @Autowired
    private ReservationExamenRepository reservationRepo;
    @Autowired private ResultatExamenRepository resultatRepo;
    @Autowired private SessionExamenRepository sessionRepo;

    public byte[] generateTemplate(Long sessionId) {
        SessionExamen session = sessionRepo.findById(sessionId).orElseThrow();

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Import Resultats");
            Row header = sheet.createRow(0);
            String[] columns = {"Username", "Exam", "Exam date", "Score", "Result", "Proctor Name"};
            for (int i = 0; i < columns.length; i++) header.createCell(i).setCellValue(columns[i]);
            int rowIdx = 1;
            for (ReservationExamen res : session.getReservations()) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(res.getUsernameCertiport());
                row.createCell(1).setCellValue(session.getModule().getNom());
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) { throw new RuntimeException("Erreur Excel"); }
    }

    /*@Transactional
    public void importResultats(MultipartFile file, Long sessionId) throws Exception {
        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);
        SessionExamen session = sessionRepo.findById(sessionId).orElseThrow();

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            String username = row.getCell(0).getStringCellValue();

            Optional<ReservationExamen> resOpt = session.getReservations().stream()
                    .filter(r -> r.getUsernameCertiport().equalsIgnoreCase(username))
                    .findFirst();

            if (resOpt.isPresent()) {
                ResultatExamen res = new ResultatExamen();
                res.setReservation(resOpt.get());
                res.setScore((int) row.getCell(3).getNumericCellValue());
                res.setResultat(row.getCell(4).getStringCellValue());
                res.setProctorName(row.getCell(5).getStringCellValue());
                res.setDateExamen(LocalDateTime.now());
                resultatRepo.save(res);
            }
        }
    }*/

    // Dans ResultatExamenService.java

    public List<String> importResultats(MultipartFile file, Long sessionId) throws Exception {
        List<String> errors = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);
        SessionExamen session = sessionRepo.findById(sessionId).orElseThrow();
        String nomModuleAttendu = session.getModule().getNom();
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null || row.getCell(0) == null) continue;

            String username = row.getCell(0).getStringCellValue();
            String examName = (row.getCell(1) != null) ? row.getCell(1).getStringCellValue() : "";
            int ligneReelle = i ;

            if (!examName.equalsIgnoreCase(nomModuleAttendu)) {
                errors.add("Ligne " + ligneReelle + " : L'examen '" + examName + "' ne correspond pas au module de la session '" + nomModuleAttendu + "'.");
                continue;
            }

            Optional<ReservationExamen> resOpt = session.getReservations().stream()
                    .filter(r -> r.getUsernameCertiport().equalsIgnoreCase(username))
                    .findFirst();

            if (resOpt.isEmpty()) {
                errors.add("Ligne " + ligneReelle + " : L'username '" + username + "' n'est pas inscrit à cette session.");
                continue;
            }

            ReservationExamen reservation = resOpt.get();

            if (resultatRepo.existsByReservationId(reservation.getId())) {
                errors.add("Ligne " + ligneReelle + " : Un résultat existe déjà pour '" + username + "'.");
                continue;
            }
            ResultatExamen res = new ResultatExamen();
            res.setReservation(reservation);
            res.setNomExamen(examName);
            res.setScore((int) row.getCell(3).getNumericCellValue());
            res.setResultat(row.getCell(4).getStringCellValue());
            res.setProctorName(row.getCell(5).getStringCellValue());
            res.setDateExamen(LocalDateTime.now());
            resultatRepo.save(res);
        }
        return errors;
    }

    public List<ResultatExamenDisplayDTO> getResultatsBySession(Long sessionId) {
        return resultatRepo.findBySessionId(sessionId).stream().map(res -> new ResultatExamenDisplayDTO(
                res.getId(),
                res.getReservation().getCandidat().getNom() + " " + res.getReservation().getCandidat().getPrenom(),
                res.getReservation().getUsernameCertiport(),
                res.getReservation().getSessionExamen().getNomExamen(),
                res.getScore(),
                res.getResultat(),
                res.getProctorName(),
                res.getDateExamen()
        )).collect(Collectors.toUnmodifiableList());
    }

    /*public List<ResultatExamenDisplayDTO> getMyResults(Long candidatId) {
        return resultatRepo.findByCandidatId(candidatId).stream().map(res -> new ResultatExamenDisplayDTO(
                res.getId(),
                null,
                res.getReservation().getUsernameCertiport(),
                res.getReservation().getSessionExamen().getModule().getNom(),
                res.getScore(),
                res.getResultat(),
                res.getProctorName(),
                res.getReservation().getSessionExamen().getDateHeureExamen()
        )).collect(Collectors.toList());
    }*/

    public List<ResultatExamenDisplayDTO> getAllCandidatResults(Long candidatId) {
        return resultatRepo.findAllResultsByCandidat(candidatId).stream()
                .map(res -> {
                    String nomModule = "Inconnu";
                    if (res.getReservation() != null &&
                            res.getReservation().getInscription() != null &&
                            res.getReservation().getInscription().getModuleTenant() != null &&
                            res.getReservation().getInscription().getModuleTenant().getModule() != null) {
                        nomModule = res.getReservation().getInscription().getModuleTenant().getModule().getNom();
                    }

                    return new ResultatExamenDisplayDTO(
                            res.getId(),
                            null,
                            res.getReservation().getUsernameCertiport(),
                            nomModule,
                            res.getScore(),
                            res.getResultat(),
                            res.getProctorName(),
                            res.getDateExamen()
                    );
                }).collect(Collectors.toList());
    }
}
