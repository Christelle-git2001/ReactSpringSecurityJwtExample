package com.lacouf.rsbjwt.presentation;

import com.lacouf.rsbjwt.exception.candidature.CandidatureIntrouvableException;
import com.lacouf.rsbjwt.exception.candidature.StageDejaTrouveException;
import com.lacouf.rsbjwt.exception.candidature.StatutCandidatureInvalideException;
import com.lacouf.rsbjwt.exception.commun.CommentaireRefusObligatoireException;
import com.lacouf.rsbjwt.exception.dates.DateAvantAujourdhuiException;
import com.lacouf.rsbjwt.exception.dates.DateFinAffichageApresDateDebutException;
import com.lacouf.rsbjwt.exception.dates.DateFinAffichageAvantAujourdhuiException;
import com.lacouf.rsbjwt.exception.dates.DateFinAvantDateDebutException;
import com.lacouf.rsbjwt.exception.contrat.ContratExistantException;
import com.lacouf.rsbjwt.exception.contrat.ContratIntrouvableException;
import com.lacouf.rsbjwt.exception.cv.CurriculumVitaeIntrouvable;
import com.lacouf.rsbjwt.exception.cv.CurriculumVitaeNonEnAttente;
import com.lacouf.rsbjwt.exception.donnees.ParametreDonneesInvalideException;
import com.lacouf.rsbjwt.exception.entrevue.EntrevueIntrouvableException;
import com.lacouf.rsbjwt.exception.fichier.FichierCorrompuException;
import com.lacouf.rsbjwt.exception.fichier.FichierIntrouvableException;
import com.lacouf.rsbjwt.exception.fichier.FichierTropVolumineuxException;
import com.lacouf.rsbjwt.exception.fichier.FichierTypeInvalideException;
import com.lacouf.rsbjwt.exception.offre.OffreIntrouvableException;
import com.lacouf.rsbjwt.exception.offre.OffreNonEnAttenteException;
import com.lacouf.rsbjwt.exception.utilisateur.MotDePasseInvalideException;
import com.lacouf.rsbjwt.exception.utilisateur.UtilisateurIntrouvableException;
import com.lacouf.rsbjwt.service.dto.candidature.CandidatureDTO;
import com.lacouf.rsbjwt.service.dto.commun.DepartementDTO;
import com.lacouf.rsbjwt.service.dto.commun.RejectionCommentDTO;
import com.lacouf.rsbjwt.service.dto.commun.SecteurEmployeurDTO;
import com.lacouf.rsbjwt.service.dto.contrat.ConfirmationSignatureDTO;
import com.lacouf.rsbjwt.service.dto.contrat.ContratDTO;
import com.lacouf.rsbjwt.service.dto.contrat.ResumeContratDTO;
import com.lacouf.rsbjwt.service.dto.cv.CvEtudiantDTO;
import com.lacouf.rsbjwt.service.dto.donnee.MetricGestionnaireDTO;
import com.lacouf.rsbjwt.service.dto.entrevue.EntrevueDTO;
import com.lacouf.rsbjwt.service.dto.offre.CreationOffreCibleeDTO;
import com.lacouf.rsbjwt.service.dto.offre.OffreDeStageDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.AssignationProfesseurDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.EmployeurDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.EtudiantDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.ProfesseurDTO;
import com.lacouf.rsbjwt.service.GestionnaireService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/gestionnaire")
@CrossOrigin(origins = "http://localhost:5173")
public class GestionnaireController {
    private final GestionnaireService gestionnaireService;

    public GestionnaireController(GestionnaireService gestionnaireService) {
        this.gestionnaireService = gestionnaireService;
    }


    @GetMapping("/secteurEmployeur")
    public ResponseEntity<List<SecteurEmployeurDTO>> getSecteurs() {
        List<SecteurEmployeurDTO> secteurs = gestionnaireService.getAllSecteurs();
        return ResponseEntity.ok(secteurs);
    }

    @GetMapping("/departement")
    public ResponseEntity<List<DepartementDTO>> getDepartements() {
        List<DepartementDTO> departements = gestionnaireService.getAllDepartements();
        return ResponseEntity.ok(departements);
    }

