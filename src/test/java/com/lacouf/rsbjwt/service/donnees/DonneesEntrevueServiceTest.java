package com.lacouf.rsbjwt.service.donnees;

import com.lacouf.rsbjwt.exception.donnees.ParametreDonneesInvalideException;
import com.lacouf.rsbjwt.model.Candidature;
import com.lacouf.rsbjwt.model.Entrevue;
import com.lacouf.rsbjwt.model.Enum.StatutEntrevue;
import com.lacouf.rsbjwt.model.OffreDeStage;
import com.lacouf.rsbjwt.repository.EntrevueRepository;
import com.lacouf.rsbjwt.service.SessionService;
import com.lacouf.rsbjwt.service.dto.entrevue.EntrevueDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DonneesEntrevueServiceTest {
    @Mock EntrevueRepository entrevueRepository;
    @Mock
    SessionService sessionService;
    @InjectMocks DonneesEntrevueService donneesEntrevueService;

    @Test
    void rechercheLesEntrevuesFuturesAConfirmerOuConfirmeesDansOrdreChronologique() {
        var entrevue = new Entrevue();
        entrevue.setId(6L);
        entrevue.setStatut(StatutEntrevue.CONFIRMEE);
        entrevue.setDateHeureEntrevue(LocalDateTime.now().plusDays(3));
        var avant = LocalDateTime.now();
        var statuts = List.of(StatutEntrevue.A_CONFIRMER, StatutEntrevue.CONFIRMEE);
        when(entrevueRepository.findByDateHeureEntrevueAfterAndStatutInOrderByDateHeureEntrevueAsc(any(), eq(statuts)))
                .thenReturn(List.of(entrevue));

        var resultat = donneesEntrevueService.obtenirEntrevuesAVenir();
        var apres = LocalDateTime.now();

        assertThat(resultat).singleElement().satisfies(dto -> {
            assertThat(dto.id()).isEqualTo(6L);
            assertThat(dto.statut()).isEqualTo(StatutEntrevue.CONFIRMEE);
            assertThat(dto.dateHeureEntrevue()).isEqualTo(entrevue.getDateHeureEntrevue());
        });
        verify(entrevueRepository).findByDateHeureEntrevueAfterAndStatutInOrderByDateHeureEntrevueAsc(
                argThat(date -> !date.isBefore(avant) && !date.isAfter(apres)), eq(statuts));
    }

    @ParameterizedTest
    @EnumSource(StatutEntrevue.class)
    void compteLesEntrevuesDuStatutDemande(StatutEntrevue statut) throws ParametreDonneesInvalideException {
        when(entrevueRepository.countByStatut(statut)).thenReturn(3L);

        assertThat(donneesEntrevueService.compterEntrevuesParStatut(statut)).isEqualTo(3L);
        verify(entrevueRepository).countByStatut(statut);
        verifyNoMoreInteractions(entrevueRepository);
    }

    @Test
    void refuseUnStatutAbsent() {
        assertThatExceptionOfType(ParametreDonneesInvalideException.class)
                .isThrownBy(() -> donneesEntrevueService.compterEntrevuesParStatut(null))
                .withMessage("chatbot.errors.interview_status_required");
        verifyNoInteractions(entrevueRepository);
    }

    @Test
    void obtientLesEntrevuesEnAttenteReponseFiltreesParSessionActuelle() {
        LocalDateTime dateCreationOffre = LocalDateTime.of(2026, 9, 15, 10, 30);

        OffreDeStage offre = new OffreDeStage();
        offre.setCreatedAt(dateCreationOffre);

        Candidature candidature = new Candidature();
        candidature.setId(4L);
        candidature.setOffreDeStage(offre);

        Entrevue entrevue = new Entrevue();
        entrevue.setId(12L);
        entrevue.setStatut(StatutEntrevue.EN_ATTENTE_REPONSE);
        entrevue.setCandidature(candidature);

        List<Entrevue> brutes = List.of(entrevue);

        when(entrevueRepository.findByStatut(StatutEntrevue.EN_ATTENTE_REPONSE)).thenReturn(brutes);
        when(sessionService.filtrerParSessionActuelle(eq(brutes), any())).thenAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            Function<Entrevue, LocalDateTime> extracteur = invocation.getArgument(1);
            assertThat(extracteur.apply(entrevue)).isEqualTo(dateCreationOffre);
            return brutes;
        });

        List<EntrevueDTO> resultat = donneesEntrevueService.obtenirEntrevuesEnAttenteReponse();

        assertThat(resultat)
                .singleElement()
                .satisfies(dto -> {
                    assertThat(dto.id()).isEqualTo(12L);
                    assertThat(dto.statut()).isEqualTo(StatutEntrevue.EN_ATTENTE_REPONSE);
                });

        verify(entrevueRepository).findByStatut(StatutEntrevue.EN_ATTENTE_REPONSE);
        verify(sessionService).filtrerParSessionActuelle(eq(brutes), any());
        verifyNoMoreInteractions(entrevueRepository, sessionService);
    }
}