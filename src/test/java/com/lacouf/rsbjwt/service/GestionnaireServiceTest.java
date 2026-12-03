package com.lacouf.rsbjwt.service;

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
import com.lacouf.rsbjwt.exception.entrevue.EntrevueIntrouvableException;
import com.lacouf.rsbjwt.exception.fichier.FichierCorrompuException;
import com.lacouf.rsbjwt.exception.fichier.FichierIntrouvableException;
import com.lacouf.rsbjwt.exception.offre.OffreIntrouvableException;
import com.lacouf.rsbjwt.exception.offre.OffreNonEnAttenteException;
import com.lacouf.rsbjwt.exception.utilisateur.EmailExistantException;
import com.lacouf.rsbjwt.exception.utilisateur.MotDePasseInvalideException;
import com.lacouf.rsbjwt.exception.utilisateur.NumeroTelephoneExistantException;
import com.lacouf.rsbjwt.exception.utilisateur.UtilisateurIntrouvableException;
import com.lacouf.rsbjwt.model.Enum.*;
import com.lacouf.rsbjwt.service.donnees.*;
import com.lacouf.rsbjwt.service.dto.candidature.CandidatureDTO;
import com.lacouf.rsbjwt.service.dto.commun.DepartementDTO;
import com.lacouf.rsbjwt.service.dto.commun.SecteurEmployeurDTO;
import com.lacouf.rsbjwt.service.dto.contrat.ContratDTO;
import com.lacouf.rsbjwt.service.dto.contrat.ResumeContratDTO;
import com.lacouf.rsbjwt.service.dto.cv.CvEtudiantDTO;
import com.lacouf.rsbjwt.service.dto.donnee.MetricGestionnaireDTO;
import com.lacouf.rsbjwt.service.dto.entrevue.EntrevueDTO;
import com.lacouf.rsbjwt.service.dto.offre.CreationOffreCibleeDTO;
import com.lacouf.rsbjwt.service.dto.offre.OffreDeStageDTO;
import com.lacouf.rsbjwt.service.dto.session.SessionDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.AssignationProfesseurDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.EmployeurDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.EtudiantDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.GestionnaireDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.ProfesseurDTO;
import com.lacouf.rsbjwt.model.event.*;
import org.springframework.security.core.context.SecurityContextHolder;

import org.junit.jupiter.api.AfterEach;

import com.lacouf.rsbjwt.model.*;
import com.lacouf.rsbjwt.model.Enum.Notification.ControllerPath;
import com.lacouf.rsbjwt.repository.*;
import com.lacouf.rsbjwt.model.OffreDeStage;
import com.lacouf.rsbjwt.utils.StockageFichierUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.mockito.MockedStatic;
import org.springframework.web.multipart.MultipartFile;

