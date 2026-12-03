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
import com.lacouf.rsbjwt.exception.donnees.ParametreDonneesInvalideException;
import com.lacouf.rsbjwt.exception.entrevue.EntrevueIntrouvableException;
import com.lacouf.rsbjwt.exception.fichier.FichierCorrompuException;
import com.lacouf.rsbjwt.exception.fichier.FichierIntrouvableException;
import com.lacouf.rsbjwt.exception.fichier.FichierTropVolumineuxException;
import com.lacouf.rsbjwt.exception.fichier.FichierTypeInvalideException;
import com.lacouf.rsbjwt.exception.offre.OffreIntrouvableException;
import com.lacouf.rsbjwt.exception.offre.OffreNonEnAttenteException;
import com.lacouf.rsbjwt.exception.utilisateur.EmailExistantException;
import com.lacouf.rsbjwt.exception.utilisateur.MotDePasseInvalideException;
import com.lacouf.rsbjwt.exception.utilisateur.NumeroTelephoneExistantException;
import com.lacouf.rsbjwt.exception.utilisateur.UtilisateurIntrouvableException;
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
import com.lacouf.rsbjwt.model.*;
import com.lacouf.rsbjwt.model.Enum.Departement;
import com.lacouf.rsbjwt.model.Enum.Notification.ControllerPath;
import com.lacouf.rsbjwt.model.Enum.SecteurActivite;
import com.lacouf.rsbjwt.model.Enum.Statut;
import com.lacouf.rsbjwt.model.Enum.StatutCandidature;
import com.lacouf.rsbjwt.model.Enum.StatutEtudiant;
import com.lacouf.rsbjwt.model.event.*;
import com.lacouf.rsbjwt.repository.*;
import com.lacouf.rsbjwt.utils.StockageFichierUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class GestionnaireService {
    private final PasswordEncoder passwordEncoder;
    private final OffreDeStageRepository offreDeStageRepository;
    private final UserAppRepository userAppRepository;
    private final GestionnaireRepository gestionnaireRepository;
    private final CvEtudiantRepository cvEtudiantRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final EmployeurRepository employeurRepository;
    private final EtudiantRepository etudiantRepository;
    private final CandidatureRepository candidatureRepository;
    private final Path STORAGE_OFFRE = Paths.get("uploads", "offres");
    private final ProfesseurRepository professeurRepository;
    private final ContratRepository contratRepository;
    private final EntrevueRepository entrevueRepository;
    private final SessionService sessionService;
    private final NotificationService notificationService;
    private final DonneesEtudiantService donneesEtudiantService;
    private final DonneesProfesseurService donneesProfesseurService;
    private final DonneesEmployeurService donneesEmployeurService;
    private final DonneesOffreService donneesOffreService;
    private final DonneesContratService donneesContratService;

    public GestionnaireService(PasswordEncoder passwordEncoder, OffreDeStageRepository offreDeStageRepository, UserAppRepository userAppRepository, GestionnaireRepository gestionnaireRepository, CvEtudiantRepository cvEtudiantRepository,
                               ApplicationEventPublisher applicationEventPublisher, EmployeurRepository employeurRepository, EtudiantRepository etudiantRepository,
                               CandidatureRepository candidatureRepository, ProfesseurRepository professeurRepository, ContratRepository contratRepository, EntrevueRepository entrevueRepository, SessionService sessionService, NotificationService notificationService, DonneesEtudiantService donneesEtudiantService, DonneesProfesseurService donneesProfesseurService, DonneesEmployeurService donneesEmployeurService, DonneesOffreService donneesOffreService, DonneesContratService donneesContratService){
        this.passwordEncoder = passwordEncoder;
        this.offreDeStageRepository = offreDeStageRepository;

        this.userAppRepository = userAppRepository;
        this.gestionnaireRepository = gestionnaireRepository;
        this.cvEtudiantRepository = cvEtudiantRepository;
        this.applicationEventPublisher = applicationEventPublisher;
        this.employeurRepository = employeurRepository;
        this.etudiantRepository = etudiantRepository;
        this.professeurRepository = professeurRepository;
        this.candidatureRepository = candidatureRepository;
        this.contratRepository = contratRepository;
        this.entrevueRepository = entrevueRepository;
        this.sessionService = sessionService;
        this.notificationService = notificationService;
        this.donneesEtudiantService = donneesEtudiantService;
        this.donneesProfesseurService = donneesProfesseurService;
        this.donneesEmployeurService = donneesEmployeurService;
        this.donneesOffreService = donneesOffreService;
        this.donneesContratService = donneesContratService;
    }

    @Transactional
    public GestionnaireDTO creerCompteGestionnaire(GestionnaireDTO gestionnaireDto) throws EmailExistantException, NumeroTelephoneExistantException {
        validerInscriptionGestionnaire(gestionnaireDto);
        Gestionnaire gestionnaire = Gestionnaire.builder()
                .firstName(gestionnaireDto.firstName())
                .lastName(gestionnaireDto.lastName())
                .email(gestionnaireDto.email())
                .phoneNumber(gestionnaireDto.phoneNumber())
                .password(passwordEncoder.encode(gestionnaireDto.password()))
                .build();
        return GestionnaireDTO.create(gestionnaireRepository.save(gestionnaire));
    }

    public List<SecteurEmployeurDTO> getAllSecteurs() {
        return Arrays.stream(SecteurActivite.values())
                .map(secteur -> new SecteurEmployeurDTO(
                        secteur.name(),
                        secteur.getLabel()
                ))
                .toList();
    }

    public List<DepartementDTO> getAllDepartements() {
        return Arrays.stream(Departement.values())
                .map(departement -> new DepartementDTO(
                        departement.name(),
                        departement.getLabel()
                ))
                .toList();
    }

    public List<OffreDeStageDTO> getOffresEnAttente() {
        List<OffreDeStage> offres = offreDeStageRepository.findByStatut(Statut.EN_ATTENTE);

        return sessionService.filtrerParSessionActuelle(offres, OffreDeStage::getCreatedAt)
                .stream()
                .map(OffreDeStageDTO::of)
                .toList();
    }

    public List<OffreDeStageDTO> getToutesLesOffres() {
        List<OffreDeStage> offres = offreDeStageRepository.findAll();

        return sessionService.filtrerParSessionActuelle(offres, OffreDeStage::getCreatedAt)
                .stream()
                .map(OffreDeStageDTO::of)
                .toList();
    }

    @Transactional
    public OffreDeStageDTO approuverOffre (Long id)
            throws OffreIntrouvableException, OffreNonEnAttenteException {
        OffreDeStage offre = offreDeStageRepository.findById(id)
                .orElseThrow(OffreIntrouvableException::new);

        if (offre.getStatut() != Statut.EN_ATTENTE) {
            throw new OffreNonEnAttenteException();
        }

        offre.setStatut(Statut.ACCEPTEE);
        offre.setApprovedAt(LocalDateTime.now());
        offre.setRejectionComment(null);

        OffreDeStage offreEnregistree = offreDeStageRepository.save(offre);

        applicationEventPublisher.publishEvent(
                new OffreDeStageApprouveeEvent(offreEnregistree)
        );
        applicationEventPublisher.publishEvent(new OffreStatutModifieEvent(
                offreEnregistree.getEmployeur(), Statut.ACCEPTEE, offreEnregistree));

        applicationEventPublisher.publishEvent(
                new OffreSupprimerSoNotificationGestionnaireEvent(
                        ControllerPath.GESTIONNAIRE_OFFRE_ID_DETAIL.build(String.valueOf(offre.getId()))
                )
        );

        return OffreDeStageDTO.of(offreEnregistree);
    }

    @Transactional
    public OffreDeStageDTO refuserOffre(Long id, String commentaire)
            throws OffreIntrouvableException, OffreNonEnAttenteException, CommentaireRefusObligatoireException {
        OffreDeStage offre = offreDeStageRepository.findById(id)
                .orElseThrow((OffreIntrouvableException::new));

        if (offre.getStatut() != Statut.EN_ATTENTE) {
            throw new OffreNonEnAttenteException();
        }

        if (commentaire == null || commentaire.isBlank()) {
            throw new CommentaireRefusObligatoireException();
        }

        offre.setStatut(Statut.REFUSEE);
        offre.setRejectionComment(commentaire);

        OffreDeStage offreEnregistree = offreDeStageRepository.save(offre);
        applicationEventPublisher.publishEvent(new OffreStatutModifieEvent(
                offreEnregistree.getEmployeur(), Statut.REFUSEE, offreEnregistree));

        applicationEventPublisher.publishEvent(
                new OffreSupprimerSoNotificationGestionnaireEvent(
                        ControllerPath.GESTIONNAIRE_OFFRE_ID_DETAIL.build(String.valueOf(offre.getId()))
                )
        );

        return OffreDeStageDTO.of(offreEnregistree);
    }

    public List<CvEtudiantDTO> getCurriculumVitaeEnAttente(){
        List<CvEtudiant> cvs = cvEtudiantRepository.findByStatut(Statut.EN_ATTENTE);

        return sessionService.filtrerParSessionActuelle(cvs, CvEtudiant::getUploadDate)
                .stream()
                .map(CvEtudiantDTO::of)
                .toList();
    }

    @Transactional
    public CvEtudiantDTO approuverCurriculumVitae(Long id) throws CurriculumVitaeIntrouvable, CurriculumVitaeNonEnAttente {
        CvEtudiant cvEtudiant = cvEtudiantRepository.findById(id).orElseThrow(CurriculumVitaeIntrouvable::new);
        if (cvEtudiant.getStatut() != Statut.EN_ATTENTE)
            throw new CurriculumVitaeNonEnAttente();

        cvEtudiant.setStatut(Statut.ACCEPTEE);
        cvEtudiant.setRejectionComment(null);
        CvEtudiantDTO cvEtudiantDTO = CvEtudiantDTO.of(cvEtudiantRepository.save(cvEtudiant));
        applicationEventPublisher.publishEvent(new CvStatutModifieEvent(cvEtudiant.getEtudiant(), cvEtudiant.getStatut()));
        applicationEventPublisher.publishEvent(new CvSupprimerSoNotificationGestionnaireEvent(
                ControllerPath.GESTIONNAIRE_CV_ID_DETAIL.build(String.valueOf(cvEtudiant.getId()))));
        return cvEtudiantDTO;
    }

    @Transactional
    public CvEtudiantDTO refuserCurriculumVitae(Long id, String commentaire) throws CurriculumVitaeIntrouvable, CurriculumVitaeNonEnAttente, CommentaireRefusObligatoireException {
        CvEtudiant cvEtudiant = cvEtudiantRepository.findById(id).orElseThrow(CurriculumVitaeIntrouvable::new);

        if (cvEtudiant.getStatut() != Statut.EN_ATTENTE)
            throw new CurriculumVitaeNonEnAttente();

        if (commentaire == null || commentaire.isBlank()) {
            throw new CommentaireRefusObligatoireException();
        }

        cvEtudiant.setStatut(Statut.REFUSEE);
        cvEtudiant.setRejectionComment(commentaire);
        CvEtudiantDTO cvEtudiantDTO = CvEtudiantDTO.of(cvEtudiantRepository.save(cvEtudiant));
        applicationEventPublisher.publishEvent(new CvStatutModifieEvent(cvEtudiant.getEtudiant(),cvEtudiant.getStatut()));
        applicationEventPublisher.publishEvent(new CvSupprimerSoNotificationGestionnaireEvent(
                ControllerPath.GESTIONNAIRE_CV_ID_DETAIL.build(String.valueOf(cvEtudiant.getId()))));
        return cvEtudiantDTO;
    }

    private void validerInscriptionGestionnaire(GestionnaireDTO gestionnaireDto)  throws EmailExistantException, NumeroTelephoneExistantException{
        if (userAppRepository.findUserAppByEmail(
                gestionnaireDto.email()).isPresent()) {
            throw new EmailExistantException();
        }

        if (userAppRepository.findByPhoneNumber(
                gestionnaireDto.phoneNumber()).isPresent()) {
            throw new NumeroTelephoneExistantException();
        }
    }

    public List<CvEtudiantDTO> getTousLesCvs() {
        List<CvEtudiant> cvs = cvEtudiantRepository.findAll();

        return sessionService.filtrerParSessionActuelle(cvs, CvEtudiant::getUploadDate)
                .stream()
                .map(CvEtudiantDTO::of)
                .toList();
    }

    public CvEtudiantDTO getCvParId(Long idCv) throws CurriculumVitaeIntrouvable {
        return CvEtudiantDTO.of(cvEtudiantRepository.findById(idCv).orElseThrow(CurriculumVitaeIntrouvable::new));
    }

    public Resource telechargerCvParId(Long id) throws CurriculumVitaeIntrouvable, FichierIntrouvableException {
        CvEtudiant cv = cvEtudiantRepository.findById(id)
                .orElseThrow(CurriculumVitaeIntrouvable::new);

        return StockageFichierUtils.chargerFichier(Path.of(cv.getStoragePath()));
    }

    public OffreDeStageDTO getOffreParId(Long id)
            throws OffreIntrouvableException {
        OffreDeStage offre = offreDeStageRepository.findById(id)
                .orElseThrow(OffreIntrouvableException::new);

        return OffreDeStageDTO.of(offre);
    }

    @Transactional
    public OffreDeStageDTO creerOffreCiblee(
            CreationOffreCibleeDTO creationOffreCibleeDTO,
            MultipartFile file
    ) throws FichierCorrompuException, FichierTypeInvalideException, IOException, FichierTropVolumineuxException, DateFinAffichageAvantAujourdhuiException, DateFinAffichageApresDateDebutException, DateFinAvantDateDebutException, DateAvantAujourdhuiException, UtilisateurIntrouvableException, StageDejaTrouveException {

        Employeur employeur = employeurRepository.findById(creationOffreCibleeDTO.employeurId())
                .orElseThrow(() -> new UtilisateurIntrouvableException());

        Etudiant etudiant = etudiantRepository.findById(creationOffreCibleeDTO.etudiantId())
                .orElseThrow(() -> new UtilisateurIntrouvableException());

        if (etudiant.getCandidatureStage() != null || etudiant.getStatut() == StatutEtudiant.STAGE_TROUVE) {
            throw new StageDejaTrouveException();
        }

        validerDates(creationOffreCibleeDTO);

        if (file == null || file.isEmpty()) {
            throw new FichierCorrompuException();
        }

        Path path = StockageFichierUtils.sauvegarderPdf(file, STORAGE_OFFRE);
        String storagePath = path.toString();
        String fileName = file.getOriginalFilename();

        OffreCiblee offre = OffreCiblee.builder()
                .title(creationOffreCibleeDTO.title())
                .description(creationOffreCibleeDTO.description())
                .salary(creationOffreCibleeDTO.salary())
                .domain(creationOffreCibleeDTO.domain())
                .startDate(creationOffreCibleeDTO.startDate())
                .endDate(creationOffreCibleeDTO.endDate())
                .displayEndDate(creationOffreCibleeDTO.displayEndDate())
                .statut(Statut.EN_ATTENTE)
                .fileName(fileName)
                .storagePath(storagePath)
                .employeur(employeur)
                .etudiant(etudiant)
                .build();

        OffreCiblee saved = offreDeStageRepository.save(offre);

        applicationEventPublisher.publishEvent(new NouvelleOffreTeleverseeEvent(saved));

        return OffreDeStageDTO.of(saved);
    }

    private void validerDates(CreationOffreCibleeDTO creationOffreCibleeDTO)
            throws DateFinAvantDateDebutException, DateFinAffichageAvantAujourdhuiException,
            DateFinAffichageApresDateDebutException, DateAvantAujourdhuiException {

        if (creationOffreCibleeDTO.startDate().isBefore(LocalDate.now())) {
            throw new DateAvantAujourdhuiException();
        }

        if (!creationOffreCibleeDTO.endDate().isAfter(creationOffreCibleeDTO.startDate())) {
            throw new DateFinAvantDateDebutException();
        }

        if (creationOffreCibleeDTO.displayEndDate().isBefore(LocalDate.now())) {
            throw new DateFinAffichageAvantAujourdhuiException();
        }

        if (creationOffreCibleeDTO.displayEndDate().isAfter(creationOffreCibleeDTO.startDate())) {
            throw new DateFinAffichageApresDateDebutException();
        }
    }

    public List<EtudiantDTO> getAllEtudiants() {
        List<Etudiant> tousLesEtudiants = etudiantRepository.findAll();
        List<Etudiant> etudiantsInscrits = sessionService.filtrerUtilisateursParSessionActuelle(tousLesEtudiants);

        return etudiantsInscrits.stream()
                .map(EtudiantDTO::of)
                .toList();
    }

    public List<EmployeurDTO> getAllEmployeurs() {
        return employeurRepository.findAll()
                .stream()
                .map(EmployeurDTO::of)
                .toList();
    }


    public List<ProfesseurDTO> getAllProfesseurs() {
        List<Professeur> professeurs = professeurRepository.findAll();

        SessionDTO sessionDTO = sessionService.getSessionActuelle();
        List<Professeur> professeursFiltre = sessionService.filtrerUtilisateursParSession(professeurs,sessionDTO.saison(),sessionDTO.annee());
        return professeursFiltre.stream().map(ProfesseurDTO::of).toList();
    }

    @Transactional
    public List<EtudiantDTO> assignerProfesseur(Long professeurId, AssignationProfesseurDTO dto) throws UtilisateurIntrouvableException {
        Professeur professeur = professeurRepository.findById(professeurId)
                .orElseThrow(UtilisateurIntrouvableException::new);

        List<Etudiant> etudiants = etudiantRepository.findAllById(dto.etudiantIds());
        if (etudiants.size() != dto.etudiantIds().stream().distinct().count()) {
            throw new UtilisateurIntrouvableException();
        }

        etudiants.forEach(etudiant -> {
            etudiant.setProfesseur(professeur);
            etudiant.setProfessorAssignedAt(LocalDateTime.now());
        });
        List<Etudiant> etudiantsEnregistres = etudiantRepository.saveAll(etudiants);

        applicationEventPublisher.publishEvent(
                new ProfesseurAssigneEvent(professeur, etudiantsEnregistres)
        );

        return etudiantsEnregistres.stream()
                .map(EtudiantDTO::of)
                .toList();
    }

    @Transactional
    public ContratDTO creerContrat(Long candidatureId) throws CandidatureIntrouvableException, StatutCandidatureInvalideException, UtilisateurIntrouvableException, ContratExistantException {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        Gestionnaire gestionnaire = userAppRepository.findUserAppByEmail(email)
                .filter(Gestionnaire.class::isInstance)
                .map(Gestionnaire.class::cast)
                .orElseThrow(UtilisateurIntrouvableException::new);

        Candidature candidature = candidatureRepository.findById(candidatureId)
                .orElseThrow(CandidatureIntrouvableException::new);

        if (contratRepository.existsByCandidatureId(candidatureId)) {
            throw new ContratExistantException();
        }

        Contrat contrat;

        if (candidature.getStatut() == StatutCandidature.STAGE_TROUVE
                && candidature.getEtudiant() != null
                && candidature.getEtudiant().getCandidatureStage() != null
                && candidatureId.equals(candidature.getEtudiant().getCandidatureStage().getId())) {
            contrat = Contrat.builder()
                    .candidature(candidature)
                    .gestionnaire(gestionnaire)
                    .build();

            candidature.setStatut(StatutCandidature.CONTRAT_CREE);
        }else{
            throw new StatutCandidatureInvalideException();
        }

        Contrat contratEnregistre = contratRepository.save(contrat);

        applicationEventPublisher.publishEvent(
                new NouveauContratCreeEvent(contratEnregistre)
        );

        return ContratDTO.of(contratEnregistre);
    }

    public List<CandidatureDTO> getCandidaturesByStatus(String status) throws StatutCandidatureInvalideException {
        List<Candidature> candidatures = candidatureRepository.findByStatut(normaliserStatus(status));

        return sessionService.filtrerParSessionActuelle(
                        candidatures,
                        candidature -> candidature.getOffreDeStage().getCreatedAt()
                ).stream()
                .map(CandidatureDTO::of)
                .toList();
    }

    private StatutCandidature normaliserStatus(String status) throws StatutCandidatureInvalideException {
        try {
            return StatutCandidature.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new StatutCandidatureInvalideException();
        }
    }

    public ContratDTO getContratParCandidatureId(Long candidatureId) throws ContratIntrouvableException {
        Contrat contrat = contratRepository.findByCandidatureId(candidatureId)
                .orElseThrow(() -> new ContratIntrouvableException());
        return ContratDTO.of(contrat);
    }

    public EntrevueDTO getEntrevueParCandidatureId(Long candidatureId) throws EntrevueIntrouvableException {
        Entrevue entrevue = entrevueRepository.findByCandidatureId(candidatureId)
                .orElseThrow(() -> new EntrevueIntrouvableException());
        return EntrevueDTO.of(entrevue);
    }

    @Transactional
    public ContratDTO signerContrat(Long contratId, String motDePasse) throws ContratIntrouvableException, UtilisateurIntrouvableException, MotDePasseInvalideException {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();


        Gestionnaire gestionnaire = userAppRepository.findUserAppByEmail(email)
                .filter(Gestionnaire.class::isInstance)
                .map(Gestionnaire.class::cast)
                .orElseThrow(UtilisateurIntrouvableException::new);

        if (!passwordEncoder.matches(motDePasse, gestionnaire.getPassword())) {
            throw new MotDePasseInvalideException();
        }

        Contrat contrat = contratRepository.findById(contratId)
                .orElseThrow(ContratIntrouvableException::new);

        contrat.setDateSignatureGestionnaire(LocalDateTime.now());

        Contrat saved = contratRepository.save(contrat);
        applicationEventPublisher.publishEvent(new ContratSigneEvent(saved));

        return ContratDTO.of(saved);
    }

    @Transactional
    public int rappelerSignatureContrat(Long contratId) throws ContratIntrouvableException, UtilisateurIntrouvableException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        userAppRepository.findUserAppByEmail(email)
                .filter(Gestionnaire.class::isInstance)
                .orElseThrow(UtilisateurIntrouvableException::new);
        Contrat contrat = contratRepository.findById(contratId).orElseThrow(ContratIntrouvableException::new);
        int rappels = (contrat.getDateSignatureEtudiant() == null ? 1 : 0)
                + (contrat.getDateSignatureEmployeur() == null ? 1 : 0);
        if (contrat.getDateSignatureGestionnaire() == null && rappels > 0) {
            notificationService.rappelerSignatureContrat(contrat);
            return rappels;
        }
        return 0;
    }

    public MetricGestionnaireDTO obtenirMetric() throws ParametreDonneesInvalideException {
        return MetricGestionnaireDTO.builder()
                .etudiants(getMetricEtudiant())
                .professeurs(getMetricProfesseur())
                .employeurs(getMetricEmployeur())
                .contrats(getMetricContrat())
                .build();
    }

    public List<ResumeContratDTO> obtenirContratEnAttenteSignature(){
        return donneesContratService.obtenirContratsASignerGestionnaireSessionActuelle();
    }

    public List<ResumeContratDTO> obtenirContratSignee(){
        return donneesContratService.obtenirContratSignerGestionnaireSessionActuelle();
    }

    private MetricGestionnaireDTO.EtudiantsStats getMetricEtudiant() {
        Long etudiantInscrit = donneesEtudiantService.countEtudiantsInscritsSessionActuelle();
        Long etudiantSansStage = donneesEtudiantService.countEtudiantSansStageSessionActuelle();
        Long etudiantAvecStage = donneesEtudiantService.countEtudiantAvecStageSessionActuelle();
        Long etudiantCvNonValide = donneesEtudiantService.countEtudiantsCvEnAttenteSessionActuelle();
        Long tauxDePlacement = etudiantInscrit == 0 ? 0L : Math.round((etudiantAvecStage * 100.0) / etudiantInscrit);

        return MetricGestionnaireDTO.EtudiantsStats.builder()
                .etudiantInscrits(etudiantInscrit)
                .aucunStageTrouve(etudiantSansStage)
                .stageTrouve(etudiantAvecStage)
                .cvVerification(etudiantCvNonValide)
                .tauxPlacement(tauxDePlacement)
                .build();
    }

    private MetricGestionnaireDTO.ProfesseursStats getMetricProfesseur(){
        Long professeurInscrit = donneesProfesseurService.countProfesseurInscritSessionActuelle();
        Long professeurAvecEleve = donneesProfesseurService.countProfesseurAvecEtudiantSessionActuelle();
        Long professeurSansEleve = donneesProfesseurService.countProfesseurSansEtudiantSessionActuelle();
        Long moyenneEleveParProf = donneesProfesseurService.compterMoyenneEtudiantParProfesseur();

        return MetricGestionnaireDTO.ProfesseursStats.builder()
                .professeurInscrit(professeurInscrit)
                .professeurEleve(professeurAvecEleve)
                .professeurSansEleve(professeurSansEleve)
                .moyenneEleve(moyenneEleveParProf)
                .build();
    }

    private MetricGestionnaireDTO.EmployeursStats getMetricEmployeur() throws ParametreDonneesInvalideException {
        Long employeurInscrit = donneesEmployeurService.compterEmployeurSessionActuelle();
        Long offreActives = donneesOffreService.compterOffreActiveSessionActuelle();
        Long offreAVerifier = donneesOffreService.compterOffresParStatut(Statut.EN_ATTENTE);
        Long offreSansStagiaire = donneesOffreService.compterOffreSansStagiaireSessionActuelle();
        Long offreAvecStagiaire = donneesOffreService.compterOffreAvecAuMoinsUnStagiaireSessionActuelle();
        Long totalOffres = donneesOffreService.getOffres();
        Long tauxOffres = totalOffres == 0
                ? 0L
                : Math.round((offreAvecStagiaire * 100.0) / totalOffres);

        return MetricGestionnaireDTO.EmployeursStats.builder()
                .employeursInscrits(employeurInscrit)
                .offresActives(offreActives)
                .offreVerification(offreAVerifier)
                .offreSansStagiaire(offreSansStagiaire)
                .tauxOffres(tauxOffres)
                .build();
    }

    private MetricGestionnaireDTO.ContratsStats getMetricContrat(){
        Long nombreContratASginer = donneesContratService.countContratsASignerGestionnaireSessionActuelle();
        Long contratSigne = donneesContratService.countContratSignerGestionnaireSessionActuelle();
        Long nombreContratGenerer = donneesContratService.countAllSessionActuelle();
        Long contratBloque = donneesContratService.countContratBloque();
        Long tauxFinalaisation = nombreContratGenerer == 0 ? 0L : Math.round((contratSigne * 100.0)/nombreContratGenerer);

        return MetricGestionnaireDTO.ContratsStats.builder()
                .nombreContratASigner(nombreContratASginer)
                .contratSigne(contratSigne)
                .nombreContratGenerer(nombreContratGenerer)
                .contratBloque(contratBloque)
                .tauxFinalisation(tauxFinalaisation)
                .build();
    }
}
