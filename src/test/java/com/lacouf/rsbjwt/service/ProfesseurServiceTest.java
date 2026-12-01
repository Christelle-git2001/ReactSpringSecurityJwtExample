package com.lacouf.rsbjwt.service;

import com.lacouf.rsbjwt.exception.candidature.CandidatureIntrouvableException;
import com.lacouf.rsbjwt.exception.offre.OffreIntrouvableException;
import com.lacouf.rsbjwt.exception.utilisateur.DepartementInvalideException;
import com.lacouf.rsbjwt.exception.utilisateur.EmailExistantException;
import com.lacouf.rsbjwt.exception.utilisateur.MatriculeExistantException;
import com.lacouf.rsbjwt.exception.utilisateur.MotDePasseNonCorrespondantException;
import com.lacouf.rsbjwt.exception.utilisateur.NumeroTelephoneExistantException;
import com.lacouf.rsbjwt.exception.utilisateur.UtilisateurIntrouvableException;
import com.lacouf.rsbjwt.model.Enum.*;
import com.lacouf.rsbjwt.service.dto.candidature.CandidatureDTO;
import com.lacouf.rsbjwt.service.dto.candidature.ResumeStageEtudiantDTO;
import com.lacouf.rsbjwt.service.dto.entrevue.EntrevueDTO;
import com.lacouf.rsbjwt.service.dto.evaluation_stagiaire.StageEtudiantDTO;
import com.lacouf.rsbjwt.service.dto.session.SessionDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.InscriptionProfesseurDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.ProfesseurDTO;
import com.lacouf.rsbjwt.model.*;
import com.lacouf.rsbjwt.repository.*;
import com.lacouf.rsbjwt.repository.EvaluationMillieuStageRepository;
import com.lacouf.rsbjwt.service.dto.EvaluationMillieuStage.EvaluationMillieuStageDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;