import static org.mockito.Mockito.mockStatic;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestionnaireServiceTest {

    @Mock
    private OffreDeStageRepository offreDeStageRepository;

    @Mock
    private CvEtudiantRepository cvEtudiantRepository;

    @Mock
    private GestionnaireRepository gestionnaireRepository;

    @Mock
    private UserAppRepository userAppRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmployeurRepository employeurRepository;

    @Mock
    private EtudiantRepository etudiantRepository;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private ProfesseurRepository professeurRepository;

    @Mock
    private CandidatureRepository candidatureRepository;

    @Mock
    private ContratRepository contratRepository;

    @Mock
    private EntrevueRepository entrevueRepository;

    @Mock
    private SessionService sessionService;

    @Captor
    private ArgumentCaptor<Function<Candidature, LocalDateTime>> dateCandidature;


    @Mock
    private NotificationService notificationService;

    @Mock
    private DonneesEtudiantService donneesEtudiantService;

    @Mock
    private DonneesProfesseurService donneesProfesseurService;

    @Mock
    private DonneesEmployeurService donneesEmployeurService;

    @Mock
    private DonneesContratService donneesContratService;

    @Mock
    private DonneesOffreService donneesOffreService;

    @InjectMocks
    private GestionnaireService gestionnaireService;
    private GestionnaireDTO gestionnaireDto;
    private Gestionnaire gestionnaire;
    private CvEtudiant cvEtudiant;
    private Etudiant etudiant;
    private String cvCommentError;

    @BeforeEach
    void setUp(){
        gestionnaireDto = new GestionnaireDTO(-6L,"Laurent","losange","Laurent.Losange@hotmail.com","458-458-4584","5858", null);
        gestionnaire = new Gestionnaire(1L,"Laurent","losange","Laurent.Losange@hotmail.com","5858","458-458-4584");
        gestionnaire.setId(1L);
        etudiant = new Etudiant("pascal","losange","pascal.losange@hotmail.com","585-585-5858", Departement.INFORMATIQUE,"5858585","5858");
        etudiant.setId(1L);
        cvEtudiant = new CvEtudiant("jeronimo","application/pdf",18L,"", LocalDateTime.now(),etudiant);
        cvEtudiant.setId(1L);
        cvCommentError = "Cv non conforme";
    }


    private Employeur creerEmployeurTest() {
        Employeur employeur = Employeur.builder()
                .firstName("Jean")
                .lastName("Dupont")
                .phone("5141234567")
                .email("jean.dupont@test.com")
                .town("Montréal")
                .businessName("Entreprise Test")
                .businessSector(SecteurActivite.INFORMATIQUE)
                .password("password")
                .build();

        employeur.setId(1L);

        return employeur;
    }

    @AfterEach
    void nettoyerAuthentification() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doitCreerCompteGestionnaire() throws EmailExistantException, NumeroTelephoneExistantException {
        when(gestionnaireRepository.save(any(Gestionnaire.class))).thenReturn(gestionnaire);

        GestionnaireDTO gestionnaireDtoBD = gestionnaireService.creerCompteGestionnaire(gestionnaireDto);

        assertThat(gestionnaireDtoBD).isNotNull().satisfies(dto -> {
                assertThat(dto.email()).isEqualTo(gestionnaire.getEmail());
                assertThat(dto.firstName()).isEqualTo(gestionnaire.getFirstName());
                assertThat(dto.id()).isEqualTo(gestionnaire.getId());

        });
    }

    @Test
    void doitLeverExceptionSiEmailExisteDeja()  {
        when(userAppRepository.findUserAppByEmail(any(String.class))).thenReturn(Optional.of(gestionnaire));

        assertThatThrownBy(() -> gestionnaireService.creerCompteGestionnaire(gestionnaireDto)).isInstanceOf(EmailExistantException.class);
    }

    @Test
    void doitLeverExceptionSiTelephoneExisteDeja()  {
        when(userAppRepository.findByPhoneNumber(any(String.class))).thenReturn(Optional.of(gestionnaire));

        assertThatThrownBy(() -> gestionnaireService.creerCompteGestionnaire(gestionnaireDto)).isInstanceOf(NumeroTelephoneExistantException.class);
    }

    @Test
    void doitMapperEtRetournerTousLesSecteurs() {
        List<SecteurEmployeurDTO> result =
                gestionnaireService.getAllSecteurs();

        assertThat(result)
                .hasSize(SecteurActivite.values().length)
                .extracting(SecteurEmployeurDTO::label)
                .contains(
                        SecteurActivite.INFORMATIQUE.getLabel(),
                        SecteurActivite.PHARMACEUTIQUE.getLabel(),
                        SecteurActivite.FINANCE.getLabel()
                );
    }

    @Test
    void doitMapperEtRetournerTousLesDepartements() {
        List<DepartementDTO> result =
                gestionnaireService.getAllDepartements();

        assertThat(result)
                .hasSize(Departement.values().length)
                .extracting(DepartementDTO::label)
                .contains(
                        Departement.INFORMATIQUE.getLabel(),
                        Departement.GENIE_PHYSIQUE.getLabel(),
                        Departement.EDUCATION_ENFANCE.getLabel()
                );
    }

    @Test
    void doitRetournerLesOffresEnAttente() {
        OffreDeStage offre = new OffreDeStage();
        offre.setId(1L);
        offre.setStatut(Statut.EN_ATTENTE);
        offre.setEmployeur(creerEmployeurTest());

        List<OffreDeStage> offres = List.of(offre);

        when(offreDeStageRepository.findByStatut(Statut.EN_ATTENTE))
                .thenReturn(offres);

        when(sessionService.filtrerParSessionActuelle(
                eq(offres),
                any()
        )).thenReturn(offres);

        List<OffreDeStageDTO> result =
                gestionnaireService.getOffresEnAttente();

        assertThat(result)
                .hasSize(1)
                .extracting(OffreDeStageDTO::id)
                .contains(1L);

        verify(offreDeStageRepository)
                .findByStatut(Statut.EN_ATTENTE);

        verify(sessionService)
                .filtrerParSessionActuelle(eq(offres), any());
    }

    @Test
    void doitApprouverUneOffreEnAttente()
            throws OffreIntrouvableException, OffreNonEnAttenteException {

        OffreDeStage offre = new OffreDeStage();
        offre.setId(1L);
        offre.setStatut(Statut.EN_ATTENTE);
        offre.setEmployeur(creerEmployeurTest());

        when(offreDeStageRepository.findById(1L))
                .thenReturn(Optional.of(offre));

        when(offreDeStageRepository.save(offre))
                .thenReturn(offre);

        OffreDeStageDTO result =
                gestionnaireService.approuverOffre(1L);
        verify(applicationEventPublisher).publishEvent(new OffreStatutModifieEvent(offre.getEmployeur(), Statut.ACCEPTEE, offre));

        assertThat(result).isNotNull();

        assertThat(offre.getStatut())
                .isEqualTo(Statut.ACCEPTEE);

        assertThat(offre.getRejectionComment())
                .isNull();

        verify(offreDeStageRepository)
                .findById(1L);

        verify(offreDeStageRepository)
                .save(offre);
    }

    @Test
    void doitLeverExceptionSiOffreIntrouvable()
            throws OffreNonEnAttenteException {

        when(offreDeStageRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                gestionnaireService.approuverOffre(1L)
        )
                .isInstanceOf(OffreIntrouvableException.class);

        verify(offreDeStageRepository, never())
                .save(any());
    }

    @Test
    void doitLeverExceptionSiOffreNonEnAttente()
            throws OffreIntrouvableException {

        OffreDeStage offre = new OffreDeStage();
        offre.setId(1L);
        offre.setStatut(Statut.ACCEPTEE);

        when(offreDeStageRepository.findById(1L))
                .thenReturn(Optional.of(offre));

        assertThatThrownBy(() ->
                gestionnaireService.approuverOffre(1L)
        )
                .isInstanceOf(OffreNonEnAttenteException.class);

        verify(offreDeStageRepository, never())
                .save(any());
    }


    @Test
    void doitRefuserUneOffreEnAttente()
            throws OffreIntrouvableException,
            OffreNonEnAttenteException,
            CommentaireRefusObligatoireException {

        OffreDeStage offre = new OffreDeStage();
        offre.setId(1L);
        offre.setStatut(Statut.EN_ATTENTE);
        offre.setEmployeur(creerEmployeurTest());

        when(offreDeStageRepository.findById(1L))
                .thenReturn(Optional.of(offre));

        when(offreDeStageRepository.save(offre))
                .thenReturn(offre);

        String commentaire = "L'offre ne respecte pas les exigences.";

        OffreDeStageDTO result =
                gestionnaireService.refuserOffre(1L, commentaire);

        assertThat(result).isNotNull();

        assertThat(offre.getStatut())
                .isEqualTo(Statut.REFUSEE);

        assertThat(offre.getRejectionComment())
                .isEqualTo(commentaire);

        verify(offreDeStageRepository).findById(1L);
        verify(offreDeStageRepository).save(offre);
        verify(applicationEventPublisher).publishEvent(new OffreStatutModifieEvent(
                offre.getEmployeur(), Statut.REFUSEE, offre));

        verify(applicationEventPublisher).publishEvent(
                new OffreSupprimerSoNotificationGestionnaireEvent(
                        ControllerPath.GESTIONNAIRE_OFFRE_ID_DETAIL
                                .build("1")
                )
        );
    }

    @Test
    void doitLeverExceptionSiCommentaireNull()
            throws OffreIntrouvableException,
            OffreNonEnAttenteException {

        OffreDeStage offre = new OffreDeStage();
        offre.setId(1L);
        offre.setStatut(Statut.EN_ATTENTE);

        when(offreDeStageRepository.findById(1L))
                .thenReturn(Optional.of(offre));

        assertThatThrownBy(() ->
                gestionnaireService.refuserOffre(1L, null)
        )
                .isInstanceOf(CommentaireRefusObligatoireException.class);

        verify(offreDeStageRepository, never())
                .save(any());
    }

    @Test
    void doitLeverExceptionSiCommentaireVide()
            throws OffreIntrouvableException,
            OffreNonEnAttenteException {

        OffreDeStage offre = new OffreDeStage();
        offre.setId(1L);
        offre.setStatut(Statut.EN_ATTENTE);

        when(offreDeStageRepository.findById(1L))
                .thenReturn(Optional.of(offre));

        assertThatThrownBy(() ->
                gestionnaireService.refuserOffre(1L, "")
        )
                .isInstanceOf(CommentaireRefusObligatoireException.class);

        verify(offreDeStageRepository, never())
                .save(any());
    }

    @Test
    void doitLeverExceptionSiCommentaireContientSeulementDesEspaces()
            throws OffreIntrouvableException,
            OffreNonEnAttenteException {

        OffreDeStage offre = new OffreDeStage();
        offre.setId(1L);
        offre.setStatut(Statut.EN_ATTENTE);

        when(offreDeStageRepository.findById(1L))
                .thenReturn(Optional.of(offre));

        assertThatThrownBy(() ->
                gestionnaireService.refuserOffre(1L, "   ")
        )
                .isInstanceOf(CommentaireRefusObligatoireException.class);

        verify(offreDeStageRepository, never())
                .save(any());
    }

    @Test
    void doitLeverExceptionSiOffreRefuseeNestPasEnAttente()
            throws OffreIntrouvableException,
            CommentaireRefusObligatoireException {

        OffreDeStage offre = new OffreDeStage();
        offre.setId(1L);
        offre.setStatut(Statut.ACCEPTEE);

        when(offreDeStageRepository.findById(1L))
                .thenReturn(Optional.of(offre));

        assertThatThrownBy(() ->
                gestionnaireService.refuserOffre(
                        1L,
                        "L'offre ne respecte pas les exigences."
                )
        )
                .isInstanceOf(OffreNonEnAttenteException.class);

        verify(offreDeStageRepository, never())
                .save(any());
    }

    @Test
    void doitRetournerLesCurriculumVitaeEnAttente(){
        List<CvEtudiant> listCv = List.of(cvEtudiant);

        when(cvEtudiantRepository.findByStatut(Statut.EN_ATTENTE)).thenReturn(listCv);
        when(sessionService.filtrerParSessionActuelle(
                eq(listCv),
                any()
        )).thenReturn(listCv);

        List<CvEtudiantDTO> cvEtudiantDTOs = gestionnaireService.getCurriculumVitaeEnAttente();

        assertThat(cvEtudiantDTOs)
                .hasSize(1)
                .first()
                .extracting(CvEtudiantDTO::fileName)
                .isEqualTo(cvEtudiant.getFileName());

        verify(cvEtudiantRepository).findByStatut(Statut.EN_ATTENTE);
    }

    @Test
    void doitRetournerLesCurriculumVitae(){
        List<CvEtudiant> listCv = new ArrayList<>();
        listCv.add(cvEtudiant);

        CvEtudiant cvRefuse = CvEtudiant.builder()
                .fileName(cvEtudiant.getFileName())
                .contentType(cvEtudiant.getContentType())
                .fileSize(cvEtudiant.getFileSize())
                .storagePath(cvEtudiant.getStoragePath())
                .uploadDate(cvEtudiant.getUploadDate())
                .etudiant(cvEtudiant.getEtudiant()).build();
        cvRefuse.setId(2L);
        cvRefuse.setStatut(Statut.REFUSEE);
        cvRefuse.setRejectionComment("Why not");
        listCv.add(cvRefuse);

        when(cvEtudiantRepository.findAll()).thenReturn(listCv);
        when(sessionService.filtrerParSessionActuelle(
                eq(listCv),
                any()
        )).thenReturn(listCv);

        List<CvEtudiantDTO> cvEtudiantDTOs = gestionnaireService.getTousLesCvs();

        assertThat(cvEtudiantDTOs)
                .hasSize(2)
                .first()
                .extracting(CvEtudiantDTO::fileName, CvEtudiantDTO::statut)
                .containsExactly(cvEtudiant.getFileName(), Statut.EN_ATTENTE);
        assertThat(cvEtudiantDTOs)
                .hasSize(2)
                .last()
                .extracting(CvEtudiantDTO::fileName,CvEtudiantDTO::statut)
                .containsExactly(cvEtudiant.getFileName(),Statut.REFUSEE);

        verify(cvEtudiantRepository).findAll();
    }

    @Test
    void doitApprouverCurriculumVitaeEnAttente() throws CurriculumVitaeNonEnAttente, CurriculumVitaeIntrouvable {
        when(cvEtudiantRepository.findById(1L)).thenReturn(Optional.of(cvEtudiant));
        when(cvEtudiantRepository.save(any(CvEtudiant.class))).thenReturn(cvEtudiant);

        CvEtudiantDTO result = gestionnaireService.approuverCurriculumVitae(1L);

        assertThat(result)
                .isNotNull()
                .satisfies(dto -> {
                    assertThat(dto.fileName()).isEqualTo(cvEtudiant.getFileName());
                    assertThat(dto.statut()).isEqualTo(Statut.ACCEPTEE);
                    assertThat(dto.rejectionComment()).isBlank();
                });

        verify(cvEtudiantRepository).findById(1L);
        verify(cvEtudiantRepository).save(cvEtudiant);
        verify(applicationEventPublisher).publishEvent(new CvStatutModifieEvent(etudiant, Statut.ACCEPTEE));
        verify(applicationEventPublisher).publishEvent(new CvSupprimerSoNotificationGestionnaireEvent(
                ControllerPath.GESTIONNAIRE_CV_ID_DETAIL.build("1")));
    }

    @Test
    void doitLeverExceptionSiCurriculumVitaeNonEnAttenteApprouver(){
        cvEtudiant.setStatut(Statut.REFUSEE);
        when(cvEtudiantRepository.findById(1L)).thenReturn(Optional.of(cvEtudiant));

        assertThatThrownBy(() -> gestionnaireService.approuverCurriculumVitae(1L)).isInstanceOf(CurriculumVitaeNonEnAttente.class);

        verify(cvEtudiantRepository).findById(1L);
        verify(cvEtudiantRepository, never()).save(any(CvEtudiant.class));
    }

    @Test
    void doitLeverExceptionSiCurriculumVitaeIntrouvableApprouver(){
        when(cvEtudiantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gestionnaireService.approuverCurriculumVitae(1L)).isInstanceOf(CurriculumVitaeIntrouvable.class);

        verify(cvEtudiantRepository).findById(1L);
        verify(cvEtudiantRepository, never()).save(any(CvEtudiant.class));
    }

    @Test
    void doitRefuserUnCurriculumVitaeEnAttente() throws CurriculumVitaeNonEnAttente, CurriculumVitaeIntrouvable, CommentaireRefusObligatoireException {
        when(cvEtudiantRepository.findById(1L)).thenReturn(Optional.of(cvEtudiant));
        when(cvEtudiantRepository.save(any(CvEtudiant.class))).thenReturn(cvEtudiant);

        CvEtudiantDTO result = gestionnaireService.refuserCurriculumVitae(1L,cvCommentError);

        assertThat(result)
                .isNotNull()
                .satisfies(dto -> {
                    assertThat(dto.fileName()).isEqualTo(cvEtudiant.getFileName());
                    assertThat(dto.statut()).isEqualTo(Statut.REFUSEE);
                    assertThat(dto.rejectionComment()).isEqualTo(cvCommentError);
                });

        verify(cvEtudiantRepository).findById(1L);
        verify(cvEtudiantRepository).save(cvEtudiant);
        verify(applicationEventPublisher).publishEvent(new CvStatutModifieEvent(etudiant, Statut.REFUSEE));
        verify(applicationEventPublisher).publishEvent(new CvSupprimerSoNotificationGestionnaireEvent(
                ControllerPath.GESTIONNAIRE_CV_ID_DETAIL.build("1")));
    }

    @Test
    void doitRetournerUnCvParID() throws CurriculumVitaeIntrouvable {
        when(cvEtudiantRepository.findById(cvEtudiant.getId())).thenReturn(Optional.of(cvEtudiant));

        CvEtudiantDTO cvEtudiantDTO = gestionnaireService.getCvParId(cvEtudiant.getId());

        assertThat(cvEtudiantDTO.id()).isEqualTo(cvEtudiant.getId());
        assertThat(cvEtudiantDTO.statut()).isEqualTo(cvEtudiant.getStatut());
        assertThat(cvEtudiantDTO.fileName()).isEqualTo(cvEtudiant.getFileName());
        verify(cvEtudiantRepository).findById(cvEtudiantDTO.id());
    }

    @Test
    void doitRetournerCvNotFound() {
        assertThatThrownBy(() -> gestionnaireService.getCvParId(-5L)).isInstanceOf(CurriculumVitaeIntrouvable.class);

        verify(cvEtudiantRepository,never()).findById(cvEtudiant.getId());
    }

    @Test
    void doitLeverExceptionSiCurriculumVitaeNonEnAttenteRefuser(){
        cvEtudiant.setStatut(Statut.REFUSEE);
        when(cvEtudiantRepository.findById(1L)).thenReturn(Optional.of(cvEtudiant));

        assertThatThrownBy(() -> gestionnaireService.refuserCurriculumVitae(1L,cvCommentError)).isInstanceOf(CurriculumVitaeNonEnAttente.class);

        verify(cvEtudiantRepository).findById(1L);
        verify(cvEtudiantRepository, never()).save(any(CvEtudiant.class));
    }

    @Test
    void doitLeverExceptionSiCurriculumVitaeIntrouvableRefuser(){
        when(cvEtudiantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gestionnaireService.refuserCurriculumVitae(1L,cvCommentError)).isInstanceOf(CurriculumVitaeIntrouvable.class);

        verify(cvEtudiantRepository).findById(1L);
        verify(cvEtudiantRepository, never()).save(any(CvEtudiant.class));
    }

    @Test
    void doitLeverExceptionSiCommentaireContientQueDesEspace(){
        cvCommentError = " ";
        when(cvEtudiantRepository.findById(1L)).thenReturn(Optional.of(cvEtudiant));

        assertThatThrownBy(() -> gestionnaireService.refuserCurriculumVitae(1L,cvCommentError)).isInstanceOf(CommentaireRefusObligatoireException.class);

        verify(cvEtudiantRepository).findById(1L);
        verify(cvEtudiantRepository, never()).save(any(CvEtudiant.class));
    }

    @Test
    void doitLeverExceptionSiCommentaireContientNull(){
        cvCommentError = null;
        when(cvEtudiantRepository.findById(1L)).thenReturn(Optional.of(cvEtudiant));

        assertThatThrownBy(() -> gestionnaireService.refuserCurriculumVitae(1L,cvCommentError)).isInstanceOf(CommentaireRefusObligatoireException.class);

        verify(cvEtudiantRepository).findById(1L);
        verify(cvEtudiantRepository, never()).save(any(CvEtudiant.class));
    }

    @Test
    void doitLeverExceptionSiCommentaireContientVide(){
        cvCommentError = "";
        when(cvEtudiantRepository.findById(1L)).thenReturn(Optional.of(cvEtudiant));

        assertThatThrownBy(() -> gestionnaireService.refuserCurriculumVitae(1L,cvCommentError)).isInstanceOf(CommentaireRefusObligatoireException.class);

        verify(cvEtudiantRepository).findById(1L);
        verify(cvEtudiantRepository, never()).save(any(CvEtudiant.class));
    }

    @Test
    void doitRetournePDF() throws Exception {
        when(cvEtudiantRepository.findById(1L)).thenReturn(Optional.of(cvEtudiant));
        Path pathAttendu = Path.of(cvEtudiant.getStoragePath());
        Resource mockResource = new ByteArrayResource(cvEtudiant.getFileName().getBytes());

        try (MockedStatic<StockageFichierUtils> stockageUtilsMock = mockStatic(StockageFichierUtils.class)) {
            stockageUtilsMock.when(() -> StockageFichierUtils.chargerFichier(pathAttendu))
                    .thenReturn(mockResource);

            Resource resource = gestionnaireService.telechargerCvParId(1L);


            assertThat(resource).isNotNull();
            assertThat(resource.getInputStream().readAllBytes())
                    .isEqualTo(mockResource.getContentAsByteArray());
            assertThat(resource.exists()).isTrue();
            assertThat(resource.isReadable()).isTrue();
            assertThat(resource.contentLength())
                    .isPositive()
                    .isEqualTo(mockResource.getContentAsByteArray().length);

        }

    }

    @Test
    void doitRetournerNotFoundQuandCvIntrouvable() {
        when(cvEtudiantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gestionnaireService.telechargerCvParId(99L))
                .isInstanceOf(CurriculumVitaeIntrouvable.class);

    }

    @Test
    void doitRetournerNotFoundQuandFichierPhysiqueIntrouvable() throws Exception {
        when(cvEtudiantRepository.findById(1L)).thenReturn(Optional.of(cvEtudiant));
        Path pathAttendu = Path.of(cvEtudiant.getStoragePath());

        try (MockedStatic<StockageFichierUtils> stockageUtilsMock = mockStatic(StockageFichierUtils.class)) {
            stockageUtilsMock.when(() -> StockageFichierUtils.chargerFichier(pathAttendu))
                    .thenThrow(FichierIntrouvableException.class);

            assertThatThrownBy(() -> gestionnaireService.telechargerCvParId(1L)).isInstanceOf(FichierIntrouvableException.class);
        }

    }

    @Test
    void doitGererFichierVide() throws Exception {
        when(cvEtudiantRepository.findById(1L)).thenReturn(Optional.of(cvEtudiant));
        Path pathAttendu = Path.of(cvEtudiant.getStoragePath());
        Resource pdfVide = new ByteArrayResource(new byte[0]);

        try (MockedStatic<StockageFichierUtils> stockageUtilsMock = mockStatic(StockageFichierUtils.class)) {
            stockageUtilsMock.when(() -> StockageFichierUtils.chargerFichier(pathAttendu))
                    .thenReturn(pdfVide);

            Resource resource = gestionnaireService.telechargerCvParId(1L);


            assertThat(resource).isNotNull();
            assertThat(resource.getInputStream().readAllBytes())
                    .isEqualTo(pdfVide.getContentAsByteArray());
            assertThat(resource.exists()).isTrue();
            assertThat(resource.isReadable()).isTrue();
            assertThat(resource.contentLength())
                    .isEqualTo(pdfVide.getContentAsByteArray().length);

        }
    }

    @Test
    void doitRetournerToutesLesOffres() {
        OffreDeStage offre = new OffreDeStage();
        offre.setId(1L);
        offre.setTitle("Développeur Java");
        offre.setStatut(Statut.EN_ATTENTE);
        offre.setEmployeur(creerEmployeurTest());

        List<OffreDeStage> offres = List.of(offre);

        when(offreDeStageRepository.findAll())
                .thenReturn(offres);

        when(sessionService.filtrerParSessionActuelle(
                eq(offres),
                any()
        )).thenReturn(offres);

        List<OffreDeStageDTO> result =
                gestionnaireService.getToutesLesOffres();

        assertThat(result)
                .hasSize(1)
                .first()
                .extracting(OffreDeStageDTO::id, OffreDeStageDTO::title)
                .containsExactly(1L, "Développeur Java");

        verify(offreDeStageRepository).findAll();

        verify(sessionService)
                .filtrerParSessionActuelle(eq(offres), any());
    }

    @Test
    void doitCreerOffreCiblee() throws Exception, DateFinAffichageApresDateDebutException {
        CreationOffreCibleeDTO dto = new CreationOffreCibleeDTO(
                "Stage Cible Java",
                "Description du stage ciblé",
                30.0,
                Departement.INFORMATIQUE,
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(30),
                LocalDate.now().plusDays(1),
                1L,
                1L
        );

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "offre.pdf",
                "application/pdf",
                "contenu pdf".getBytes()
        );

        Employeur employeur = creerEmployeurTest();
        employeur.setId(1L);

        Etudiant etudiant = new Etudiant("Pascal", "Losange", "pascal@test.com", "585-585-5858", Departement.INFORMATIQUE, "5858585", "5858");
        etudiant.setId(1L);

        when(employeurRepository.findById(1L)).thenReturn(Optional.of(employeur));
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));

        when(offreDeStageRepository.save(any(OffreCiblee.class)))
                .thenAnswer(invocation -> {
                    OffreCiblee offre = invocation.getArgument(0);
                    offre.setId(10L);
                    return offre;
                });

        try (MockedStatic<StockageFichierUtils> mockedUtils = mockStatic(StockageFichierUtils.class)) {
            mockedUtils.when(() -> StockageFichierUtils.sauvegarderPdf(any(MultipartFile.class), any(Path.class)))
                    .thenReturn(Paths.get("uploads/offres/offre.pdf"));

            OffreDeStageDTO result = gestionnaireService.creerOffreCiblee(dto, file);

            assertThat(result).isNotNull();
            assertThat(result.title()).isEqualTo("Stage Cible Java");
            assertThat(result.statut()).isEqualTo(Statut.EN_ATTENTE);

            verify(employeurRepository).findById(1L);
            verify(etudiantRepository).findById(1L);
            verify(offreDeStageRepository).save(any(OffreCiblee.class));
            verify(applicationEventPublisher).publishEvent(any(NouvelleOffreTeleverseeEvent.class));
        }
    }

    @Test
    void doitRefuserUneOffreCibleePourUnEtudiantAvecStageTrouve() {
        CreationOffreCibleeDTO dto = new CreationOffreCibleeDTO(
                "Stage Java", "Description", 30.0, Departement.INFORMATIQUE,
                LocalDate.now().plusDays(2), LocalDate.now().plusDays(30),
                LocalDate.now().plusDays(1), 1L, 1L);
        Etudiant etudiant = new Etudiant();
        etudiant.setId(1L);
        when(employeurRepository.findById(1L)).thenReturn(Optional.of(creerEmployeurTest()));
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));

        for (boolean stageRattache : new boolean[]{false, true}) {
            etudiant.setStatut(stageRattache ? StatutEtudiant.EN_RECHERCHE : StatutEtudiant.STAGE_TROUVE);
            etudiant.setCandidatureStage(stageRattache ? new Candidature() : null);

            assertThatThrownBy(() -> gestionnaireService.creerOffreCiblee(dto, null))
                    .isInstanceOf(StageDejaTrouveException.class);
        }

        verifyNoInteractions(offreDeStageRepository, applicationEventPublisher);
    }

    @Test
    void doitRetournerTousLesProfesseurs() {
        Professeur professeur1 = Professeur.builder()
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean@test.com")
                .password("password")
                .matricule("P001")
                .phoneNumber("5141111111")
                .department(Departement.INFORMATIQUE)
                .build();
        professeur1.setId(1L);

        Professeur professeur2 = Professeur.builder()
                .firstName("Marie")
                .lastName("Tremblay")
                .email("marie@test.com")
                .password("password")
                .matricule("P002")
                .phoneNumber("5142222222")
                .department(Departement.GENIE_PHYSIQUE)
                .build();
        professeur2.setId(2L);

        List<Professeur> professeurs = List.of(professeur1, professeur2);
        when(professeurRepository.findAll()).thenReturn(professeurs);
        when(sessionService.getSessionActuelle()).thenReturn(new SessionDTO(Saison.AUTOMNE, 2026));
        when(sessionService.filtrerUtilisateursParSession(professeurs, Saison.AUTOMNE, 2026))
                .thenReturn(professeurs);

        List<ProfesseurDTO> result = gestionnaireService.getAllProfesseurs();

        assertThat(result)
                .hasSize(2)
                .extracting(ProfesseurDTO::id)
                .containsExactly(1L, 2L);

        assertThat(result)
                .extracting(ProfesseurDTO::firstName)
                .containsExactly("Jean", "Marie");

        verify(professeurRepository).findAll();
    }

    @Test
    void doitAssignerUnProfesseurAPlusieursEtudiants()
            throws UtilisateurIntrouvableException {

        Professeur professeur = Professeur.builder()
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean@test.com")
                .password("password")
                .matricule("P001")
                .phoneNumber("5141111111")
                .department(Departement.INFORMATIQUE)
                .build();
        professeur.setId(5L);

        Etudiant etudiant2 = new Etudiant(
                "Marie", "Tremblay", "marie@test.com",
                "5142222222", Departement.INFORMATIQUE, "E002", "password"
        );
        etudiant2.setId(2L);

        when(professeurRepository.findById(5L))
                .thenReturn(Optional.of(professeur));

        when(etudiantRepository.findAllById(List.of(1L, 2L)))
                .thenReturn(List.of(etudiant, etudiant2));

        when(etudiantRepository.saveAll(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AssignationProfesseurDTO dto =
                new AssignationProfesseurDTO(List.of(1L, 2L));

        List<EtudiantDTO> result =
                gestionnaireService.assignerProfesseur(5L, dto);

        assertThat(result).hasSize(2);

        assertThat(etudiant.getProfesseur()).isEqualTo(professeur);
        assertThat(etudiant2.getProfesseur()).isEqualTo(professeur);

        verify(professeurRepository).findById(5L);
        verify(etudiantRepository).findAllById(List.of(1L, 2L));
        verify(etudiantRepository).saveAll(any());
        ArgumentCaptor<ProfesseurAssigneEvent> captor =
                ArgumentCaptor.forClass(ProfesseurAssigneEvent.class);

        verify(applicationEventPublisher, times(1))
                .publishEvent(captor.capture());

        ProfesseurAssigneEvent event = captor.getValue();

        assertThat(event.professeur()).isEqualTo(professeur);
        assertThat(event.etudiants()).containsExactly(etudiant, etudiant2);
    }

    @Test
    void doitRemplacerAncienProfesseurLorsDeReassignation()
            throws UtilisateurIntrouvableException {

        Professeur ancienProfesseur = Professeur.builder()
                .firstName("Paul")
                .lastName("Martin")
                .email("paul@test.com")
                .password("password")
                .matricule("P001")
                .phoneNumber("5141111111")
                .department(Departement.INFORMATIQUE)
                .build();

        Professeur nouveauProfesseur = Professeur.builder()
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean@test.com")
                .password("password")
                .matricule("P002")
                .phoneNumber("5142222222")
                .department(Departement.INFORMATIQUE)
                .build();

        etudiant.setProfesseur(ancienProfesseur);

        when(professeurRepository.findById(5L))
                .thenReturn(Optional.of(nouveauProfesseur));

        when(etudiantRepository.findAllById(List.of(1L)))
                .thenReturn(List.of(etudiant));

        when(etudiantRepository.saveAll(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AssignationProfesseurDTO dto =
                new AssignationProfesseurDTO(List.of(1L));

        gestionnaireService.assignerProfesseur(5L, dto);

        assertThat(etudiant.getProfesseur())
                .isEqualTo(nouveauProfesseur);

        verify(etudiantRepository).saveAll(any());
    }

    @Test
    void doitLeverExceptionSiProfesseurIntrouvable() {
        when(professeurRepository.findById(99L))
                .thenReturn(Optional.empty());

        AssignationProfesseurDTO dto =
                new AssignationProfesseurDTO(List.of(1L, 2L));

        assertThatThrownBy(() ->
                gestionnaireService.assignerProfesseur(99L, dto)
        ).isInstanceOf(UtilisateurIntrouvableException.class);

        verify(professeurRepository).findById(99L);

        verify(etudiantRepository, never())
                .findAllById(any());

        verify(etudiantRepository, never())
                .saveAll(any());
        verify(applicationEventPublisher, never())
                .publishEvent(any(ProfesseurAssigneEvent.class));
    }

    @Test
    void doitLeverExceptionSiUnEtudiantEstIntrouvable() {
        Professeur professeur = Professeur.builder()
                .firstName("Jean")
                .lastName("Dupont")
                .email("jean@test.com")
                .password("password")
                .matricule("P001")
                .phoneNumber("5141111111")
                .department(Departement.INFORMATIQUE)
                .build();

        professeur.setId(5L);

        when(professeurRepository.findById(5L))
                .thenReturn(Optional.of(professeur));

        when(etudiantRepository.findAllById(List.of(1L, 2L)))
                .thenReturn(List.of(etudiant));

        AssignationProfesseurDTO dto =
                new AssignationProfesseurDTO(List.of(1L, 2L));

        assertThatThrownBy(() ->
                gestionnaireService.assignerProfesseur(5L, dto)
        ).isInstanceOf(UtilisateurIntrouvableException.class);

        verify(professeurRepository).findById(5L);

        verify(etudiantRepository)
                .findAllById(List.of(1L, 2L));

        verify(etudiantRepository, never())
                .saveAll(any());
        verify(applicationEventPublisher, never())
                .publishEvent(any(ProfesseurAssigneEvent.class));

    }

    @Test
    void doitCreerContratAvecSucces() throws Exception {
        Long candidatureId = 1L;
        String emailGestionnaire = "Laurent.Losange@hotmail.com";

        Candidature candidature = new Candidature();
        candidature.setId(candidatureId);
        candidature.setStatut(StatutCandidature.STAGE_TROUVE);
        candidature.setEtudiant(etudiant);
        etudiant.setStatut(StatutEtudiant.STAGE_TROUVE);
        etudiant.setCandidatureStage(candidature);

        Contrat contratSauvegarde = Contrat.builder()
                .candidature(candidature)
                .gestionnaire(gestionnaire)
                .build();

        contratSauvegarde.setId(10L);


        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(emailGestionnaire);


        try (MockedStatic<SecurityContextHolder> securityContextHolderMock = mockStatic(SecurityContextHolder.class)) {
            securityContextHolderMock.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userAppRepository.findUserAppByEmail(emailGestionnaire))
                    .thenReturn(Optional.of(gestionnaire));
            when(candidatureRepository.findById(candidatureId))
                    .thenReturn(Optional.of(candidature));
            when(contratRepository.save(any(Contrat.class)))
                    .thenReturn(contratSauvegarde);

            when(contratRepository.existsByCandidatureId(candidatureId))
                    .thenReturn(false);

            ContratDTO result = gestionnaireService.creerContrat(candidatureId);

            assertThat(result).isNotNull();

            verify(userAppRepository).findUserAppByEmail(emailGestionnaire);
            verify(candidatureRepository).findById(candidatureId);
            verify(contratRepository).save(any(Contrat.class));
            verify(contratRepository).existsByCandidatureId(candidatureId);
            verify(contratRepository).save(any(Contrat.class));
        }
    }


    @Test
    void doitRetournerLesStagesDeclares() throws Exception {

        Candidature stage = new Candidature(etudiant, null, LocalDateTime.now());
        stage.setId(10L);
        stage.setStatut(StatutCandidature.STAGE_TROUVE);

        List<Candidature> candidatures = List.of(stage);

        when(candidatureRepository.findByStatut(StatutCandidature.STAGE_TROUVE))
                .thenReturn(candidatures);

        when(sessionService.filtrerParSessionActuelle(
                eq(candidatures),
                any()
        )).thenReturn(candidatures);

        List<CandidatureDTO> resultats =
                gestionnaireService.getCandidaturesByStatus("STAGE_TROUVE");

        assertThat(resultats).hasSize(1);
        assertThat(resultats.getFirst().id()).isEqualTo(10L);
        assertThat(resultats.getFirst().statut())
                .isEqualTo(StatutCandidature.STAGE_TROUVE);

        verify(candidatureRepository)
                .findByStatut(StatutCandidature.STAGE_TROUVE);
    }

    @Test
    void doitLeverExceptionSiUtilisateurIntrouvablePourCreationContrat() {

        Long candidatureId = 1L;
        String emailGestionnaire = "inconnu@hotmail.com";

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(emailGestionnaire);

        try (MockedStatic<SecurityContextHolder> securityContextHolderMock = mockStatic(SecurityContextHolder.class)) {
            securityContextHolderMock.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userAppRepository.findUserAppByEmail(emailGestionnaire))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> gestionnaireService.creerContrat(candidatureId))
                    .isInstanceOf(UtilisateurIntrouvableException.class);

            verify(userAppRepository).findUserAppByEmail(emailGestionnaire);
            verify(candidatureRepository, never()).findById(any());
            verify(contratRepository, never()).save(any());
        }
    }

    @Test
    void doitLeverExceptionSiCandidatureIntrouvablePourCreationContrat() {
        Long candidatureId = 99L;
        String emailGestionnaire = "Laurent.Losange@hotmail.com";

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(emailGestionnaire);

        try (MockedStatic<SecurityContextHolder> securityContextHolderMock = mockStatic(SecurityContextHolder.class)) {
            securityContextHolderMock.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userAppRepository.findUserAppByEmail(emailGestionnaire))
                    .thenReturn(Optional.of(gestionnaire));
            when(candidatureRepository.findById(candidatureId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> gestionnaireService.creerContrat(candidatureId))
                    .isInstanceOf(CandidatureIntrouvableException.class);

            verify(candidatureRepository).findById(candidatureId);
            verify(contratRepository, never()).save(any());
        }
    }

    @Test
    void doitLeverExceptionSiStatutCandidatureInvalidePourCreationContrat() {
        Long candidatureId = 1L;
        String emailGestionnaire = "Laurent.Losange@hotmail.com";

        Candidature candidature = new Candidature();
        candidature.setId(candidatureId);

        candidature.setStatut(StatutCandidature.ACCEPTEE);

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(emailGestionnaire);

        try (MockedStatic<SecurityContextHolder> securityContextHolderMock = mockStatic(SecurityContextHolder.class)) {
            securityContextHolderMock.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            when(userAppRepository.findUserAppByEmail(emailGestionnaire))
                    .thenReturn(Optional.of(gestionnaire));
            when(candidatureRepository.findById(candidatureId))
                    .thenReturn(Optional.of(candidature));

            assertThatThrownBy(() -> gestionnaireService.creerContrat(candidatureId))
                    .isInstanceOf(StatutCandidatureInvalideException.class);

            verify(candidatureRepository).findById(candidatureId);
            verify(contratRepository, never()).save(any());
        }
    }

    @Test
    void doitLeverExceptionSiContratExisteDejaPourCreationContrat() {
        Long candidatureId = 1L;
        String emailGestionnaire = "Laurent.Losange@hotmail.com";

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(emailGestionnaire);

        try (MockedStatic<SecurityContextHolder> securityContextHolderMock =
                     mockStatic(SecurityContextHolder.class)) {

            securityContextHolderMock
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);

            when(userAppRepository.findUserAppByEmail(emailGestionnaire))
                    .thenReturn(Optional.of(gestionnaire));

            when(candidatureRepository.findById(candidatureId))
                    .thenReturn(Optional.of(new Candidature()));

            when(contratRepository.existsByCandidatureId(candidatureId))
                    .thenReturn(true);

            assertThatThrownBy(() ->
                    gestionnaireService.creerContrat(candidatureId)
            ).isInstanceOf(ContratExistantException.class);

            verify(contratRepository).existsByCandidatureId(candidatureId);
            verify(contratRepository, never()).save(any(Contrat.class));
        }
    }

    @Test
    void doitSignerUnContratAvecSucces() throws Exception {
        Long contratId = 1L;
        String emailGestionnaire = gestionnaire.getEmail();
        String motDePasse = "5858";

        Contrat contrat = new Contrat();
        contrat.setId(contratId);

        Candidature candidature = new Candidature();
        candidature.setId(10L);
        contrat.setCandidature(candidature);
        contrat.setGestionnaire(gestionnaire);

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(emailGestionnaire);

        try (MockedStatic<SecurityContextHolder> securityContextHolderMock =
                     mockStatic(SecurityContextHolder.class)) {

            securityContextHolderMock
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);

            when(userAppRepository.findUserAppByEmail(emailGestionnaire))
                    .thenReturn(Optional.of(gestionnaire));

            when(passwordEncoder.matches(motDePasse, gestionnaire.getPassword()))
                    .thenReturn(true);

            when(contratRepository.findById(contratId))
                    .thenReturn(Optional.of(contrat));

            when(contratRepository.save(contrat))
                    .thenReturn(contrat);

            ContratDTO result =
                    gestionnaireService.signerContrat(contratId, motDePasse);
            verify(applicationEventPublisher).publishEvent(new ContratSigneEvent(contrat));

            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(contratId);
            assertThat(result.candidatureId()).isEqualTo(10L);
            assertThat(result.gestionnaireId()).isEqualTo(gestionnaire.getId());
            assertThat(result.dateSignatureGestionnaire()).isNotNull();

            verify(userAppRepository).findUserAppByEmail(emailGestionnaire);
            verify(passwordEncoder).matches(motDePasse, gestionnaire.getPassword());
            verify(contratRepository).findById(contratId);
            verify(contratRepository).save(contrat);
        }
    }

    @Test
    void doitLeverExceptionSiMotDePasseInvalidePourSignature() {
        Long contratId = 1L;
        String emailGestionnaire = gestionnaire.getEmail();
        String motDePasse = "mauvaisMotDePasse";

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(emailGestionnaire);

        try (MockedStatic<SecurityContextHolder> securityContextHolderMock =
                     mockStatic(SecurityContextHolder.class)) {

            securityContextHolderMock
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);

            when(userAppRepository.findUserAppByEmail(emailGestionnaire))
                    .thenReturn(Optional.of(gestionnaire));

            when(passwordEncoder.matches(motDePasse, gestionnaire.getPassword()))
                    .thenReturn(false);

            assertThatThrownBy(() ->
                    gestionnaireService.signerContrat(contratId, motDePasse)
            ).isInstanceOf(MotDePasseInvalideException.class);

            verify(passwordEncoder).matches(motDePasse, gestionnaire.getPassword());
            verify(contratRepository, never()).save(any(Contrat.class));
        }
    }

    @Test
    void doitLeverExceptionSiContratIntrouvablePourSignature() {
        Long contratId = 1L;
        String emailGestionnaire = gestionnaire.getEmail();
        String motDePasse = "5858";

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(emailGestionnaire);

        try (MockedStatic<SecurityContextHolder> securityContextHolderMock =
                     mockStatic(SecurityContextHolder.class)) {

            securityContextHolderMock
                    .when(SecurityContextHolder::getContext)
                    .thenReturn(securityContext);

            when(userAppRepository.findUserAppByEmail(emailGestionnaire))
                    .thenReturn(Optional.of(gestionnaire));

            when(passwordEncoder.matches(motDePasse, gestionnaire.getPassword()))
                    .thenReturn(true);

            when(contratRepository.findById(contratId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() ->
                    gestionnaireService.signerContrat(contratId, motDePasse)
            ).isInstanceOf(ContratIntrouvableException.class);

            verify(contratRepository).findById(contratId);
            verify(contratRepository, never()).save(any(Contrat.class));
        }
    }

    @Test
    void doitRetournerUneOffreParId() throws Exception {
        OffreDeStage offre = new OffreDeStage();
        offre.setId(15L);
        offre.setTitle("Dev junior");
        when(offreDeStageRepository.findById(15L)).thenReturn(Optional.of(offre));

        OffreDeStageDTO result = gestionnaireService.getOffreParId(15L);

        assertThat(result.id()).isEqualTo(15L);
        assertThat(result.title()).isEqualTo("Dev junior");
        verify(offreDeStageRepository).findById(15L);
    }

    @Test
    void doitRefuserUneOffreIntrouvableParId() {
        when(offreDeStageRepository.findById(15L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gestionnaireService.getOffreParId(15L))
                .isInstanceOf(OffreIntrouvableException.class);
    }

    @Test
    void doitRetournerSeulementLesEtudiantsDeLaSessionActuelle() {
        Etudiant ancienEtudiant = new Etudiant();
        ancienEtudiant.setId(2L);
        List<Etudiant> tous = List.of(etudiant, ancienEtudiant);
        when(etudiantRepository.findAll()).thenReturn(tous);
        when(sessionService.filtrerUtilisateursParSessionActuelle(tous)).thenReturn(List.of(etudiant));

        List<EtudiantDTO> result = gestionnaireService.getAllEtudiants();

        assertThat(result).extracting(EtudiantDTO::id).containsExactly(etudiant.getId());
        verify(sessionService).filtrerUtilisateursParSessionActuelle(tous);
    }

    @Test
    void doitRetournerTousLesEmployeursSousFormeDeDto() {
        Employeur employeur = creerEmployeurTest();
        when(employeurRepository.findAll()).thenReturn(List.of(employeur));

        List<EmployeurDTO> result = gestionnaireService.getAllEmployeurs();

        assertThat(result).singleElement().satisfies(dto -> {
            assertThat(dto.id()).isEqualTo(employeur.getId());
            assertThat(dto.businessName()).isEqualTo(employeur.getBusinessName());
        });
        verify(employeurRepository).findAll();
    }

    @Test
    void doitRetournerLeContratDeLaCandidature() throws Exception {
        Candidature candidature = new Candidature();
        candidature.setId(10L);
        Contrat contrat = new Contrat(candidature, gestionnaire);
        contrat.setId(20L);
        when(contratRepository.findByCandidatureId(10L)).thenReturn(Optional.of(contrat));

        ContratDTO result = gestionnaireService.getContratParCandidatureId(10L);

        assertThat(result.id()).isEqualTo(20L);
        assertThat(result.candidatureId()).isEqualTo(10L);
        assertThat(result.gestionnaireId()).isEqualTo(gestionnaire.getId());
        verify(contratRepository).findByCandidatureId(10L);
    }

    @Test
    void doitRefuserUnContratIntrouvablePourLaCandidature() {
        when(contratRepository.findByCandidatureId(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gestionnaireService.getContratParCandidatureId(10L))
                .isInstanceOf(ContratIntrouvableException.class);
    }

    @Test
    void doitRetournerLEntrevueDeLaCandidature() throws Exception {
        Candidature candidature = new Candidature();
        candidature.setId(10L);
        Entrevue entrevue = new Entrevue();
        entrevue.setId(30L);
        entrevue.setCandidature(candidature);
        when(entrevueRepository.findByCandidatureId(10L)).thenReturn(Optional.of(entrevue));

        EntrevueDTO result = gestionnaireService.getEntrevueParCandidatureId(10L);

        assertThat(result.id()).isEqualTo(30L);
        assertThat(result.candidatureId()).isEqualTo(10L);
        verify(entrevueRepository).findByCandidatureId(10L);
    }

    @Test
    void doitRefuserUneEntrevueIntrouvablePourLaCandidature() {
        when(entrevueRepository.findByCandidatureId(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gestionnaireService.getEntrevueParCandidatureId(10L))
                .isInstanceOf(EntrevueIntrouvableException.class);
    }

    @Test
    void doitRefuserLesStatutsInvalides() {
        String[] statutsInvalides = {null, "", "INCONNU", "   "};

        for (String statut : statutsInvalides) {
            assertThatThrownBy(() -> gestionnaireService.getCandidaturesByStatus(statut))
                    .as("Statut invalide : <%s>", statut)
                    .isInstanceOf(StatutCandidatureInvalideException.class)
                    .hasMessage("error.invalid_candidature");
        }

        verifyNoInteractions(candidatureRepository, sessionService);
    }

    @Test
    void doitAccepterUnStatutDeCandidatureEnMinuscules() throws Exception {
        OffreDeStage offre = new OffreDeStage();
        offre.setCreatedAt(LocalDateTime.of(2026, 11, 12, 10, 0));
        Candidature candidature = new Candidature(etudiant, offre, LocalDateTime.now());
        candidature.setId(10L);
        candidature.setStatut(StatutCandidature.STAGE_TROUVE);
        List<Candidature> candidatures = List.of(candidature);
        when(candidatureRepository.findByStatut(StatutCandidature.STAGE_TROUVE)).thenReturn(candidatures);
        when(sessionService.filtrerParSessionActuelle(eq(candidatures), any())).thenReturn(candidatures);

        List<CandidatureDTO> result = gestionnaireService.getCandidaturesByStatus("stage_trouve");

        assertThat(result).extracting(CandidatureDTO::id).containsExactly(10L);
        verify(candidatureRepository).findByStatut(StatutCandidature.STAGE_TROUVE);
        verify(sessionService).filtrerParSessionActuelle(eq(candidatures), dateCandidature.capture());
        assertThat(dateCandidature.getValue().apply(candidature)).isEqualTo(offre.getCreatedAt());
    }

    @Test
    void doitRefuserUneOffreCibleeSiEmployeurIntrouvable() {
        CreationOffreCibleeDTO dto = creerOffreCibleeDto(
                LocalDate.now().plusDays(10), LocalDate.now().plusDays(30), LocalDate.now().plusDays(5));
        when(employeurRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gestionnaireService.creerOffreCiblee(dto, null))
                .isInstanceOf(UtilisateurIntrouvableException.class);
        verifyNoInteractions(etudiantRepository, offreDeStageRepository, applicationEventPublisher);
    }

    @Test
    void doitRefuserUneOffreCibleeSiEtudiantIntrouvable() {
        CreationOffreCibleeDTO dto = creerOffreCibleeDto(
                LocalDate.now().plusDays(10), LocalDate.now().plusDays(30), LocalDate.now().plusDays(5));
        when(employeurRepository.findById(1L)).thenReturn(Optional.of(creerEmployeurTest()));
        when(etudiantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gestionnaireService.creerOffreCiblee(dto, null))
                .isInstanceOf(UtilisateurIntrouvableException.class);
        verifyNoInteractions(offreDeStageRepository, applicationEventPublisher);
    }

    @Test
    void doitRefuserUneOffreCibleeDontLeDebutEstPasse() {
        LocalDate aujourdHui = LocalDate.now();
        verifierRefusDatesOffreCiblee(aujourdHui.minusDays(10), aujourdHui.plusDays(30),
                aujourdHui.plusDays(5), DateAvantAujourdhuiException.class);
    }

    @Test
    void doitRefuserUneOffreCibleeDontLaFinPrecedeLeDebut() {
        LocalDate aujourdHui = LocalDate.now();
        verifierRefusDatesOffreCiblee(aujourdHui.plusDays(10), aujourdHui.plusDays(5),
                aujourdHui.plusDays(3), DateFinAvantDateDebutException.class);
    }

    @Test
    void doitRefuserUneOffreCibleeDontLaFinEgaleLeDebut() {
        LocalDate aujourdHui = LocalDate.now();
        verifierRefusDatesOffreCiblee(aujourdHui.plusDays(10), aujourdHui.plusDays(10),
                aujourdHui.plusDays(3), DateFinAvantDateDebutException.class);
    }

    @Test
    void doitRefuserUneOffreCibleeDontLAffichageEstExpire() {
        LocalDate aujourdHui = LocalDate.now();
        verifierRefusDatesOffreCiblee(aujourdHui.plusDays(10), aujourdHui.plusDays(30),
                aujourdHui.minusDays(10), DateFinAffichageAvantAujourdhuiException.class);
    }

    @Test
    void doitRefuserUneOffreCibleeDontLAffichageDepasseLeDebut() {
        LocalDate aujourdHui = LocalDate.now();
        verifierRefusDatesOffreCiblee(aujourdHui.plusDays(10), aujourdHui.plusDays(30),
                aujourdHui.plusDays(15), DateFinAffichageApresDateDebutException.class);
    }

    @Test
    void doitRefuserUneOffreCibleeSansFichier() {
        verifierRefusFichierOffreCiblee(null);
    }

    @Test
    void doitRefuserUneOffreCibleeAvecFichierVide() {
        verifierRefusFichierOffreCiblee(new MockMultipartFile("file", new byte[0]));
    }

    private CreationOffreCibleeDTO creerOffreCibleeDto(LocalDate debut, LocalDate fin, LocalDate finAffichage) {
        return new CreationOffreCibleeDTO("Stage Java", "Description", 25.0,
                Departement.INFORMATIQUE, debut, fin, finAffichage, 1L, 1L);
    }

    private void verifierRefusDatesOffreCiblee(LocalDate debut, LocalDate fin, LocalDate finAffichage,
                                              Class<? extends Throwable> exception) {
        CreationOffreCibleeDTO dto = creerOffreCibleeDto(debut, fin, finAffichage);
        when(employeurRepository.findById(1L)).thenReturn(Optional.of(creerEmployeurTest()));
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));

        assertThatThrownBy(() -> gestionnaireService.creerOffreCiblee(dto, null)).isInstanceOf(exception);
        verifyNoInteractions(offreDeStageRepository, applicationEventPublisher);
    }

    private void verifierRefusFichierOffreCiblee(MultipartFile file) {
        LocalDate aujourdHui = LocalDate.now();
        CreationOffreCibleeDTO dto = creerOffreCibleeDto(
                aujourdHui.plusDays(10), aujourdHui.plusDays(30), aujourdHui.plusDays(5));
        when(employeurRepository.findById(1L)).thenReturn(Optional.of(creerEmployeurTest()));
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(etudiant));

        assertThatThrownBy(() -> gestionnaireService.creerOffreCiblee(dto, file))
                .isInstanceOf(FichierCorrompuException.class);
        verifyNoInteractions(offreDeStageRepository, applicationEventPublisher);
    }

    @Test
    void doitRappelerUniquementLesSignaturesManquantes() throws Exception {
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(gestionnaire.getEmail(), "test"));
        try {
            when(userAppRepository.findUserAppByEmail(gestionnaire.getEmail())).thenReturn(Optional.of(gestionnaire));
            for (int signatures = 0; signatures < 4; signatures++) {
                Contrat contrat = new Contrat(new Candidature(), gestionnaire);
                if ((signatures & 1) != 0) contrat.setDateSignatureEtudiant(LocalDateTime.now());
                if ((signatures & 2) != 0) contrat.setDateSignatureEmployeur(LocalDateTime.now());
                when(contratRepository.findById(42L)).thenReturn(Optional.of(contrat));
                int nombre = 2 - Integer.bitCount(signatures);
                assertThat(gestionnaireService.rappelerSignatureContrat(42L)).isEqualTo(nombre);
                if (nombre > 0) verify(notificationService).rappelerSignatureContrat(contrat);
                else verifyNoInteractions(notificationService);
                clearInvocations(notificationService);
            }
        } finally { org.springframework.security.core.context.SecurityContextHolder.clearContext(); }
    }

    @Test
    void neDoitPasRappelerUnContratSigneParLeGestionnaire() throws Exception {
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(gestionnaire.getEmail(), "test"));
        try {
            when(userAppRepository.findUserAppByEmail(gestionnaire.getEmail())).thenReturn(Optional.of(gestionnaire));
            Contrat contrat = new Contrat(new Candidature(), gestionnaire);
            contrat.setDateSignatureGestionnaire(LocalDateTime.now());
            when(contratRepository.findById(42L)).thenReturn(Optional.of(contrat));
            assertThat(gestionnaireService.rappelerSignatureContrat(42L)).isZero();
            verifyNoInteractions(notificationService);
        } finally { org.springframework.security.core.context.SecurityContextHolder.clearContext(); }
    }

    @Test
    void doitConserverLaDateDeCreationDuContratLorsDesSignatures() {
        Candidature candidature = new Candidature(); candidature.setId(20L);
        Contrat contrat = new Contrat(candidature, gestionnaire); contrat.setId(42L);
        contrat.initialiserDateCreation();
        LocalDateTime creation = contrat.getCreatedAt();
        contrat.setDateSignatureEtudiant(LocalDateTime.now());
        contrat.initialiserDateCreation();
        assertThat(contrat.getCreatedAt()).isEqualTo(creation);
        assertThat(ContratDTO.of(contrat).createdAt()).isEqualTo(creation);
    }

    @Test
    void construitLeDtoMetricGestionnaireAvecLesValeursCalculees() throws Exception {
        when(donneesEtudiantService.countEtudiantsInscritsSessionActuelle()).thenReturn(20L);
        when(donneesEtudiantService.countEtudiantSansStageSessionActuelle()).thenReturn(8L);
        when(donneesEtudiantService.countEtudiantAvecStageSessionActuelle()).thenReturn(12L);
        when(donneesEtudiantService.countEtudiantsCvEnAttenteSessionActuelle()).thenReturn(3L);

        when(donneesProfesseurService.countProfesseurInscritSessionActuelle()).thenReturn(1L);
        when(donneesProfesseurService.countProfesseurAvecEtudiantSessionActuelle()).thenReturn(4L);
        when(donneesProfesseurService.countProfesseurSansEtudiantSessionActuelle()).thenReturn(1L);
        when(donneesProfesseurService.compterMoyenneEtudiantParProfesseur()).thenReturn(2L);

        when(donneesEmployeurService.compterEmployeurSessionActuelle()).thenReturn(10L);
        when(donneesOffreService.compterOffreActiveSessionActuelle()).thenReturn(6L);
        when(donneesOffreService.compterOffresParStatut(Statut.EN_ATTENTE)).thenReturn(2L);
        when(donneesOffreService.compterOffreSansStagiaireSessionActuelle()).thenReturn(5L);
        when(donneesOffreService.compterOffreAvecAuMoinsUnStagiaireSessionActuelle()).thenReturn(3L);
        when(donneesOffreService.getOffres()).thenReturn(12L);

        when(donneesContratService.countContratsASignerGestionnaireSessionActuelle()).thenReturn(2L);
        when(donneesContratService.countContratSignerGestionnaireSessionActuelle()).thenReturn(6L);
        when(donneesContratService.countAllSessionActuelle()).thenReturn(8L);
        when(donneesContratService.countContratBloque()).thenReturn(1L);

        MetricGestionnaireDTO resultat = gestionnaireService.obtenirMetric();

        assertThat(resultat).isNotNull();
        assertThat(resultat.etudiants()).satisfies(stats -> {
            assertThat(stats.etudiantInscrits()).isEqualTo(20L);
            assertThat(stats.aucunStageTrouve()).isEqualTo(8L);
            assertThat(stats.stageTrouve()).isEqualTo(12L);
            assertThat(stats.cvVerification()).isEqualTo(3L);
        });
        assertThat(resultat.professeurs()).satisfies(stats -> {
            assertThat(stats.professeurEleve()).isEqualTo(4L);
            assertThat(stats.professeurSansEleve()).isEqualTo(1L);
            assertThat(stats.moyenneEleve()).isEqualTo(2L);
        });
        assertThat(resultat.employeurs()).satisfies(stats -> {
            assertThat(stats.employeursInscrits()).isEqualTo(10L);
            assertThat(stats.offresActives()).isEqualTo(6L);
            assertThat(stats.offreVerification()).isEqualTo(2L);
            assertThat(stats.offreSansStagiaire()).isEqualTo(5L);
            assertThat(stats.tauxOffres()).isEqualTo(25L);
        });
        assertThat(resultat.contrats()).satisfies(stats -> {
            assertThat(stats.nombreContratASigner()).isEqualTo(2L);
            assertThat(stats.contratSigne()).isEqualTo(6L);
            assertThat(stats.nombreContratGenerer()).isEqualTo(8L);
            assertThat(stats.contratBloque()).isEqualTo(1L);
            assertThat(stats.tauxFinalisation()).isEqualTo(75L);
        });
    }

    @Test
    void retourneZeroPourLesTauxQuandTotalOffresEtTotalContratsSontZero() throws Exception {
        when(donneesEtudiantService.countEtudiantsInscritsSessionActuelle()).thenReturn(0L);
        when(donneesEtudiantService.countEtudiantSansStageSessionActuelle()).thenReturn(0L);
        when(donneesEtudiantService.countEtudiantAvecStageSessionActuelle()).thenReturn(0L);
        when(donneesEtudiantService.countEtudiantsCvEnAttenteSessionActuelle()).thenReturn(0L);

        when(donneesProfesseurService.countProfesseurInscritSessionActuelle()).thenReturn(0L);
        when(donneesProfesseurService.countProfesseurAvecEtudiantSessionActuelle()).thenReturn(0L);
        when(donneesProfesseurService.countProfesseurAvecEtudiantSessionActuelle()).thenReturn(0L);
        when(donneesProfesseurService.compterMoyenneEtudiantParProfesseur()).thenReturn(0L);

        when(donneesEmployeurService.compterEmployeurSessionActuelle()).thenReturn(0L);
        when(donneesOffreService.compterOffreActiveSessionActuelle()).thenReturn(0L);
        when(donneesOffreService.compterOffresParStatut(Statut.EN_ATTENTE)).thenReturn(0L);
        when(donneesOffreService.compterOffreSansStagiaireSessionActuelle()).thenReturn(0L);
        when(donneesOffreService.compterOffreAvecAuMoinsUnStagiaireSessionActuelle()).thenReturn(0L);
        when(donneesOffreService.getOffres()).thenReturn(0L);

        when(donneesContratService.countContratsASignerGestionnaireSessionActuelle()).thenReturn(0L);
        when(donneesContratService.countContratSignerGestionnaireSessionActuelle()).thenReturn(0L);
        when(donneesContratService.countAllSessionActuelle()).thenReturn(0L);
        when(donneesContratService.countContratBloque()).thenReturn(0L);

        MetricGestionnaireDTO resultat = gestionnaireService.obtenirMetric();

        assertThat(resultat.employeurs().tauxOffres()).isZero();
        assertThat(resultat.contrats().tauxFinalisation()).isZero();
    }

    @Test
    void doitRetournerLesContratsEnAttenteDeSignatureDuGestionnaire() throws Exception {
        ResumeContratDTO resume = mock(ResumeContratDTO.class);
        List<ResumeContratDTO> contratsAttendus = List.of(resume);

        when(donneesContratService.obtenirContratsASignerGestionnaireSessionActuelle())
                .thenReturn(contratsAttendus);

        List<ResumeContratDTO> resultat = gestionnaireService.obtenirContratEnAttenteSignature();

        assertThat(resultat)
                .isSameAs(contratsAttendus)
                .hasSize(1);
        verify(donneesContratService, times(1))
                .obtenirContratsASignerGestionnaireSessionActuelle();
        verifyNoMoreInteractions(donneesContratService);
    }

    @Test
    void doitRetournerListeVideQuandAucunContratEnAttenteDeSignature() throws Exception {
        when(donneesContratService.obtenirContratsASignerGestionnaireSessionActuelle())
                .thenReturn(List.of());

        List<ResumeContratDTO> resultat = gestionnaireService.obtenirContratEnAttenteSignature();

        assertThat(resultat).isEmpty();
        verify(donneesContratService).obtenirContratsASignerGestionnaireSessionActuelle();
    }

    @Test
    void doitRetournerLesContratsSignesParLeGestionnaire() throws Exception {
        ResumeContratDTO resume = mock(ResumeContratDTO.class);
        List<ResumeContratDTO> contratsAttendus = List.of(resume);

        when(donneesContratService.obtenirContratSignerGestionnaireSessionActuelle())
                .thenReturn(contratsAttendus);

        List<ResumeContratDTO> resultat = gestionnaireService.obtenirContratSignee();

        assertThat(resultat)
                .isSameAs(contratsAttendus)
                .hasSize(1);
        verify(donneesContratService, times(1))
                .obtenirContratSignerGestionnaireSessionActuelle();
        verifyNoMoreInteractions(donneesContratService);
    }

    @Test
    void doitRetournerListeVideQuandAucunContratSigne() throws Exception {
        when(donneesContratService.obtenirContratSignerGestionnaireSessionActuelle())
                .thenReturn(List.of());

        List<ResumeContratDTO> resultat = gestionnaireService.obtenirContratSignee();

        assertThat(resultat).isEmpty();
        verify(donneesContratService).obtenirContratSignerGestionnaireSessionActuelle();
    }
}
