package com.lacouf.rsbjwt.service;

import com.lacouf.rsbjwt.service.donnees.*;
import com.lacouf.rsbjwt.service.dto.contrat.ResumeContratDTO;
import com.lacouf.rsbjwt.service.dto.offre.OffreDeStageDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.EmployeurDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.EtudiantDTO;
import com.lacouf.rsbjwt.service.dto.cv.CvEtudiantDTO;
import com.lacouf.rsbjwt.service.dto.candidature.CandidatureDTO;
import com.lacouf.rsbjwt.service.dto.entrevue.EntrevueDTO;

import com.lacouf.rsbjwt.service.dto.utilisateur.ProfesseurDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RapportServiceTest {

    @Mock
    private DonneesOffreService donneesOffreService;

    @Mock
    private DonneesEtudiantService donneesEtudiantService;

    @Mock
    private DonneesCandidatureService donneesCandidatureService;

    @Mock
    private DonneesEntrevueService donneesEntrevueService;

    @Mock
    private DonneesProfesseurService donneesProfesseurService;

    @Mock
    private DonneesEmployeurService donneesEmployeurService;

    @Mock
    private DonneesContratService donneesContratService;

    @InjectMocks
    private RapportService rapportService;


    @Test
    void obtenirOffresEnAttente_retourneOffresDuService() {
        List<OffreDeStageDTO> offres = List.of(mock(OffreDeStageDTO.class));

        when(donneesOffreService.obtenirOffresEnAttente())
                .thenReturn(offres);

        List<OffreDeStageDTO> resultat =
                rapportService.obtenirOffresEnAttente();

        assertEquals(offres, resultat);

        verify(donneesOffreService).obtenirOffresEnAttente();
    }

    @Test
    void obtenirOffresApprouvees_retourneOffresDuService() {
        List<OffreDeStageDTO> offres = List.of(mock(OffreDeStageDTO.class));

        when(donneesOffreService.obtenirOffresApprouvees())
                .thenReturn(offres);

        List<OffreDeStageDTO> resultat =
                rapportService.obtenirOffresApprouvees();

        assertEquals(offres, resultat);

        verify(donneesOffreService).obtenirOffresApprouvees();
    }

    @Test
    void obtenirEtudiantsInscrits_retourneEtudiantsDuService() {
        List<EtudiantDTO> etudiants = List.of(mock(EtudiantDTO.class));

        when(donneesEtudiantService.obtenirEtudiantsInscrits())
                .thenReturn(etudiants);

        List<EtudiantDTO> resultat =
                rapportService.obtenirEtudiantsInscrits();

        assertEquals(etudiants, resultat);

        verify(donneesEtudiantService).obtenirEtudiantsInscrits();
    }

    @Test
    void obtenirEtudiantsSansCv_retourneEtudiantsDuService() {
        List<EtudiantDTO> etudiants = List.of(mock(EtudiantDTO.class));

        when(donneesEtudiantService.obtenirEtudiantsSansCv())
                .thenReturn(etudiants);

        List<EtudiantDTO> resultat =
                rapportService.obtenirEtudiantsSansCv();

        assertEquals(etudiants, resultat);

        verify(donneesEtudiantService).obtenirEtudiantsSansCv();
    }

    @Test
    void obtenirCvEnAttente_retourneCvDuService() {
        List<CvEtudiantDTO> cvs = List.of(mock(CvEtudiantDTO.class));

        when(donneesEtudiantService.obtenirCvEnAttente())
                .thenReturn(cvs);

        List<CvEtudiantDTO> resultat =
                rapportService.obtenirCvEnAttente();

        assertEquals(cvs, resultat);

        verify(donneesEtudiantService).obtenirCvEnAttente();
    }

    @Test
    void obtenirEtudiantsSansEntrevue_retourneEtudiantsDuService() {
        List<EtudiantDTO> etudiants = List.of(mock(EtudiantDTO.class));

        when(donneesEtudiantService.obtenirEtudiantsSansEntrevue())
                .thenReturn(etudiants);

        List<EtudiantDTO> resultat =
                rapportService.obtenirEtudiantsSansEntrevue();

        assertEquals(etudiants, resultat);

        verify(donneesEtudiantService).obtenirEtudiantsSansEntrevue();
    }

    @Test
    void obtenirEtudiantsAyantTrouveStage_retourneEtudiantsDuService() {
        List<EtudiantDTO> etudiants = List.of(mock(EtudiantDTO.class));

        when(donneesEtudiantService.obtenirEtudiantsAyantTrouveStage())
                .thenReturn(etudiants);

        List<EtudiantDTO> resultat =
                rapportService.obtenirEtudiantsAyantTrouveStage();

        assertEquals(etudiants, resultat);

        verify(donneesEtudiantService).obtenirEtudiantsAyantTrouveStage();
    }


    @Test
    void obtenirCandidaturesEnAttenteEntrevue_retourneCandidaturesDuService() {
        List<CandidatureDTO> candidatures =
                List.of(mock(CandidatureDTO.class));

        when(donneesCandidatureService.obtenirCandidaturesEnAttenteEntrevue())
                .thenReturn(candidatures);

        List<CandidatureDTO> resultat =
                rapportService.obtenirCandidaturesEnAttenteEntrevue();

        assertEquals(candidatures, resultat);

        verify(donneesCandidatureService)
                .obtenirCandidaturesEnAttenteEntrevue();
    }

    @Test
    void obtenirCandidaturesSansEvaluation_retourneCandidaturesDuService() {
        List<CandidatureDTO> candidatures =
                List.of(mock(CandidatureDTO.class));

        when(donneesCandidatureService.obtenirCandidaturesSansEvaluation())
                .thenReturn(candidatures);

        List<CandidatureDTO> resultat =
                rapportService.obtenirCandidaturesSansEvaluation();

        assertEquals(candidatures, resultat);

        verify(donneesCandidatureService)
                .obtenirCandidaturesSansEvaluation();
    }


    @Test
    void obtenirEntrevuesEnAttenteReponse_retourneEntrevuesDuService() {
        List<EntrevueDTO> entrevues =
                List.of(mock(EntrevueDTO.class));

        when(donneesEntrevueService.obtenirEntrevuesEnAttenteReponse())
                .thenReturn(entrevues);

        List<EntrevueDTO> resultat =
                rapportService.obtenirEntrevuesEnAttenteReponse();

        assertEquals(entrevues, resultat);

        verify(donneesEntrevueService)
                .obtenirEntrevuesEnAttenteReponse();
    }

    @Test
    void obtenirCandidaturesSansEvaluationMilieuStage_retourneCandidaturesDuService() {
        List<CandidatureDTO> candidatures =
                List.of(mock(CandidatureDTO.class));

        when(donneesCandidatureService.obtenirCandidaturesSansEvaluationMilieuStage())
                .thenReturn(candidatures);

        List<CandidatureDTO> resultat =
                rapportService.obtenirCandidaturesSansEvaluationMilieuStage();

        assertEquals(candidatures, resultat);

        verify(donneesCandidatureService)
                .obtenirCandidaturesSansEvaluationMilieuStage();
    }

    @Test
    void obtenirOffresActives_retourneOffresDuService() {
        List<OffreDeStageDTO> offres = List.of(mock(OffreDeStageDTO.class));

        when(donneesOffreService.obtenirOffreActiveSessionActuelle())
                .thenReturn(offres);

        List<OffreDeStageDTO> resultat =
                rapportService.obtenirOffresActives();

        assertEquals(offres, resultat);
        verify(donneesOffreService).obtenirOffreActiveSessionActuelle();
    }

    @Test
    void obtenirOffresSansCandidature_retourneOffresDuService() {
        List<OffreDeStageDTO> offres = List.of(mock(OffreDeStageDTO.class));

        when(donneesOffreService.obtenirOffreSansStagiaireSessionActuelle())
                .thenReturn(offres);

        List<OffreDeStageDTO> resultat =
                rapportService.obtenirOffresSansCandidature();

        assertEquals(offres, resultat);
        verify(donneesOffreService).obtenirOffreSansStagiaireSessionActuelle();
    }

    @Test
    void obtenirEtudiantsSansStage_retourneEtudiantsDuService() {
        List<EtudiantDTO> etudiants = List.of(mock(EtudiantDTO.class));

        when(donneesEtudiantService.obtenirEtudiantsSansStage())
                .thenReturn(etudiants);

        List<EtudiantDTO> resultat =
                rapportService.obtenirEtudiantsSansStage();

        assertEquals(etudiants, resultat);
        verify(donneesEtudiantService).obtenirEtudiantsSansStage();
    }

    @Test
    void obtenirProfesseurInscrit_retourneProfesseursDuService() {
        List<ProfesseurDTO> professeurs = List.of(mock(ProfesseurDTO.class));

        when(donneesProfesseurService.obtenirProfesseurs())
                .thenReturn(professeurs);

        List<ProfesseurDTO> resultat =
                rapportService.obtenirProfesseurInscrit();

        assertEquals(professeurs, resultat);
        verify(donneesProfesseurService).obtenirProfesseurs();
    }

    @Test
    void obtenitProfesseurAvecEtudiantACharge_retourneProfesseursDuService() {
        List<ProfesseurDTO> professeurs = List.of(mock(ProfesseurDTO.class));

        when(donneesProfesseurService.obtenirProfesseursAvecEtudiantsSessionActuelle())
                .thenReturn(professeurs);

        List<ProfesseurDTO> resultat =
                rapportService.obtenitProfesseurAvecEtudiantACharge();

        assertEquals(professeurs, resultat);
        verify(donneesProfesseurService).obtenirProfesseursAvecEtudiantsSessionActuelle();
    }

    @Test
    void obtenitProfesseurSansEtudiantACharge_retourneProfesseursDuService() {
        List<ProfesseurDTO> professeurs = List.of(mock(ProfesseurDTO.class));

        when(donneesProfesseurService.obtenirProfesseursSansEtudiantsSessionActuelle())
                .thenReturn(professeurs);

        List<ProfesseurDTO> resultat =
                rapportService.obtenitProfesseurSansEtudiantACharge();

        assertEquals(professeurs, resultat);
        verify(donneesProfesseurService).obtenirProfesseursSansEtudiantsSessionActuelle();
    }

    @Test
    void obtenirEmployeurInscrit_retourneEmployeursDuService() {
        List<EmployeurDTO> employeurs = List.of(mock(EmployeurDTO.class));

        when(donneesEmployeurService.obtenirEmployeurSessionActuelle())
                .thenReturn(employeurs);

        List<EmployeurDTO> resultat =
                rapportService.obtenirEmployeurInscrit();

        assertEquals(employeurs, resultat);
        verify(donneesEmployeurService).obtenirEmployeurSessionActuelle();
    }

    @Test
    void obtenirContratBloque_retourneContratsDuService() {
        List<ResumeContratDTO> contrats = List.of(mock(ResumeContratDTO.class));

        when(donneesContratService.obtenirContratBloque())
                .thenReturn(contrats);

        List<ResumeContratDTO> resultat =
                rapportService.obtenirContratBloque();

        assertEquals(contrats, resultat);
        verify(donneesContratService).obtenirContratBloque();
    }
}