import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProfesseurServiceTest {

    @Mock
    private ProfesseurRepository professeurRepository ;

    @Mock
    private EvaluationMillieuStageRepository evaluationMillieuStageRepository;

    @Mock
    private UserAppRepository userAppRepository;

    @Mock
    private PasswordEncoder passwordEncoder ;

    @Mock
    private EtudiantRepository etudiantRepository;

    @Mock
    private CandidatureRepository candidatureRepository;

    @Mock
    private OffreDeStageRepository offreDeStageRepository;

    @Mock
    private SessionService sessionService;

    @Mock
    private InscriptionRepository inscriptionRepository;

    @Mock
    private EntrevueRepository entrevueRepository;

    @InjectMocks
    private ProfesseurService professeurService ;

    InscriptionProfesseurDTO inscriptionProfesseurDTO;
    Professeur professeur;

    @BeforeEach
    void init() {
        inscriptionProfesseurDTO = new InscriptionProfesseurDTO(
                "Carole",
                "Test",
                "carole.test@gmail.com",
                "111111",
                "111111",
                "1234567",
                "123-123-1234",
                "INFORMATIQUE"
        );

        professeur = Professeur.builder()
                .firstName("Carole")
                .lastName("Test")
                .email("carole.test@gmail.com")
                .password("motDePasseEncode")
                .matricule("1234567")
                .phoneNumber("123-123-1234")
                .department(Departement.INFORMATIQUE)
                .build();
        professeur.setId(1L);
    }
    @BeforeEach
    void initialiserUtilisateurConnecte() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "carole.test@gmail.com",
                        null
                )
        );
    }

    @AfterEach
    void nettoyerSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doitCreerCompteProfesseur() throws Exception {

        when(passwordEncoder.encode("111111"))
                .thenReturn("motDePasseEncode");

        when(professeurRepository.save(any(Professeur.class)))
                .thenReturn(professeur);

        when(sessionService.getSessionActuelle())
                .thenReturn(new SessionDTO(Saison.AUTOMNE, 2026));

        ProfesseurDTO result =
                professeurService.creerCompteProfesseur(inscriptionProfesseurDTO);

        assertThat(result.firstName())
                .isEqualTo(inscriptionProfesseurDTO.firstName());

        assertThat(result.email())
                .isEqualTo(inscriptionProfesseurDTO.email());

        assertThat(result.matricule())
                .isEqualTo(inscriptionProfesseurDTO.matricule());

        verify(passwordEncoder).encode("111111");

        verify(sessionService).getSessionActuelle();

        verify(inscriptionRepository).save(any(Inscription.class));
    }

    @Test
    void doitLancerExceptionEmailExistant() {

        when(userAppRepository.findUserAppByEmail(anyString()))
                .thenReturn(Optional.of(professeur));

        assertThatThrownBy(() ->
                professeurService.creerCompteProfesseur(inscriptionProfesseurDTO))
                .isInstanceOf(EmailExistantException.class);

        verify(professeurRepository, never())
                .save(any(Professeur.class));
    }

    @Test
    void doitLancerExceptionMotDePasseNonCorrespondant() {

        InscriptionProfesseurDTO dtoMdpIncorrect = new InscriptionProfesseurDTO(
                "Carole",
                "Test",
                "carole.test@gmail.com",
                "111111",
                "222222",
                "1234567",
                "123-123-1234",
                "INFORMATIQUE"
        );
        assertThatThrownBy(() -> professeurService.creerCompteProfesseur(dtoMdpIncorrect))
                .isInstanceOf(MotDePasseNonCorrespondantException.class);

        verify(professeurRepository, never()).save(any(Professeur.class));
    }

    @Test
    void doitLancerExceptionMatriculeExistant() {

        when(userAppRepository.findUserAppByEmail(anyString()))
                .thenReturn(Optional.empty());

        when(professeurRepository.findByMatricule(anyString()))
                .thenReturn(Optional.of(professeur));

        assertThatThrownBy(() ->
                professeurService.creerCompteProfesseur(inscriptionProfesseurDTO))
                .isInstanceOf(MatriculeExistantException.class);

        verify(professeurRepository, never())
                .save(any(Professeur.class));
    }

    @Test
    void doitLancerExceptionDepartementInvalide() {

        InscriptionProfesseurDTO dtoDepartementInvalide = new InscriptionProfesseurDTO(
                "Carole",
                "Test",
                "carole.test@gmail.com",
                "111111",
                "111111",
                "1234567",
                "123-123-1234",
                "DEPARTEMENT_INEXISTANT"
        );

        assertThatThrownBy(() -> professeurService.creerCompteProfesseur(dtoDepartementInvalide))
                .isInstanceOf(DepartementInvalideException.class);

        verify(professeurRepository, never()).save(any(Professeur.class));
    }

    @Test
    void doitLancerExceptionNumeroTelephoneExistant() {
        when(userAppRepository.findByPhoneNumber(anyString()))
                .thenReturn(Optional.of(professeur));

        assertThatThrownBy(() ->
                professeurService.creerCompteProfesseur(inscriptionProfesseurDTO))
                .isInstanceOf(NumeroTelephoneExistantException.class);

        verify(professeurRepository, never())
                .save(any(Professeur.class));
    }

    @Test
    void doitRetournerLesEtudiantsAssignes() throws Exception {

        when(userAppRepository.findUserAppByEmail("carole.test@gmail.com"))
                .thenReturn(Optional.of(professeur));

        when(etudiantRepository.findAllByProfesseurId(1L))
                .thenReturn(List.of());

        var resultat = professeurService.getEtudiantsAssignes();

        assertThat(resultat).isEmpty();

        verify(userAppRepository)
                .findUserAppByEmail("carole.test@gmail.com");

        verify(etudiantRepository)
                .findAllByProfesseurId(1L);
    }

    @Test
    void doitRetournerListeVideSiAucunEtudiantAssigne()
            throws Exception {

        when(userAppRepository.findUserAppByEmail("carole.test@gmail.com"))
                .thenReturn(Optional.of(professeur));

        when(etudiantRepository.findAllByProfesseurId(1L))
                .thenReturn(List.of());

        var resultat = professeurService.getEtudiantsAssignes();

        assertThat(resultat).isNotNull().isEmpty();

        verify(etudiantRepository)
                .findAllByProfesseurId(1L);
    }

    @Test
    void doitLeverExceptionSiUtilisateurIntrouvable() {

        when(userAppRepository.findUserAppByEmail("carole.test@gmail.com"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                professeurService.getEtudiantsAssignes()
        ).isInstanceOf(UtilisateurIntrouvableException.class);

        verify(etudiantRepository, never())
                .findAllByProfesseurId(anyLong());
    }

    @Test
    void doitLeverExceptionSiUtilisateurNestPasProfesseur() {

        UserApp utilisateur = mock(UserApp.class);

        when(userAppRepository.findUserAppByEmail("carole.test@gmail.com"))
                .thenReturn(Optional.of(utilisateur));

        assertThatThrownBy(() ->
                professeurService.getEtudiantsAssignes()
        ).isInstanceOf(UtilisateurIntrouvableException.class);

        verify(etudiantRepository, never())
                .findAllByProfesseurId(anyLong());
    }

    @Test
    void doitRetournerLesCandidaturesDUnEtudiant() throws Exception {

        Long etudiantId = 1L;

        Candidature candidature = Candidature.builder()
                .build();

        candidature.setId(1L);

        List<Candidature> candidatures = List.of(candidature);

        when(etudiantRepository.findById(etudiantId))
                .thenReturn(Optional.of(
                        mock(Etudiant.class)
                ));

        when(candidatureRepository.findAllByEtudiantId(etudiantId))
                .thenReturn(candidatures);

        when(sessionService.filtrerParSessionActuelle(
                eq(candidatures),
                any()
        )).thenReturn(candidatures);

        List<CandidatureDTO> resultat =
                professeurService.getCandidaturesEtudiant(etudiantId);

        assertThat(resultat).hasSize(1);

        assertThat(resultat.get(0).id()).isEqualTo(1L);

        verify(etudiantRepository).findById(etudiantId);

        verify(candidatureRepository).findAllByEtudiantId(etudiantId);

        verify(sessionService).filtrerParSessionActuelle(
                eq(candidatures),
                any()
        );
    }

    @Test
    void doitRetournerListeVideSiEtudiantNAucuneCandidature() throws Exception {
        Long etudiantId = 1L;

        when(etudiantRepository.findById(etudiantId))
                .thenReturn(Optional.of(
                        mock(com.lacouf.rsbjwt.model.Etudiant.class)
                ));

        when(candidatureRepository.findAllByEtudiantId(etudiantId))
                .thenReturn(List.of());

        List<CandidatureDTO> resultat =
                professeurService.getCandidaturesEtudiant(etudiantId);

        assertThat(resultat).isNotNull().isEmpty();

        verify(etudiantRepository).findById(etudiantId);
        verify(candidatureRepository).findAllByEtudiantId(etudiantId);
    }

    @Test
    void doitLeverExceptionSiEtudiantIntrouvablePourCandidatures() {
        Long etudiantId = 99L;

        when(etudiantRepository.findById(etudiantId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                professeurService.getCandidaturesEtudiant(etudiantId)
        ).isInstanceOf(UtilisateurIntrouvableException.class);

        verify(etudiantRepository).findById(etudiantId);

        verify(candidatureRepository, never())
                .findAllByEtudiantId(anyLong());
    }

    @Test
    void doitRetournerResumeOffre() throws Exception {
        Long offreId = 1L;

        Employeur employeur = Employeur.builder()
                .firstName("Gerard")
                .lastName("Robert")
                .town("Mercier")
                .phone("165-685-4569")
                .email("Gerard.Robert@hotmail.com")
                .businessName("Gerard inc")
                .businessSector(SecteurActivite.AEROSPATIAL)
                .password("Losange12%")
                .build();
        employeur.setId(99L);

        OffreDeStage offre = new OffreDeStage();
        offre.setId(1L);
        offre.setStatut(Statut.EN_ATTENTE);
        offre.setEmployeur(employeur);

        when(offreDeStageRepository.findById(offreId))
                .thenReturn(Optional.of(offre));

        ResumeStageEtudiantDTO resultat = professeurService.getResumeOffre(offreId);

        assertThat(resultat).isNotNull();
        assertThat(resultat.idOffre()).isEqualTo(offreId);
        verify(offreDeStageRepository).findById(offreId);
    }

    @Test
    void doitLeverExceptionSiOffreIntrouvablePourResume() {
        Long offreId = 999L;

        when(offreDeStageRepository.findById(offreId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                professeurService.getResumeOffre(offreId)
        ).isInstanceOf(OffreIntrouvableException.class);

        verify(offreDeStageRepository).findById(offreId);
    }

    @Test
    void doitEnregistrerEvaluationMilieuDeStageAvecSucces() throws Exception {
        Long candidatureId = 1L;

        EvaluationMillieuStageDTO inputDto = mock(EvaluationMillieuStageDTO.class);
        when(inputDto.candidatureId()).thenReturn(candidatureId);

        Candidature candidature = Candidature.builder().build();
        candidature.setId(candidatureId);

        EvaluationMillieuStage evaluationEntity = EvaluationMillieuStage.builder()
                .id(10L)
                .candidature(candidature)
                .build();

        when(candidatureRepository.findById(candidatureId))
                .thenReturn(Optional.of(candidature));

        when(evaluationMillieuStageRepository.save(any(EvaluationMillieuStage.class)))
                .thenReturn(evaluationEntity);

        EvaluationMillieuStageDTO resultat = professeurService.enregistreEvaluationMilieuDeStage(inputDto);

        assertThat(resultat).isNotNull();

        verify(candidatureRepository).findById(candidatureId);
        verify(evaluationMillieuStageRepository).save(any(EvaluationMillieuStage.class));
    }

    @Test
    void doitLeverExceptionSiCandidatureIntrouvablePourEvaluation() {
        Long candidatureId = 99L;
        EvaluationMillieuStageDTO inputDto = mock(EvaluationMillieuStageDTO.class);
        when(inputDto.candidatureId()).thenReturn(candidatureId);

        when(candidatureRepository.findById(candidatureId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                professeurService.enregistreEvaluationMilieuDeStage(inputDto)
        ).isInstanceOf(CandidatureIntrouvableException.class);

        verify(candidatureRepository).findById(candidatureId);
        verify(evaluationMillieuStageRepository, never()).save(any(EvaluationMillieuStage.class));
    }

    private Etudiant creerEtudiantAssigne(Long id, String prenom, String nom, String email, String matricule) {
        Etudiant etudiant = new Etudiant(
                prenom,
                nom,
                email,
                "514-555-0100",
                Departement.INFORMATIQUE,
                matricule,
                "password"
        );
        etudiant.setId(id);
        return etudiant;
    }

    private void stubEtudiantsAssignes(List<Etudiant> assignes) {
        when(userAppRepository.findUserAppByEmail("carole.test@gmail.com"))
                .thenReturn(Optional.of(professeur));
        when(etudiantRepository.findAllByProfesseurId(1L))
                .thenReturn(assignes);
        when(sessionService.filtrerUtilisateursParSessionActuelle(assignes))
                .thenReturn(assignes);
        when(sessionService.filtrerParSessionActuelle(eq(assignes), any()))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void doitRetournerListeVideQuandAucunEtudiantAssignePourCandidatures() throws Exception {
        stubEtudiantsAssignes(List.of());

        List<CandidatureDTO> resultat = professeurService.getCandidaturesDeMesEtudiants();

        assertThat(resultat).isEmpty();
        verify(candidatureRepository, never()).findAllByEtudiantIdIn(any());
    }

    @Test
    void doitRetournerLesCandidaturesDesEtudiantsAssignes() throws Exception {
        Etudiant etudiant1 = creerEtudiantAssigne(10L, "Jean", "Dupuis", "jean.dupuis@test.com", "E001");
        Etudiant etudiant2 = creerEtudiantAssigne(20L, "Claire", "Martin", "claire.martin@test.com", "E002");
        stubEtudiantsAssignes(List.of(etudiant1, etudiant2));

        Employeur employeur = Employeur.builder()
                .firstName("Gerard")
                .lastName("Robert")
                .town("Mercier")
                .phone("165-685-4569")
                .email("Gerard.Robert@hotmail.com")
                .businessName("Gerard inc")
                .businessSector(SecteurActivite.AEROSPATIAL)
                .password("Losange12%")
                .build();
        employeur.setId(99L);

        OffreDeStage offre = new OffreDeStage();
        offre.setId(100L);
        offre.setTitle("Développeur Java");
        offre.setEmployeur(employeur);
        offre.setCreatedAt(LocalDateTime.of(2026, 10, 15, 9, 0));

        Candidature candidature = new Candidature(etudiant1, offre, LocalDateTime.now());
        candidature.setId(50L);

        List<Candidature> candidatures = List.of(candidature);
        when(candidatureRepository.findAllByEtudiantIdIn(List.of(10L, 20L)))
                .thenReturn(candidatures);
        when(sessionService.filtrerParSessionActuelle(eq(candidatures), any()))
                .thenReturn(candidatures);

        List<CandidatureDTO> resultat = professeurService.getCandidaturesDeMesEtudiants();

        assertThat(resultat)
                .hasSize(1)
                .first()
                .extracting(CandidatureDTO::id, CandidatureDTO::etudiantId, CandidatureDTO::offreId)
                .containsExactly(50L, 10L, 100L);
        verify(candidatureRepository).findAllByEtudiantIdIn(List.of(10L, 20L));
    }

    @Test
    void doitRetournerListeVideQuandAucunEtudiantAssignePourEntrevues() throws Exception {
        stubEtudiantsAssignes(List.of());

        List<EntrevueDTO> resultat = professeurService.getEntrevuesDeMesEtudiants();

        assertThat(resultat).isEmpty();
        verify(entrevueRepository, never()).findByCandidatureEtudiantIdInOrderByDateHeureEntrevueAsc(any());
    }

    @Test
    void doitRetournerLesEntrevuesDesEtudiantsAssignes() throws Exception {
        Etudiant etudiant1 = creerEtudiantAssigne(10L, "Jean", "Dupuis", "jean.dupuis@test.com", "E001");
        Etudiant etudiant2 = creerEtudiantAssigne(20L, "Claire", "Martin", "claire.martin@test.com", "E002");
        stubEtudiantsAssignes(List.of(etudiant1, etudiant2));

        Employeur employeur = Employeur.builder()
                .firstName("Gerard")
                .lastName("Robert")
                .town("Mercier")
                .phone("165-685-4569")
                .email("Gerard.Robert@hotmail.com")
                .businessName("Gerard inc")
                .businessSector(SecteurActivite.AEROSPATIAL)
                .password("Losange12%")
                .build();
        employeur.setId(99L);

        OffreDeStage offre = new OffreDeStage();
        offre.setId(100L);
        offre.setTitle("Développeur Backend");
        offre.setEmployeur(employeur);
        offre.setCreatedAt(LocalDateTime.of(2026, 10, 20, 14, 0));

        Candidature candidature = new Candidature(etudiant2, offre, LocalDateTime.now());
        candidature.setId(60L);

        Entrevue entrevue = Entrevue.builder()
                .candidature(candidature)
                .format(FormatEntrevue.EN_LIGNE)
                .dateHeureEntrevue(LocalDateTime.now().plusDays(2))
                .dateCreation(LocalDateTime.now())
                .build();
        entrevue.setId(70L);

        List<Entrevue> entrevues = List.of(entrevue);
        when(entrevueRepository.findByCandidatureEtudiantIdInOrderByDateHeureEntrevueAsc(List.of(10L, 20L)))
                .thenReturn(entrevues);
        when(sessionService.filtrerParSessionActuelle(eq(entrevues), any()))
                .thenReturn(entrevues);

        List<EntrevueDTO> resultat = professeurService.getEntrevuesDeMesEtudiants();

        assertThat(resultat)
                .hasSize(1)
                .first()
                .extracting(EntrevueDTO::id, EntrevueDTO::candidatureId)
                .containsExactly(70L, 60L);
    }

    @Test
    void doitRetournerUniquementLesEtudiantsAyantUnStageAssigne() throws Exception {
        Etudiant etudiantAvecStage = creerEtudiantAssigne(10L, "Jean", "Dupuis", "jean.dupuis@test.com", "E001");
        Etudiant etudiantSansStage = creerEtudiantAssigne(20L, "Claire", "Martin", "claire.martin@test.com", "E002");

        Employeur employeur = Employeur.builder()
                .firstName("Gerard")
                .lastName("Robert")
                .town("Mercier")
                .phone("165-685-4569")
                .email("Gerard.Robert@hotmail.com")
                .businessName("Gerard inc")
                .businessSector(SecteurActivite.AEROSPATIAL)
                .password("Losange12%")
                .build();
        employeur.setId(99L);

        OffreDeStage offre = new OffreDeStage();
        offre.setId(200L);
        offre.setTitle("Analyste QA");
        offre.setEmployeur(employeur);

        Candidature candidatureStage = new Candidature(etudiantAvecStage, offre, LocalDateTime.now());
        candidatureStage.setId(80L);
        etudiantAvecStage.setCandidatureStage(candidatureStage);
        etudiantSansStage.setCandidatureStage(null);

        stubEtudiantsAssignes(List.of(etudiantAvecStage, etudiantSansStage));

        List<StageEtudiantDTO> resultat = professeurService.getStagesDeMesEtudiants();

        assertThat(resultat).hasSize(1);
        assertThat(resultat.getFirst().etudiant().id()).isEqualTo(10L);
        assertThat(resultat.getFirst().stage().title()).isEqualTo("Analyste QA");
    }

    @Test
    void doitLeverExceptionSiProfesseurIntrouvablePourCandidaturesEntrevuesEtStages() {
        when(userAppRepository.findUserAppByEmail("carole.test@gmail.com"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> professeurService.getCandidaturesDeMesEtudiants())
                .isInstanceOf(UtilisateurIntrouvableException.class);
        assertThatThrownBy(() -> professeurService.getEntrevuesDeMesEtudiants())
                .isInstanceOf(UtilisateurIntrouvableException.class);
        assertThatThrownBy(() -> professeurService.getStagesDeMesEtudiants())
                .isInstanceOf(UtilisateurIntrouvableException.class);

        verifyNoInteractions(etudiantRepository, candidatureRepository, entrevueRepository);
    }

}


