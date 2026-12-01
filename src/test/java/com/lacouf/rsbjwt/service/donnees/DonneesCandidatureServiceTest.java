package com.lacouf.rsbjwt.service.donnees;

import com.lacouf.rsbjwt.exception.donnees.ParametreDonneesInvalideException;
import com.lacouf.rsbjwt.model.Candidature;
import com.lacouf.rsbjwt.model.Contrat;
import com.lacouf.rsbjwt.model.Enum.StatutCandidature;
import com.lacouf.rsbjwt.model.OffreDeStage;
import com.lacouf.rsbjwt.repository.CandidatureRepository;
import com.lacouf.rsbjwt.repository.ContratRepository;
import com.lacouf.rsbjwt.service.SessionService;
import com.lacouf.rsbjwt.service.dto.candidature.CandidatureDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DonneesCandidatureServiceTest {
    @Mock CandidatureRepository candidatureRepository;
    @Mock ContratRepository contratRepository;
    @Mock
    SessionService sessionService;
    @InjectMocks DonneesCandidatureService donneesCandidatureService;


    @ParameterizedTest
    @EnumSource(StatutCandidature.class)
    void compteLesCandidaturesSansChargerLaListe(StatutCandidature statut) throws ParametreDonneesInvalideException {
        when(candidatureRepository.countByStatut(statut)).thenReturn(8L);

        assertThat(donneesCandidatureService.compterCandidaturesParStatut(statut)).isEqualTo(8L);
        verify(candidatureRepository).countByStatut(statut);
        verifyNoMoreInteractions(candidatureRepository);
        verifyNoInteractions(contratRepository);
    }

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, mode = EnumSource.Mode.EXCLUDE, names = "CONTRAT_CREE")
    void retourneLesCandidaturesSansRechercherDeContratPourLesAutresStatuts(StatutCandidature statut)
            throws ParametreDonneesInvalideException {
        when(candidatureRepository.findByStatut(statut)).thenReturn(List.of(creerCandidature(statut)));

        assertThat(donneesCandidatureService.obtenirCandidaturesParStatut(statut)).singleElement().satisfies(dto -> {
            assertThat(dto.id()).isEqualTo(3L);
            assertThat(dto.statut()).isEqualTo(statut);
            assertThat(dto.contratSigne()).isFalse();
        });
        verifyNoInteractions(contratRepository);
    }

    @Test
    void indiqueSiLeContratCreeEstEntierementSigne() throws ParametreDonneesInvalideException {
        var candidature = creerCandidature(StatutCandidature.CONTRAT_CREE);
        var contrat = new Contrat();
        var signature = LocalDateTime.of(2026, 11, 12, 10, 0);
        contrat.setDateSignatureEtudiant(signature);
        contrat.setDateSignatureEmployeur(signature);
        contrat.setDateSignatureGestionnaire(signature);
        when(candidatureRepository.findByStatut(StatutCandidature.CONTRAT_CREE)).thenReturn(List.of(candidature));
        when(contratRepository.findByCandidatureId(3L)).thenReturn(Optional.of(contrat));

        assertThat(donneesCandidatureService.obtenirCandidaturesParStatut(StatutCandidature.CONTRAT_CREE))
                .singleElement().satisfies(dto -> assertThat(dto.contratSigne()).isTrue());

        contrat.setDateSignatureGestionnaire(null);
        assertThat(donneesCandidatureService.obtenirCandidaturesParStatut(StatutCandidature.CONTRAT_CREE))
                .singleElement().satisfies(dto -> assertThat(dto.contratSigne()).isFalse());
    }

    @Test
    void accepteUneCandidatureDontLeContratEstIntrouvable() throws ParametreDonneesInvalideException {
        when(candidatureRepository.findByStatut(StatutCandidature.CONTRAT_CREE))
                .thenReturn(List.of(creerCandidature(StatutCandidature.CONTRAT_CREE)));
        when(contratRepository.findByCandidatureId(3L)).thenReturn(Optional.empty());

        assertThat(donneesCandidatureService.obtenirCandidaturesParStatut(StatutCandidature.CONTRAT_CREE))
                .singleElement().satisfies(dto -> assertThat(dto.contratSigne()).isFalse());
    }

    @Test
    void refuseUnStatutAbsentSansAccederAuxRepositories() {
        assertThatExceptionOfType(ParametreDonneesInvalideException.class)
                .isThrownBy(() -> donneesCandidatureService.compterCandidaturesParStatut(null))
                .withMessage("chatbot.errors.application_status_required");
        assertThatExceptionOfType(ParametreDonneesInvalideException.class)
                .isThrownBy(() -> donneesCandidatureService.obtenirCandidaturesParStatut(null))
                .withMessage("chatbot.errors.application_status_required");
        verifyNoInteractions(candidatureRepository, contratRepository);
    }

    private Candidature creerCandidature(StatutCandidature statut) {
        var candidature = new Candidature();
        candidature.setId(3L);
        candidature.setStatut(statut);
        return candidature;
    }

    @Test
    void obtientLesCandidaturesEnAttenteEntrevueFiltreesParSessionActuelle() {
        LocalDateTime dateCreation = LocalDateTime.of(2026, 9, 15, 9, 0);
        Candidature candidature = creerCandidature(10L, StatutCandidature.RETENUE_POUR_ENTREVUE, dateCreation);
        List<Candidature> brutes = List.of(candidature);

        when(candidatureRepository.findByStatut(StatutCandidature.RETENUE_POUR_ENTREVUE))
                .thenReturn(brutes);
        when(sessionService.filtrerParSessionActuelle(eq(brutes), any()))
                .thenAnswer(invocation -> {
                    @SuppressWarnings("unchecked")
                    Function<Candidature, LocalDateTime> extracteur = invocation.getArgument(1);
                    assertThat(extracteur.apply(candidature)).isEqualTo(dateCreation);
                    return brutes;
                });

        List<CandidatureDTO> resultat = donneesCandidatureService.obtenirCandidaturesEnAttenteEntrevue();

        assertThat(resultat)
                .singleElement()
                .satisfies(dto -> assertThat(dto.id()).isEqualTo(10L));
        verify(candidatureRepository).findByStatut(StatutCandidature.RETENUE_POUR_ENTREVUE);
        verify(sessionService).filtrerParSessionActuelle(eq(brutes), any());
        verifyNoMoreInteractions(candidatureRepository, sessionService);
    }

    @Test
    void obtientLesCandidaturesSansEvaluationFiltreesParSessionActuelle() {
        LocalDateTime dateCreation = LocalDateTime.of(2026, 10, 1, 14, 30);
        Candidature candidature = creerCandidature(20L, StatutCandidature.STAGE_TROUVE, dateCreation);
        List<Candidature> brutes = List.of(candidature);

        when(candidatureRepository.findCandidaturesSansEvaluation(StatutCandidature.STAGE_TROUVE))
                .thenReturn(brutes);
        when(sessionService.filtrerParSessionActuelle(eq(brutes), any()))
                .thenAnswer(invocation -> {
                    @SuppressWarnings("unchecked")
                    Function<Candidature, LocalDateTime> extracteur = invocation.getArgument(1);
                    assertThat(extracteur.apply(candidature)).isEqualTo(dateCreation);
                    return brutes;
                });

        List<CandidatureDTO> resultat = donneesCandidatureService.obtenirCandidaturesSansEvaluation();

        assertThat(resultat)
                .singleElement()
                .satisfies(dto -> assertThat(dto.id()).isEqualTo(20L));
        verify(candidatureRepository).findCandidaturesSansEvaluation(StatutCandidature.STAGE_TROUVE);
        verify(sessionService).filtrerParSessionActuelle(eq(brutes), any());
        verifyNoMoreInteractions(candidatureRepository, sessionService);
    }

    @Test
    void obtientLesCandidaturesSansEvaluationMilieuStageFiltreesParSessionActuelle() {
        LocalDateTime dateCreation = LocalDateTime.of(2026, 10, 5, 11, 15);
        Candidature candidature = creerCandidature(30L, StatutCandidature.STAGE_TROUVE, dateCreation);
        List<Candidature> brutes = List.of(candidature);

        when(candidatureRepository.findCandidaturesSansEvaluationMilieuStage(StatutCandidature.STAGE_TROUVE))
                .thenReturn(brutes);
        when(sessionService.filtrerParSessionActuelle(eq(brutes), any()))
                .thenReturn(brutes);

        List<CandidatureDTO> resultat = donneesCandidatureService.obtenirCandidaturesSansEvaluationMilieuStage();

        assertThat(resultat)
                .singleElement()
                .satisfies(dto -> assertThat(dto.id()).isEqualTo(30L));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Function<Candidature, LocalDateTime>> extracteurCaptor =
                ArgumentCaptor.forClass(Function.class);

        verify(candidatureRepository).findCandidaturesSansEvaluationMilieuStage(StatutCandidature.STAGE_TROUVE);
        verify(sessionService).filtrerParSessionActuelle(eq(brutes), extracteurCaptor.capture());
        assertThat(extracteurCaptor.getValue().apply(candidature)).isEqualTo(dateCreation);
        verifyNoMoreInteractions(candidatureRepository, sessionService);
    }

    private Candidature creerCandidature(Long id, StatutCandidature statut, LocalDateTime dateCreationOffre) {
        OffreDeStage offre = new OffreDeStage();
        offre.setCreatedAt(dateCreationOffre);

        Candidature candidature = new Candidature();
        candidature.setId(id);
        candidature.setStatut(statut);
        candidature.setOffreDeStage(offre);
        return candidature;
    }
}