    @GetMapping("/offres")
    public ResponseEntity<List<OffreDeStageDTO>> getOffresEnAttente() {
        List<OffreDeStageDTO> offres = gestionnaireService.getOffresEnAttente();
        return ResponseEntity.ok(offres);
    }

    @GetMapping("/offres/toutes")
    public ResponseEntity<List<OffreDeStageDTO>> getToutesLesOffres() {
        List<OffreDeStageDTO> offres = gestionnaireService.getToutesLesOffres();
        return ResponseEntity.ok(offres);
    }

    @PutMapping("/offres/{id}/approuver")
    public ResponseEntity<OffreDeStageDTO> approveOffer(
            @PathVariable Long id
    ) throws OffreIntrouvableException, OffreNonEnAttenteException {
        OffreDeStageDTO offre =
                gestionnaireService.approuverOffre(id);

        return ResponseEntity.ok(offre);
    }

    @PutMapping("/offres/{id}/refuser")
    public ResponseEntity<OffreDeStageDTO> rejectOffer(
            @PathVariable Long id,
            @RequestBody RejectionCommentDTO commentdto
    ) throws OffreIntrouvableException, OffreNonEnAttenteException, CommentaireRefusObligatoireException {
        OffreDeStageDTO offre =
                gestionnaireService.refuserOffre(id, commentdto.rejectionComment());

        return ResponseEntity.ok(offre);
    }

    @GetMapping("/cvs/attente")
    public ResponseEntity<List<CvEtudiantDTO>> getCurriculumVitaeEnAttente() {
        List<CvEtudiantDTO> cvEtudiantDTOS = gestionnaireService.getCurriculumVitaeEnAttente();
        return ResponseEntity.status(HttpStatus.OK).body(cvEtudiantDTOS);
    }

    @GetMapping("/cvs")
    public ResponseEntity<List<CvEtudiantDTO>> getTousLesCvs() {
        return ResponseEntity.ok(gestionnaireService.getTousLesCvs());
    }

    @GetMapping("/cv/{id}")
    public ResponseEntity<CvEtudiantDTO> getCVParId(@PathVariable Long id) throws CurriculumVitaeIntrouvable {
        return ResponseEntity.ok(gestionnaireService.getCvParId(id));
    }

    @PutMapping("/cv/{id}/approuver")
    public ResponseEntity<CvEtudiantDTO> approuverCurriculumVitae(@PathVariable Long id) throws CurriculumVitaeIntrouvable, CurriculumVitaeNonEnAttente {
        CvEtudiantDTO cvEtudiantDTO = gestionnaireService.approuverCurriculumVitae(id);
        return ResponseEntity.status(HttpStatus.OK).body(cvEtudiantDTO);
    }

    @PutMapping("/cv/{id}/refuser")
    public ResponseEntity<CvEtudiantDTO> refuserCurriculumVitae(@PathVariable Long id, @RequestBody RejectionCommentDTO rejectionCommentDTO) throws CurriculumVitaeNonEnAttente, CurriculumVitaeIntrouvable, CommentaireRefusObligatoireException {
        CvEtudiantDTO cvEtudiantDTO = gestionnaireService.refuserCurriculumVitae(id, rejectionCommentDTO.rejectionComment());
        return ResponseEntity.status(HttpStatus.OK).body(cvEtudiantDTO);
    }

    @GetMapping("/cv/{id}/download")
    public ResponseEntity<Resource> telechargerCvGestionnaire(@PathVariable Long id)
            throws CurriculumVitaeIntrouvable, FichierIntrouvableException {

        Resource resource = gestionnaireService.telechargerCvParId(id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"cv.pdf\"")
                .body(resource);
    }

    @GetMapping("/offres/{id}")
    public OffreDeStageDTO getOffreParId(@PathVariable Long id)
            throws OffreIntrouvableException {
        return gestionnaireService.getOffreParId(id);
    }

    @GetMapping("/employeurs")
    public List<EmployeurDTO> getAllEmployeurs(){
        return gestionnaireService.getAllEmployeurs();
    }

    @GetMapping("/etudiants")
    public List<EtudiantDTO> getAllEtudiants(){
        return gestionnaireService.getAllEtudiants();
    }

    @GetMapping("/professeurs")
    public List<ProfesseurDTO> getAllProfesseurs(){return gestionnaireService.getAllProfesseurs();}


