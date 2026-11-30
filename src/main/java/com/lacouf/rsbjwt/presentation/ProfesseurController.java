package com.lacouf.rsbjwt.presentation;

import com.lacouf.rsbjwt.exception.candidature.CandidatureIntrouvableException;
import com.lacouf.rsbjwt.exception.evaluation.EvaluationMilieuStageIntrouvableException;
import com.lacouf.rsbjwt.exception.offre.OffreIntrouvableException;
import com.lacouf.rsbjwt.exception.utilisateur.DepartementInvalideException;
import com.lacouf.rsbjwt.exception.utilisateur.EmailExistantException;
import com.lacouf.rsbjwt.exception.utilisateur.MatriculeExistantException;
import com.lacouf.rsbjwt.exception.utilisateur.MotDePasseNonCorrespondantException;
import com.lacouf.rsbjwt.exception.utilisateur.NumeroTelephoneExistantException;
import com.lacouf.rsbjwt.exception.utilisateur.UtilisateurIntrouvableException;
import com.lacouf.rsbjwt.service.dto.candidature.CandidatureDTO;
import com.lacouf.rsbjwt.service.dto.candidature.ResumeStageEtudiantDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.EtudiantDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.InscriptionProfesseurDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.ProfesseurDTO;
import com.lacouf.rsbjwt.service.ProfesseurService;
import com.lacouf.rsbjwt.service.dto.EvaluationMillieuStage.EvaluationMillieuStageDTO;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/professeur")
public class ProfesseurController {

    private final ProfesseurService professeurService;

    public ProfesseurController(ProfesseurService professeurService) {
        this.professeurService = professeurService;
    }

    @PostMapping("inscription")
    public ResponseEntity<ProfesseurDTO> creerCompteProfesseur(@Valid @RequestBody InscriptionProfesseurDTO newProfesseur)
            throws DepartementInvalideException,
            EmailExistantException,
            MatriculeExistantException,
            MotDePasseNonCorrespondantException, NumeroTelephoneExistantException {

        ProfesseurDTO createdProfesseur = professeurService.creerCompteProfesseur(newProfesseur);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProfesseur);
    }

    @GetMapping("/etudiants")
    public ResponseEntity<List<EtudiantDTO>> getEtudiantsAssignes()
            throws UtilisateurIntrouvableException {

        return ResponseEntity.ok(professeurService.getEtudiantsAssignes());
    }

    @GetMapping("/etudiants/{etudiantId}/candidatures")
    public ResponseEntity<List<CandidatureDTO>> getCandidaturesEtudiant(
            @PathVariable Long etudiantId) throws UtilisateurIntrouvableException {

        return ResponseEntity.ok(professeurService.getCandidaturesEtudiant(etudiantId));
    }

    @GetMapping("/offre/{offreId}")
    public ResponseEntity<ResumeStageEtudiantDTO> getResumeOffre(@PathVariable Long offreId) throws OffreIntrouvableException {
        return ResponseEntity.ok(professeurService.getResumeOffre(offreId));
    }

    @PostMapping("/evaluation/stage")
    public ResponseEntity<EvaluationMillieuStageDTO> evaluationEnvironementStage(
            @Valid @RequestBody EvaluationMillieuStageDTO evaluationMillieuStageDTO) throws CandidatureIntrouvableException {
        EvaluationMillieuStageDTO reponse = professeurService.enregistreEvaluationMilieuDeStage(evaluationMillieuStageDTO);
        return ResponseEntity.ok(reponse);
    }

    @GetMapping("/evaluation/stage/{candidatureId}/download")
    public ResponseEntity<Resource> telechargerEvaluationMilieuStage(
            @PathVariable Long candidatureId,
            @RequestParam(defaultValue = "fr") String langue
    ) throws IOException, EvaluationMilieuStageIntrouvableException {

        Resource resource = professeurService.telechargerEvaluationMilieuStage(candidatureId, langue);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"evaluation-milieu-stage.pdf\"")
                .body(resource);
    }

    @GetMapping("/evaluation/stage/{candidatureId}/existe")
    public ResponseEntity<Boolean> evaluationMilieuStageExiste(@PathVariable Long candidatureId) {
        return ResponseEntity.ok(professeurService.evaluationMilieuStageExiste(candidatureId));
    }
}