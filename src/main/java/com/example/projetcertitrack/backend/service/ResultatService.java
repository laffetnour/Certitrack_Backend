package com.example.projetcertitrack.backend.service;

import com.example.projetcertitrack.backend.dto.ResultatSessionDTO;
import com.example.projetcertitrack.backend.entity.*;
import com.example.projetcertitrack.backend.repository.EpreuveRepository;
import com.example.projetcertitrack.backend.repository.InscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@Service
@RequiredArgsConstructor
public class ResultatService {

    private final InscriptionRepository inscriptionRepository;
    private final EpreuveRepository epreuveRepository;

    public List<ResultatSessionDTO> getResultatsAdmin(
            Long tenantId,
            Long sessionId,
            LocalDateTime dateDebut,
            LocalDateTime dateFin,
            Long etabId
    ) {

        /*List<Inscription> inscriptions =
                inscriptionRepository.findForAdmin(tenantId, sessionId, null, null);*/
        Date d1 = (dateDebut != null)
                ? Date.from(dateDebut.atZone(ZoneId.systemDefault()).toInstant())
                : null;

        Date d2 = (dateFin != null)
                ? Date.from(dateFin.atZone(ZoneId.systemDefault()).toInstant())
                : null;

        List<Inscription> inscriptions =
                inscriptionRepository.findForAdmin(tenantId, sessionId, d1, d2);

        return inscriptions.stream()
                .filter(inscription -> {

                    Candidat candidat = (Candidat) Hibernate.unproxy(inscription.getCandidat());

                    /*return candidat.getEtablissements().stream()
                            .anyMatch(e -> e.getIdEtab().equals(etabId));*/
                    return candidat.getEtablissement() != null
                            && candidat.getEtablissement().getIdEtab().equals(etabId);
                })
                .map(inscription -> {

                    Candidat candidat = (Candidat) Hibernate.unproxy(inscription.getCandidat());
                    Session session = inscription.getSession();
                    ModuleTenant mt = inscription.getModuleTenant();

                    ResultatSessionDTO dto = ResultatSessionDTO.builder()
                            .nom(candidat.getNom())
                            .prenom(candidat.getPrenom())
                            .email(candidat.getEmailProfessionnel())
                            .identifiantSpecifique(candidat.getIdentifiantSpecifique())
                            .dateNaissance(candidat.getDateNais())
                            .module(mt.getModule().getNom())
                            .session(session.getTitre())
                            .specialite(
                                    candidat.getSpecialite() != null
                                            ? candidat.getSpecialite().getNom()
                                            : "-"
                            )

                            // ✔ SESSION DATES
                            .dateDebutSession(
                                    session.getDateDebut() != null
                                            ? new java.sql.Date(session.getDateDebut().getTime()).toLocalDate()
                                            : null
                            )
                            .dateFinSession(
                                    session.getDateFin() != null
                                            ? new java.sql.Date(session.getDateFin().getTime()).toLocalDate()
                                            : null
                            )

                            // ✔ INSCRIPTION DATE
                            .dateInscription(
                                    inscription.getDhCreation()
                            )

                            .build();

                    // âge
                    if (candidat.getDateNais() != null) {
                        dto.setAge(
                                Period.between(candidat.getDateNais(), LocalDate.now()).getYears()
                        );
                    }

                    // ✔ ÉPREUVE (score + date passage)
                    if (mt.isAvecTest()) {

                        Optional<Epreuve> epreuveOpt =
                                epreuveRepository.findEpreuve(
                                        candidat.getIdUtilisateur(),
                                        session.getId(),
                                        mt.getId()
                                );

                        if (epreuveOpt.isPresent()) {
                            Epreuve epreuve = epreuveOpt.get();

                            dto.setScore(epreuve.getScore());
                            dto.setDuree(epreuve.getDuree());
                            dto.setStatus(epreuve.getStatus().name());

                            // ✔ DATE PASSAGE ÉPREUVE
                            dto.setDatePassageEpreuve(
                                    epreuve.getDhEpreuve() != null
                                            ? epreuve.getDhEpreuve().toInstant()
                                            .atZone(ZoneId.systemDefault())
                                            .toLocalDateTime()
                                            : null
                            );
                        }
                    }

                    return dto;
                })
                .collect(Collectors.toList());
    }

    // ===========================
    // EXPORT EXCEL
    // ===========================
    public ByteArrayResource exportResultatsExcel(
            Long tenantId,
            Long sessionId,
            LocalDateTime dateDebut,
            LocalDateTime dateFin,
            Long etabId
    ) {

        List<ResultatSessionDTO> data =
                getResultatsAdmin(tenantId, sessionId, dateDebut, dateFin, etabId);

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Résultats");

            Row header = sheet.createRow(0);

            String[] columns = {
                    "Nom", "Prénom", "Email", "Identifiant",
                    "Date Naissance", "Âge", "Spécialité",
                    "Module", "Session",
                    "Début session", "Fin session",
                    "Date inscription",
                    "Date passage épreuve",
                    "Score", "Durée", "Status"
            };

            for (int i = 0; i < columns.length; i++) {
                header.createCell(i).setCellValue(columns[i]);
            }

            int rowIdx = 1;

            for (ResultatSessionDTO r : data) {
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(r.getNom());
                row.createCell(1).setCellValue(r.getPrenom());
                row.createCell(2).setCellValue(r.getEmail());
                row.createCell(3).setCellValue(r.getIdentifiantSpecifique());

                row.createCell(4).setCellValue(
                        r.getDateNaissance() != null ? r.getDateNaissance().toString() : ""
                );

                row.createCell(5).setCellValue(r.getAge() != null ? r.getAge() : 0);
                row.createCell(6).setCellValue(r.getSpecialite());
                row.createCell(7).setCellValue(r.getModule());
                row.createCell(8).setCellValue(r.getSession());

                row.createCell(9).setCellValue(
                        r.getDateDebutSession() != null ? r.getDateDebutSession().toString() : ""
                );

                row.createCell(10).setCellValue(
                        r.getDateFinSession() != null ? r.getDateFinSession().toString() : ""
                );

                // ✔ INSCRIPTION
                row.createCell(11).setCellValue(
                        r.getDateInscription() != null ? r.getDateInscription().toString() : ""
                );

                // ✔ ÉPREUVE
                row.createCell(12).setCellValue(
                        r.getDatePassageEpreuve() != null ? r.getDatePassageEpreuve().toString() : ""
                );

                row.createCell(13).setCellValue(r.getScore() != null ? r.getScore() : 0);
                row.createCell(14).setCellValue(r.getDuree() != null ? r.getDuree() : 0);
                row.createCell(15).setCellValue(r.getStatus());
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);

            return new ByteArrayResource(out.toByteArray());

        } catch (Exception e) {
            throw new RuntimeException("Erreur export Excel", e);
        }
    }
}