    @PutMapping("/etudiant/{professeurId}")
    public ResponseEntity<List<EtudiantDTO>> assignerProfesseur(
            @PathVariable Long professeurId,
            @RequestBody AssignationProfesseurDTO dto
    ) throws UtilisateurIntrouvableException {
        return ResponseEntity.ok(
                gestionnaireService.assignerProfesseur(professeurId, dto)
        );
    }

    @PostMapping(value = "/offres", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<OffreDeStageDTO> creerOffreCiblee(
            @Valid @RequestPart("offre") CreationOffreCibleeDTO dto,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) throws IOException, DateFinAvantDateDebutException, FichierTypeInvalideException,
            FichierCorrompuException, FichierTropVolumineuxException, DateFinAffichageAvantAujourdhuiException,
            DateFinAffichageApresDateDebutException, DateAvantAujourdhuiException, UtilisateurIntrouvableException, StageDejaTrouveException {
        OffreDeStageDTO offreDTO = gestionnaireService.creerOffreCiblee(dto, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(offreDTO);
    }

    @PostMapping("/candidatures/{candidatureId}/contrat")
    public ResponseEntity<ContratDTO> creerContrat(
            @PathVariable Long candidatureId)
            throws CandidatureIntrouvableException, StatutCandidatureInvalideException, UtilisateurIntrouvableException, ContratExistantException {
        ContratDTO contratDTO = gestionnaireService.creerContrat(candidatureId);
        return ResponseEntity.status(HttpStatus.CREATED).body(contratDTO);
    }

    @GetMapping("/candidatures/{status}")
    public List<CandidatureDTO> getCandidaturesByStatus(@PathVariable String status) throws StatutCandidatureInvalideException {
        return gestionnaireService.getCandidaturesByStatus(status);
    }

    @GetMapping("/candidatures/{candidatureId}/contrat")
    public ResponseEntity<ContratDTO> getContratParCandidatureId(
            @PathVariable Long candidatureId)
            throws ContratIntrouvableException {
        ContratDTO contratDTO = gestionnaireService.getContratParCandidatureId(candidatureId);
        return ResponseEntity.ok(contratDTO);
    }

    @GetMapping("/candidatures/{candidatureId}/entrevue")
    public ResponseEntity<EntrevueDTO> getEntrevueParCandidatureId(
            @PathVariable Long candidatureId)
            throws EntrevueIntrouvableException {
        EntrevueDTO entrevueDTO = gestionnaireService.getEntrevueParCandidatureId(candidatureId);
        return ResponseEntity.ok(entrevueDTO);
    }

    @PutMapping("/contrats/{contratId}/signature")
    public ResponseEntity<ContratDTO> signerContrat(
            @PathVariable Long contratId,
            @Valid @RequestBody ConfirmationSignatureDTO dto)
            throws ContratIntrouvableException,
            UtilisateurIntrouvableException,
            MotDePasseInvalideException {

        ContratDTO contratDTO =
                gestionnaireService.signerContrat(contratId, dto.motDePasse());

        return ResponseEntity.ok(contratDTO);
    }

    @PostMapping("/contrats/{contratId}/rappel-signature")
    public ResponseEntity<Integer> rappelerSignatureContrat(@PathVariable Long contratId)
            throws ContratIntrouvableException, UtilisateurIntrouvableException {
        return ResponseEntity.ok(gestionnaireService.rappelerSignatureContrat(contratId));
    }

    @GetMapping("/metric")
    public ResponseEntity<MetricGestionnaireDTO> getMetricGestionnaire() throws ParametreDonneesInvalideException {
        return ResponseEntity.ok(gestionnaireService.obtenirMetric());
    }

    @GetMapping("/contrat/attente-signature")
    public ResponseEntity<List<ResumeContratDTO>> getContratEnAttenteDeSignatureGestionnaire(){
        return ResponseEntity.ok(gestionnaireService.obtenirContratEnAttenteSignature());
    }

    @GetMapping("contrat/contrat-signee")
    public ResponseEntity<List<ResumeContratDTO>> getContratSigneeParGestionnaire(){
        return ResponseEntity.ok(gestionnaireService.obtenirContratSignee());
    }
}
