package com.lacouf.rsbjwt.service;
import com.lacouf.rsbjwt.service.donnees.*;
import com.lacouf.rsbjwt.service.dto.candidature.CandidatureDTO;
import com.lacouf.rsbjwt.service.dto.contrat.ResumeContratDTO;
import com.lacouf.rsbjwt.service.dto.cv.CvEtudiantDTO;
import com.lacouf.rsbjwt.service.dto.entrevue.EntrevueDTO;
import com.lacouf.rsbjwt.service.dto.offre.OffreDeStageDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.EmployeurDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.EtudiantDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.ProfesseurDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RapportService {

    private final DonneesOffreService donneesOffreService;
    private final DonneesEtudiantService donneesEtudiantService;
    private final DonneesCandidatureService donneesCandidatureService;
    private final DonneesEntrevueService donneesEntrevueService;
    private final DonneesProfesseurService donneesProfesseurService;
    private final DonneesEmployeurService donneesEmployeurService;
    private final DonneesContratService donneesContratService;

    public RapportService(DonneesOffreService donneesOffreService, DonneesEtudiantService donneesEtudiantService,
                          DonneesCandidatureService donneesCandidatureService,
                          DonneesEntrevueService donneesEntrevueService, DonneesProfesseurService donneesProfesseurService, DonneesEmployeurService donneesEmployeurService, DonneesContratService donneesContratService) {
        this.donneesOffreService = donneesOffreService;
        this.donneesEtudiantService = donneesEtudiantService;
        this.donneesCandidatureService = donneesCandidatureService;
        this.donneesEntrevueService = donneesEntrevueService;
        this.donneesProfesseurService = donneesProfesseurService;
        this.donneesEmployeurService = donneesEmployeurService;
        this.donneesContratService = donneesContratService;
    }

    public List<OffreDeStageDTO> obtenirOffresEnAttente() {
        return donneesOffreService.obtenirOffresEnAttente();
    }

    public List<OffreDeStageDTO> obtenirOffresApprouvees() {
        return donneesOffreService.obtenirOffresApprouvees();
    }

    public List<OffreDeStageDTO> obtenirOffresActives(){
        return donneesOffreService.obtenirOffreActiveSessionActuelle();
    }

    public List<OffreDeStageDTO> obtenirOffresSansCandidature(){
        return donneesOffreService.obtenirOffreSansStagiaireSessionActuelle();
    }

    public List<EtudiantDTO> obtenirEtudiantsInscrits() {
        return donneesEtudiantService.obtenirEtudiantsInscrits();
    }

    public List<EtudiantDTO> obtenirEtudiantsSansCv() {
        return donneesEtudiantService.obtenirEtudiantsSansCv();
    }

    public List<CvEtudiantDTO> obtenirCvEnAttente() {
        return donneesEtudiantService.obtenirCvEnAttente();
    }

    public List<EtudiantDTO> obtenirEtudiantsSansEntrevue() {
        return donneesEtudiantService.obtenirEtudiantsSansEntrevue();
    }

    public List<CandidatureDTO> obtenirCandidaturesEnAttenteEntrevue() {
        return donneesCandidatureService.obtenirCandidaturesEnAttenteEntrevue();
    }

    public List<EntrevueDTO> obtenirEntrevuesEnAttenteReponse() {
        return donneesEntrevueService.obtenirEntrevuesEnAttenteReponse();
    }

    public List<EtudiantDTO> obtenirEtudiantsAyantTrouveStage() {
        return donneesEtudiantService.obtenirEtudiantsAyantTrouveStage();
    }

    public List<EtudiantDTO> obtenirEtudiantsSansStage() {
        return donneesEtudiantService.obtenirEtudiantsSansStage();
    }

    public List<CandidatureDTO> obtenirCandidaturesSansEvaluation() {
        return donneesCandidatureService.obtenirCandidaturesSansEvaluation();
    }

    public List<CandidatureDTO> obtenirCandidaturesSansEvaluationMilieuStage() {
        return donneesCandidatureService.obtenirCandidaturesSansEvaluationMilieuStage();
    }

    public List<ProfesseurDTO> obtenirProfesseurInscrit() {
        return donneesProfesseurService.obtenirProfesseurs();
    }

    public List<ProfesseurDTO> obtenitProfesseurAvecEtudiantACharge(){
        return donneesProfesseurService.obtenirProfesseursAvecEtudiantsSessionActuelle();
    }

    public List<ProfesseurDTO> obtenitProfesseurSansEtudiantACharge(){
        return donneesProfesseurService.obtenirProfesseursSansEtudiantsSessionActuelle();
    }

    public List<EmployeurDTO> obtenirEmployeurInscrit(){
        return donneesEmployeurService.obtenirEmployeurSessionActuelle();
    }

    public List<ResumeContratDTO> obtenirContratBloque(){
        return donneesContratService.obtenirContratBloque();
    }
}