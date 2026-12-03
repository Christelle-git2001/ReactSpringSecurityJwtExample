package com.lacouf.rsbjwt.config;

import com.lacouf.rsbjwt.model.Evaluation.*;
import com.lacouf.rsbjwt.service.dto.cv.CvEtudiantDTO;
import com.lacouf.rsbjwt.service.dto.entrevue.CreationEntrevueDTO;
import com.lacouf.rsbjwt.service.dto.evaluation_stagiaire.EvaluationStagiaireDTO;
import com.lacouf.rsbjwt.service.dto.offre.CreationOffreDeStageDTO;
import com.lacouf.rsbjwt.service.dto.offre.OffreDeStageDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.*;
import com.lacouf.rsbjwt.exception.dates.DateFinAffichageApresDateDebutException;
import com.lacouf.rsbjwt.exception.utilisateur.EmployeurIntrouvable;
import com.lacouf.rsbjwt.model.*;
import com.lacouf.rsbjwt.model.Enum.*;
import com.lacouf.rsbjwt.repository.*;
import com.lacouf.rsbjwt.service.*;
import com.lacouf.rsbjwt.utils.StockageFichierUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
@Order(2)
@Slf4j
public class CurrentSessionDataInitializer implements CommandLineRunner {

    private final GestionnaireRepository gestionnaireRepository;
    private final EtudiantRepository etudiantRepository;
    private final Environment environment;
    private final EtudiantService etudiantService;
    private final OffreDeStageRepository offreDeStageRepository;
    private final EmployeurRepository employeurRepository;
    private final EmployeurService employeurService;
    private final GestionnaireService gestionnaireService;
    private final CvEtudiantRepository cvEtudiantRepository;
    private final ProfesseurService professeurService;
    private final CandidatureRepository candidatureRepository;
    private final ContratRepository contratRepository;
    private final EntrevueRepository entrevueRepository;
    private final PDFService pdfService;
    private final InscriptionRepository inscriptionRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProfesseurRepository professeurRepository;
    private final EvaluationStagiaireRepository evaluationStagiaireRepository;

    public CurrentSessionDataInitializer(
            GestionnaireRepository gestionnaireRepository,
            EtudiantRepository etudiantRepository,
            Environment environment,
            EtudiantService etudiantService,
            OffreDeStageRepository offreDeStageRepository,
            EmployeurRepository employeurRepository,
            EmployeurService employeurService,
            GestionnaireService gestionnaireService,
            CvEtudiantRepository cvEtudiantRepository,
            ProfesseurService professeurService,
            CandidatureRepository candidatureRepository,
            ContratRepository contratRepository,
            EntrevueRepository entrevueRepository,
            PDFService pdfService,
            InscriptionRepository inscriptionRepository,
            PasswordEncoder passwordEncoder,
            ProfesseurRepository professeurRepository, EvaluationStagiaireRepository evaluationStagiaireRepository) {
        this.gestionnaireRepository = gestionnaireRepository;
        this.etudiantRepository = etudiantRepository;
        this.environment = environment;
        this.etudiantService = etudiantService;
        this.offreDeStageRepository = offreDeStageRepository;
        this.employeurRepository = employeurRepository;
        this.employeurService = employeurService;
        this.gestionnaireService = gestionnaireService;
        this.cvEtudiantRepository = cvEtudiantRepository;
        this.professeurService = professeurService;
        this.candidatureRepository = candidatureRepository;
        this.contratRepository = contratRepository;
        this.entrevueRepository = entrevueRepository;
        this.pdfService = pdfService;
        this.inscriptionRepository = inscriptionRepository;
        this.passwordEncoder = passwordEncoder;
        this.professeurRepository = professeurRepository;
        this.evaluationStagiaireRepository = evaluationStagiaireRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (Arrays.asList(environment.getActiveProfiles()).contains("test")) {
            return;
        }

        String emailAdrien = "Adrien@gmail.com";
        String emailCloud = "Cloud.Strife@gmail.com";
        String emailNicolas = "Nicolas.Sarkozy@gmail.com";
        String employeurEmail = "Roger.Malinois@hotmail.com";

        if (gestionnaireRepository.findAll().isEmpty()) {
            try {
                GestionnaireDTO gestionnaireDto = new GestionnaireDTO(-8, "Pascal", "Belmont", "Pascal.Belmont@hotmail.com", "565-985-5858", "password", LocalDateTime.now());
                gestionnaireService.creerCompteGestionnaire(gestionnaireDto);
            } catch (Exception ignored) {}
        }

        // --- SCÉNARIO DE RÉINSCRIPTION POUR JULIE ---
        // 1. S'assurer que Julie existe et possède son inscription de session passée (Hiver 2026)
        if (etudiantRepository.findByMatricule("5555555").isEmpty()) {
            Etudiant julie = Etudiant.builder()
                    .firstName("Julie")
                    .lastName("Reinscrite")
                    .phoneNumber("450-444-4444")
                    .email("julie.reinscrite@gmail.com")
                    .matricule("5555555")
                    .department(Departement.INFORMATIQUE)
                    .password(passwordEncoder.encode("password"))
                    .build();
            etudiantRepository.save(julie);
        }
        ajouterInscriptionSecurisee("5555555", Saison.HIVER, 2026);

        // 2. Déclencher la réinscription pour la session courante (Automne 2026)
        try {
            etudiantService.reinscrireEtudiant("julie.reinscrite@gmail.com");
            log.info("Réinscription de Julie effectuée avec succès");
        } catch (Exception e) {
            log.warn("Erreur lors de la réinscription de Julie", e);
        }
        // ---------------------------------------------

        // Adrien (Inscrit Automne 2026)
        if (etudiantRepository.findByMatricule("1111111").isEmpty()) {
            try {
                InscriptionEtudiantDTO etudiantDTO2 = new InscriptionEtudiantDTO("Adrien", "Agreste", "450-716-1216", emailAdrien, "1111111", Departement.INFORMATIQUE.name(), "password", "password");
                etudiantService.creerCompteEtudiant(etudiantDTO2);
            } catch (Exception ignored) {}
        }
        Etudiant etudiantAdrienObj = etudiantRepository.findByMatricule("1111111").orElseThrow();
        ajouterInscriptionSecurisee("1111111", Saison.AUTOMNE, 2026);

        // Marc (Inscrit Automne 2026)
        if (etudiantRepository.findByMatricule("9999999").isEmpty()) {
            try {
                InscriptionEtudiantDTO etudiantBadCvDTO = new InscriptionEtudiantDTO(
                        "Marc", "Disparu", "450-999-8888", "Marc.Disparu@hotmail.com",
                        "9999999", Departement.TRAVAIL_SOCIAL.name(), "password", "password"
                );
                etudiantService.creerCompteEtudiant(etudiantBadCvDTO);
            } catch (Exception ignored) {}
        }
        Etudiant etudiantBadCv = etudiantRepository.findByMatricule("9999999").orElseThrow();
        ajouterInscriptionSecurisee("9999999", Saison.AUTOMNE, 2026);

        // Christelle (Inscrite Automne 2026)
        if (etudiantRepository.findByMatricule("6565688").isEmpty()) {
            try {
                InscriptionEtudiantDTO etudiantNotifCvDTO = new InscriptionEtudiantDTO("Christelle", "Nouga", "450-716-1288", "chrisNouga@gmail.com", "6565688", Departement.INFORMATIQUE.name(), "password", "password");
                etudiantService.creerCompteEtudiant(etudiantNotifCvDTO);
            } catch (Exception ignored) {}
        }
        ajouterInscriptionSecurisee("6565688", Saison.AUTOMNE, 2026);

        if (employeurRepository.findByEmail(employeurEmail).isEmpty()) {
            try {
                InscriptionEmployeurDTO employeurDTO = new InscriptionEmployeurDTO("Roger", "Malinois", "450-874-6586", employeurEmail, "Laval", "Malinois inc", SecteurActivite.INFORMATIQUE, "password", "password");
                employeurService.creeCompteEmployeur(employeurDTO);
            } catch (Exception ignored) {}
        }

        try {
            InscriptionProfesseurDTO inscriptionProfesseurDTO = new InscriptionProfesseurDTO("Toru", "Shirazu", "Toru.Shirazu@claurendeau.qc.ca", "password", "password", "9325645", "698-585-6666", Departement.INFORMATIQUE.name());
            professeurService.creerCompteProfesseur(inscriptionProfesseurDTO);
        } catch (Exception ignored) {}

        try {
            InscriptionProfesseurDTO inscriptionProfesseurDTO2 = new InscriptionProfesseurDTO("Evie", "Frye", "Evie.Frye@claurendeau.qc.ca", "password", "password", "5486598", "698-585-6266", Departement.TRAVAIL_SOCIAL.name());
            professeurService.creerCompteProfesseur(inscriptionProfesseurDTO2);
        } catch (Exception ignored) {}

        CreationOffreDeStageDTO dto1 = new CreationOffreDeStageDTO(
                "Développeur Web Junior",
                "Développement front-end et back-end, revue de code, CI/CD.",
                22.50,
                Departement.INFORMATIQUE,
                LocalDate.now().plusDays(10),
                LocalDate.now().plusMonths(3),
                LocalDate.now().plusDays(7));

        CreationOffreDeStageDTO dto2 = new CreationOffreDeStageDTO(
                "Technicien Support Informatique",
                "Support aux utilisateurs, diagnostic matériel, installation de logiciels.",
                20.00,
                Departement.INFORMATIQUE,
                LocalDate.now().plusDays(5),
                LocalDate.now().plusMonths(2),
                LocalDate.now().plusDays(3));

        Employeur employeur = employeurRepository.findByEmail(employeurEmail).orElseThrow(EmployeurIntrouvable::new);

        // Sébastien (Inscrit Automne 2026)
        if (etudiantRepository.findByMatricule("6565656").isEmpty()) {
            try {
                InscriptionEtudiantDTO etudiantDTO = new InscriptionEtudiantDTO("Sebastien", "Castonguay", "450-716-1217", "Sebastien.Castonguay@hotmail.com", "6565656", Departement.INFORMATIQUE.name(), "password", "password");
                etudiantService.creerCompteEtudiant(etudiantDTO);
            } catch (Exception ignored) {}
        }
        ajouterInscriptionSecurisee("6565656", Saison.AUTOMNE, 2026);

        Etudiant etudiantSebastien = etudiantRepository.findByMatricule("6565656").orElseThrow();
        if (cvEtudiantRepository.findByEtudiant(etudiantSebastien)
                .map(cv -> cv.getStatut() != Statut.ACCEPTEE).orElse(true)) {
            MultipartFile cvSebastien = new MockMultipartFile("file", "cv_sebastien.pdf", "application/pdf",
                    pdfService.createCvPdf(etudiantSebastien).getInputStream());
            CvEtudiantDTO cv = etudiantService.televerserCv(cvSebastien, etudiantSebastien.getEmail());
            gestionnaireService.approuverCurriculumVitae(cv.id());
        }

        OffreDeStageDTO offreJava = creerEtApprouverOffre(new CreationOffreDeStageDTO(
                "Développeur Java Junior",
                "Développement d'API REST avec Java et Spring Boot, accès aux données et tests unitaires.",
                23.00,
                Departement.INFORMATIQUE,
                LocalDate.now().plusDays(14),
                LocalDate.now().plusMonths(3),
                LocalDate.now().plusDays(10)), employeur);

        OffreDeStageDTO offreQualite = creerEtApprouverOffre(new CreationOffreDeStageDTO(
                "Stagiaire Assurance Qualité Logicielle",
                "Préparation de scénarios de test, validation des fonctionnalités et suivi des anomalies.",
                21.00,
                Departement.INFORMATIQUE,
                LocalDate.now().plusDays(21),
                LocalDate.now().plusMonths(4),
                LocalDate.now().plusDays(14)), employeur);

        OffreDeStageDTO offreBasesDeDonnees = creerEtApprouverOffre(new CreationOffreDeStageDTO(
                "Développeur de bases de données",
                "Conception de schémas relationnels, développement SQL, optimisation des requêtes et migrations de données.",
                23.50,
                Departement.INFORMATIQUE,
                LocalDate.now().plusDays(28),
                LocalDate.now().plusMonths(4),
                LocalDate.now().plusDays(21)), employeur);

        preparerCandidatureSebastien(etudiantSebastien, offreJava, StatutCandidature.ENTREVUE_PLANIFIEE,
                StatutEntrevue.A_CONFIRMER, LocalDate.now().plusDays(2).atTime(10, 0));
        preparerCandidatureSebastien(etudiantSebastien, offreQualite, StatutCandidature.ENTREVUE_PLANIFIEE,
                StatutEntrevue.CONFIRMEE, LocalDate.now().plusDays(3).atTime(14, 0));
        preparerCandidatureSebastien(etudiantSebastien, offreBasesDeDonnees, StatutCandidature.ACCEPTEE,
                StatutEntrevue.TERMINEE, LocalDate.now().minusDays(1).atTime(11, 0));
        etudiantService.actualiserStatutEtudiant(etudiantSebastien);

        MultipartFile realCvAdrien = new MockMultipartFile("file", "cv.pdf", "application/pdf", pdfService.createCvPdf(etudiantAdrienObj).getInputStream());

        OffreDeStageDTO devWebJr = trouverOffreExistante(dto1.title(), employeur);
        if (devWebJr == null) {
            MultipartFile realOffre1 = new MockMultipartFile("file", "offre.pdf", "application/pdf",
                    pdfService.createOffreDeStagePdf(dto1, employeur).getInputStream());
            try {
                devWebJr = employeurService.creerOffre(dto1, realOffre1, employeurEmail);
            } catch (DateFinAffichageApresDateDebutException e) {
                log.warn("Date de fin d'affichage invalide", e);
            }
        }

        OffreDeStageDTO techSuppInfo = trouverOffreExistante(dto2.title(), employeur);
        if (techSuppInfo == null) {
            MultipartFile realOffre2 = new MockMultipartFile("file", "offre.pdf", "application/pdf",
                    pdfService.createOffreDeStagePdf(dto2, employeur).getInputStream());
            try {
                techSuppInfo = employeurService.creerOffre(dto2, realOffre2, employeurEmail);
            } catch (DateFinAffichageApresDateDebutException e) {
                log.warn("Date de fin d'affichage invalide", e);
            }
        }

        // Offre en attente d'approbation (pour la démo : le gestionnaire doit la valider)
        CreationOffreDeStageDTO dto3 = new CreationOffreDeStageDTO(
                "Analyste en cybersécurité",
                "Surveillance des systèmes, analyse des vulnérabilités et participation à la mise en place de bonnes pratiques de sécurité.",
                24.00,
                Departement.INFORMATIQUE,
                LocalDate.now().plusDays(20),
                LocalDate.now().plusMonths(4),
                LocalDate.now().plusDays(14));

        if (trouverOffreExistante(dto3.title(), employeur) == null) {
            try {
                MultipartFile realOffre3 = new MockMultipartFile("file", "offre.pdf", "application/pdf",
                        pdfService.createOffreDeStagePdf(dto3, employeur).getInputStream());
                employeurService.creerOffre(dto3, realOffre3, employeurEmail);
                // Pas d'appel à approuverOffre : elle reste « En attente d'approbation »
            } catch (Exception e) {
                log.warn("Offre en attente non créée", e);
            }
        }

        // CV de Marc (en attente de validation)
        if (cvEtudiantRepository.findByEtudiant(etudiantBadCv).isEmpty()) {
            CvEtudiant cvEtudiant = new CvEtudiant("CV_Marc_Disparu", "application/pdf", 1024L, "none", LocalDateTime.now(), etudiantBadCv);
            cvEtudiantRepository.save(cvEtudiant);
        }

        try {
            CvEtudiantDTO cvAdrien = etudiantService.televerserCv(realCvAdrien, emailAdrien);
            gestionnaireService.approuverCurriculumVitae(cvAdrien.id());
        } catch (Exception ignored) {}

        if (devWebJr != null) {
            try { gestionnaireService.approuverOffre(devWebJr.id()); } catch (Exception ignored) {}
            try { etudiantService.postuler(devWebJr.id(), emailAdrien); } catch (Exception ignored) {}
        }
        if (techSuppInfo != null) {
            try { gestionnaireService.approuverOffre(techSuppInfo.id()); } catch (Exception ignored) {}
            try { etudiantService.postuler(techSuppInfo.id(), emailAdrien); } catch (Exception ignored) {}
        }

        // Cloud Strife (Inscrit Automne 2026)
        if (etudiantRepository.findByMatricule("5842653").isEmpty()) {
            try {
                InscriptionEtudiantDTO etudiantCloudDTO = new InscriptionEtudiantDTO(
                        "Cloud", "Strife", "450-555-1025", emailCloud, "5842653",
                        Departement.INFORMATIQUE.name(), "password", "password"
                );
                etudiantService.creerCompteEtudiant(etudiantCloudDTO);
            } catch (Exception ignored) {}
        }
        Etudiant etudiantCloudObj = etudiantRepository.findByMatricule("5842653").orElseThrow();
        ajouterInscriptionSecurisee("5842653", Saison.AUTOMNE, 2026);

        try {
            MultipartFile realCvCloud = new MockMultipartFile("file", "cv.pdf", "application/pdf", pdfService.createCvPdf(etudiantCloudObj).getInputStream());
            CvEtudiantDTO cvCloud = etudiantService.televerserCv(realCvCloud, emailCloud);
            gestionnaireService.approuverCurriculumVitae(cvCloud.id());
        } catch (Exception ignored) {}

        OffreDeStageDTO finalTechSuppInfo = techSuppInfo;

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(employeurEmail, "password", Collections.emptyList())
        );

        String titleOffreCloud = "Gestionnaire de Projet";

        etudiantCloudObj.setProfesseur(professeurRepository.findByMatricule("9325645").orElseThrow());
        etudiantCloudObj.setProfessorAssignedAt(LocalDateTime.now());
        etudiantRepository.save(etudiantCloudObj);
        SecurityContextHolder.clearContext();

        preparerCandidaturePourEvaluation(etudiantCloudObj, employeur, titleOffreCloud);

        Candidature candidatureCloud = candidatureRepository.findByEtudiant(etudiantCloudObj).getFirst();


        if (candidatureCloud.getOffreDeStage().getTitle().equals(titleOffreCloud)){
            EvaluationStagiaire evaluationStagiaireCloudStrife = preparationFausseEvaluation(candidatureCloud);

            employeurService.evaluerStagiaire(EvaluationStagiaireDTO.toDto(evaluationStagiaireCloudStrife));
        }


        Candidature candidatureAdrien = candidatureRepository.findAll().stream()
                .filter(c -> c.getEtudiant().getEmail().equals(emailAdrien) && finalTechSuppInfo != null && c.getOffreDeStage().getTitle().equals(finalTechSuppInfo.title()))
                .findAny()
                .orElse(null);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(employeurEmail, "password", Collections.emptyList())
        );

        if (candidatureAdrien != null) {
            try { employeurService.retenirCandidaturePourEntrevue(candidatureAdrien.getId()); } catch (Exception ignored) {}
        }

        if (candidatureAdrien != null && entrevueRepository.findByCandidatureId(candidatureAdrien.getId()).isEmpty()) {
            try {
                CreationEntrevueDTO entDTOAdrien = new CreationEntrevueDTO(
                        candidatureAdrien.getId(),
                        FormatEntrevue.EN_LIGNE,
                        LocalDateTime.now().plusDays(3),
                        60
                );
                employeurService.creerConvocation(entDTOAdrien);
            } catch (Exception ignored) {}
        }

        SecurityContextHolder.clearContext();

        // Nicolas (Inscrit Automne 2026) : stage trouvé, contrat signé, professeur assigné
        if (etudiantRepository.findByMatricule("2222222").isEmpty()) {
            try {
                InscriptionEtudiantDTO etudiantSarkozyDTO = new InscriptionEtudiantDTO(
                        "Nicolas", "Sarkozy", "450-555-5555", emailNicolas, "2222222",
                        Departement.INFORMATIQUE.name(), "password", "password"
                );
                etudiantService.creerCompteEtudiant(etudiantSarkozyDTO);
            } catch (Exception ignored) {}
        }
        Etudiant etudiantSarkoObj = etudiantRepository.findByMatricule("2222222").orElseThrow();
        ajouterInscriptionSecurisee("2222222", Saison.AUTOMNE, 2026);

        try {
            MultipartFile realCvSarko = new MockMultipartFile("file", "cv.pdf", "application/pdf", pdfService.createCvPdf(etudiantSarkoObj).getInputStream());
            CvEtudiantDTO cvNicolas = etudiantService.televerserCv(realCvSarko, emailNicolas);
            gestionnaireService.approuverCurriculumVitae(cvNicolas.id());
        } catch (Exception ignored) {}

        if (devWebJr != null) {
            try { etudiantService.postuler(devWebJr.id(), emailNicolas); } catch (Exception ignored) {}
        }

        Candidature candidatureSarko = candidatureRepository.findAll().stream()
                .filter(c -> c.getEtudiant().getEmail().equals(emailNicolas))
                .findFirst()
                .orElse(null);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(employeurEmail, "password", Collections.emptyList())
        );

        if (candidatureSarko != null) {
            try { employeurService.retenirCandidaturePourEntrevue(candidatureSarko.getId()); } catch (Exception ignored) {}
            if (entrevueRepository.findByCandidatureId(candidatureSarko.getId()).isEmpty()) {
                try {
                    CreationEntrevueDTO entDTO = new CreationEntrevueDTO(
                            candidatureSarko.getId(),
                            FormatEntrevue.EN_LIGNE,
                            LocalDateTime.now().plusDays(3),
                            60
                    );
                    employeurService.creerConvocation(entDTO);
                } catch (Exception ignored) {}
            }
        }

        try {
            gestionnaireService.assignerProfesseur(
                    professeurRepository.findByMatricule("9325645").orElseThrow().getId(),
                    new AssignationProfesseurDTO(List.of(etudiantSarkoObj.getId())));
        } catch (Exception e) {
            log.warn("Assignation du professeur à Nicolas impossible", e);
        }

        SecurityContextHolder.clearContext();

        if (candidatureSarko != null) {
            try { preparerStageTrouve(candidatureSarko.getId()); } catch (Exception ignored) {}
        }
        preparerCandidaturePourEvaluation(etudiantSarkoObj, employeur, null);

        // Juzo (Inscrit Automne 2026)
        String emailJuzoSuzuya = "Juzo.Suzuya@gmail.com";
        if (etudiantRepository.findByMatricule("3333333").isEmpty()) {
            try {
                InscriptionEtudiantDTO etudiantJuzoDTO = new InscriptionEtudiantDTO(
                        "Juzo", "Suzuya", "450-555-5585", emailJuzoSuzuya, "3333333",
                        Departement.INFORMATIQUE.name(), "password", "password"
                );
                etudiantService.creerCompteEtudiant(etudiantJuzoDTO);
            } catch (Exception ignored) {}
        }
        ajouterInscriptionSecurisee("3333333", Saison.AUTOMNE, 2026);
        Etudiant etudiantJuzoObj = etudiantRepository.findByMatricule("3333333").orElseThrow();

        try {
            MultipartFile realCvJuzo = new MockMultipartFile("file", "cv.pdf", "application/pdf", pdfService.createCvPdf(etudiantJuzoObj).getInputStream());
            CvEtudiantDTO juzoSuzuyaCvDTO = etudiantService.televerserCv(realCvJuzo, emailJuzoSuzuya);
            gestionnaireService.approuverCurriculumVitae(juzoSuzuyaCvDTO.id());
        } catch (Exception ignored) {}

        if (techSuppInfo != null) {
            try { etudiantService.postuler(techSuppInfo.id(), emailJuzoSuzuya); } catch (Exception ignored) {}
        }

        Candidature candidatureJuzo = candidatureRepository.findAll().stream()
                .filter(c -> c.getEtudiant().getEmail().equals(emailJuzoSuzuya))
                .filter(c -> finalTechSuppInfo != null && c.getOffreDeStage().getId().equals(finalTechSuppInfo.id()))
                .findFirst()
                .orElse(null);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(employeurEmail, "password", Collections.emptyList())
        );

        if (candidatureJuzo != null) {
            try { employeurService.retenirCandidaturePourEntrevue(candidatureJuzo.getId()); } catch (Exception ignored) {}
            if (entrevueRepository.findByCandidatureId(candidatureJuzo.getId()).isEmpty()) {
                try {
                    CreationEntrevueDTO entDTOJuzo = new CreationEntrevueDTO(
                            candidatureJuzo.getId(),
                            FormatEntrevue.EN_LIGNE,
                            LocalDateTime.now().plusDays(3),
                            60
                    );
                    employeurService.creerConvocation(entDTOJuzo);
                } catch (Exception ignored) {}
            }
        }

        SecurityContextHolder.clearContext();

        if (candidatureJuzo != null) {
            try {
                preparerStageTrouve(candidatureJuzo.getId());
                etudiantService.demarrerContratStageTrouve(candidatureJuzo.getId());
            } catch (Exception ignored) {}
        }

        // Jacob Frye (Entrevue passée)
        String emailJacobFrye = "Jacob.Frye@gmail.com";
        if (etudiantRepository.findByMatricule("4444444").isEmpty()) {
            try {
                InscriptionEtudiantDTO etudiantJacobDTO = new InscriptionEtudiantDTO(
                        "Jacob", "Frye", "450-555-5525", emailJacobFrye, "4444444",
                        Departement.INFORMATIQUE.name(), "password", "password"
                );
                etudiantService.creerCompteEtudiant(etudiantJacobDTO);
            } catch (Exception ignored) {}
        }
        ajouterInscriptionSecurisee("4444444", Saison.AUTOMNE, 2026);
        Etudiant etudiantJacobObj = etudiantRepository.findByMatricule("4444444").orElseThrow();

        try {
            MultipartFile realCvJacob = new MockMultipartFile("file", "cv.pdf", "application/pdf", pdfService.createCvPdf(etudiantJacobObj).getInputStream());
            CvEtudiantDTO jacobFryeCvDTO = etudiantService.televerserCv(realCvJacob, emailJacobFrye);
            gestionnaireService.approuverCurriculumVitae(jacobFryeCvDTO.id());
        } catch (Exception ignored) {}

        if (devWebJr != null) {
            try { etudiantService.postuler(devWebJr.id(), emailJacobFrye); } catch (Exception ignored) {}
        }

        Candidature candidatureJacob = candidatureRepository.findAll().stream()
                .filter(c -> c.getEtudiant().getEmail().equals(emailJacobFrye))
                .findFirst()
                .orElse(null);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(employeurEmail, "password", Collections.emptyList())
        );

        if (candidatureJacob != null) {
            try { employeurService.retenirCandidaturePourEntrevue(candidatureJacob.getId()); } catch (Exception ignored) {}
            try {
                candidatureJacob.setStatut(StatutCandidature.ENTREVUE_PLANIFIEE);
                candidatureRepository.save(candidatureJacob);
            } catch (Exception ignored) {}
            creerEntrevuePassee(candidatureJacob);
        }

        SecurityContextHolder.clearContext();

        if (candidatureJacob != null) {
            try { etudiantService.actualiserStatutEtudiant(candidatureJacob.getEtudiant()); } catch (Exception ignored) {}
        }

        // Sephiroth Crescent (Entrevue passée, offre déclinée)
        String emailSephirothCrescent = "Sephiroth.Crescent@gmail.com";
        String matriculeSephiroth = "1010101";
        if (etudiantRepository.findByMatricule(matriculeSephiroth).isEmpty()) {
            try {
                InscriptionEtudiantDTO etudiantSephirothDTO = new InscriptionEtudiantDTO(
                        "Sephiroth", "Crescent", "450-542-9658", emailSephirothCrescent, matriculeSephiroth,
                        Departement.INFORMATIQUE.name(), "password", "password"
                );
                etudiantService.creerCompteEtudiant(etudiantSephirothDTO);
            } catch (Exception ignored) {}
        }
        ajouterInscriptionSecurisee(matriculeSephiroth, Saison.AUTOMNE, 2026);
        Etudiant etudiantSephirothObj = etudiantRepository.findByMatricule(matriculeSephiroth).orElseThrow();

        try {
            MultipartFile realCvSephiroth = new MockMultipartFile("file", "cv.pdf", "application/pdf", pdfService.createCvPdf(etudiantSephirothObj).getInputStream());
            CvEtudiantDTO sephirothCvDTO = etudiantService.televerserCv(realCvSephiroth, emailSephirothCrescent);
            gestionnaireService.approuverCurriculumVitae(sephirothCvDTO.id());
        } catch (Exception ignored) {}

        if (devWebJr != null) {
            try { etudiantService.postuler(devWebJr.id(), emailSephirothCrescent); } catch (Exception ignored) {}
        }

        Candidature candidatureSephiroth = candidatureRepository.findAll().stream()
                .filter(c -> c.getEtudiant().getEmail().equals(emailSephirothCrescent))
                .findFirst()
                .orElse(null);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(employeurEmail, "password", Collections.emptyList())
        );

        if (candidatureSephiroth != null) {
            try { employeurService.retenirCandidaturePourEntrevue(candidatureSephiroth.getId()); } catch (Exception ignored) {}
            try {
                candidatureSephiroth.setStatut(StatutCandidature.ENTREVUE_PLANIFIEE);
                candidatureRepository.save(candidatureSephiroth);
            } catch (Exception ignored) {}
            creerEntrevuePassee(candidatureSephiroth);
        }

        SecurityContextHolder.clearContext();

        if (candidatureSephiroth != null) {
            try { etudiantService.actualiserStatutEtudiant(candidatureSephiroth.getEtudiant()); } catch (Exception ignored) {}
            preparerOffreDeclinee(candidatureSephiroth);
        }
    }

    // Entrevue confirmée il y a deux jours (utilisée pour Jacob et Sephiroth)
    private void creerEntrevuePassee(Candidature candidature) {
        if (entrevueRepository.findByCandidatureId(candidature.getId()).isPresent()) return;
        try {
            LocalDateTime dateEntrevue = LocalDate.now().minusDays(2).atTime(14, 0);
            Entrevue entrevue = Entrevue.builder()
                    .candidature(candidature)
                    .format(FormatEntrevue.EN_LIGNE)
                    .dateHeureEntrevue(dateEntrevue)
                    .duree(30)
                    .dateCreation(dateEntrevue.minusDays(2))
                    .build();
            entrevue.setStatut(StatutEntrevue.CONFIRMEE);
            entrevue.setDateConfirmation(dateEntrevue.minusDays(1));
            entrevue.setDateReponse(dateEntrevue.minusDays(1));
            entrevueRepository.save(entrevue);
        } catch (Exception ignored) {}
    }

    private void preparerOffreDeclinee(Candidature candidature) {
        candidature.setStatut(StatutCandidature.REFUSEE);
        candidature.setMotifRefus("stage.refused_by_student");
        candidatureRepository.save(candidature);
        etudiantService.actualiserStatutEtudiant(candidature.getEtudiant());
    }

    private OffreDeStageDTO trouverOffreExistante(String titre, Employeur employeur) {
        return offreDeStageRepository.findAll().stream()
                .filter(offre -> titre.equals(offre.getTitle()) && offre.getEmployeur() != null
                        && offre.getEmployeur().getId().equals(employeur.getId()))
                .findFirst()
                .map(OffreDeStageDTO::of)
                .orElse(null);
    }

    private void preparerStageTrouve(Long candidatureId) {
        Candidature candidature = candidatureRepository.findById(candidatureId).orElseThrow();
        Etudiant etudiant = etudiantRepository.findById(candidature.getEtudiant().getId()).orElseThrow();

        candidature.setStatut(StatutCandidature.STAGE_TROUVE);
        candidatureRepository.save(candidature);
        etudiant.setStatut(StatutEtudiant.STAGE_TROUVE);
        etudiant.setCandidatureStage(candidature);
        etudiantRepository.save(etudiant);

        Entrevue entrevue = entrevueRepository.findByCandidatureId(candidatureId).orElseGet(() -> null);
        if (entrevue != null) {
            entrevue.setDateHeureEntrevue(LocalDateTime.now().minusDays(1));
            entrevue.setStatut(StatutEntrevue.TERMINEE);
            entrevueRepository.save(entrevue);
        }
    }

    private void preparerCandidaturePourEvaluation(Etudiant etudiant, Employeur employeur, String titreOffre) throws Exception {
        LocalDate aujourdHui = LocalDate.now();
        if (titreOffre == null || titreOffre.isEmpty()){
            titreOffre = "Soutien Informatique";
        }
        String finalTitreOffre = titreOffre;
        OffreDeStage offre = offreDeStageRepository.findAll().stream()
                .filter(o -> finalTitreOffre.equals(o.getTitle()))
                .findFirst()
                .orElseGet(() -> OffreDeStage.builder()
                        .title(finalTitreOffre)
                        .description("Offre de démonstration pour tester la notification d'évaluation à deux semaines de la fin du stage.")
                        .salary(20.0)
                        .domain(Departement.INFORMATIQUE)
                        .startDate(aujourdHui.minusMonths(3))
                        .endDate(aujourdHui.plusDays(14))
                        .displayEndDate(aujourdHui.minusDays(1))
                        .statut(Statut.ACCEPTEE)
                        .employeur(employeur)
                        .rejectionComment("")
                        .build());
        offre.setStartDate(aujourdHui.minusMonths(3));
        offre.setEndDate(aujourdHui.plusDays(14));
        offre.setDisplayEndDate(aujourdHui.minusDays(1));
        offre.setStatut(Statut.ACCEPTEE);
        offre.setEmployeur(employeur);
        CreationOffreDeStageDTO dto = new CreationOffreDeStageDTO(offre.getTitle(), offre.getDescription(),
                offre.getSalary(), offre.getDomain(), offre.getStartDate(), offre.getEndDate(), offre.getDisplayEndDate());
        MultipartFile fichier = new MockMultipartFile("file", "offre_test_evaluation.pdf", "application/pdf",
                pdfService.createOffreDeStagePdf(dto, employeur).getInputStream());
        var chemin = StockageFichierUtils.sauvegarderPdf(fichier, java.nio.file.Path.of("uploads", "offres"));
        offre.setFileName(fichier.getOriginalFilename());
        offre.setStoragePath(chemin.toString());
        offre = offreDeStageRepository.save(offre);

        OffreDeStage offreFinale = offre;
        Candidature candidature = candidatureRepository.findByOffreDeStage(offreFinale).stream()
                .filter(c -> c.getEtudiant().getId().equals(etudiant.getId()))
                .findFirst()
                .orElseGet(() -> Candidature.builder()
                        .etudiant(etudiant)
                        .offreDeStage(offreFinale)
                        .dateCandidature(LocalDateTime.now().minusMonths(3))
                        .build());
        candidature.setStatut(StatutCandidature.CONTRAT_CREE);
        candidature = candidatureRepository.save(candidature);

        etudiant.setStatut(StatutEtudiant.STAGE_TROUVE);
        etudiant.setCandidatureStage(candidature);
        etudiantRepository.save(etudiant);

        Gestionnaire gestionnaire = gestionnaireRepository.findAll().stream().findFirst().orElse(null);
        if (gestionnaire == null) return;

        Candidature candidaturePourContrat = candidature;
        Contrat contrat = contratRepository.findByCandidatureId(candidaturePourContrat.getId())
                .orElseGet(() -> Contrat.builder()
                        .candidature(candidaturePourContrat)
                        .gestionnaire(gestionnaire)
                        .build());
        LocalDateTime dateSignature = LocalDateTime.now().minusDays(2);
        if (contrat.getDateSignatureEtudiant() == null) contrat.setDateSignatureEtudiant(dateSignature);
        if (contrat.getDateSignatureEmployeur() == null) contrat.setDateSignatureEmployeur(dateSignature);
        if (contrat.getDateSignatureGestionnaire() == null) contrat.setDateSignatureGestionnaire(dateSignature);
        contratRepository.save(contrat);
    }

    private void ajouterInscriptionSecurisee(String matricule, Saison saison, int annee) {
        Etudiant etudiant = etudiantRepository.findByMatricule(matricule).orElseThrow();
        boolean dejaInscrit = inscriptionRepository.findAll().stream()
                .anyMatch(i -> i.getUtilisateur().getId().equals(etudiant.getId())
                        && i.getSaison() == saison
                        && i.getAnnee() == annee);

        if (!dejaInscrit) {
            Inscription nouvelleInscription = new Inscription(etudiant, saison, annee);
            inscriptionRepository.save(nouvelleInscription);
        }
    }

    private OffreDeStageDTO creerEtApprouverOffre(CreationOffreDeStageDTO dto, Employeur employeur) throws Exception {
        OffreDeStageDTO offre = trouverOffreExistante(dto.title(), employeur);
        if (offre == null) {
            MultipartFile fichier = new MockMultipartFile("file", "offre.pdf", "application/pdf",
                    pdfService.createOffreDeStagePdf(dto, employeur).getInputStream());
            offre = employeurService.creerOffre(dto, fichier, employeur.getEmail());
        }
        if (offre.statut() == Statut.EN_ATTENTE) {
            offre = gestionnaireService.approuverOffre(offre.id());
        }
        return offre;
    }


    private void preparerCandidatureSebastien(Etudiant etudiant, OffreDeStageDTO offreDto,
                                              StatutCandidature statutCandidature, StatutEntrevue statutEntrevue, LocalDateTime dateEntrevue) {
        OffreDeStage offre = offreDeStageRepository.findById(offreDto.id()).orElseThrow();
        Candidature candidature = candidatureRepository.findByOffreDeStage(offre).stream()
                .filter(c -> c.getEtudiant().getId().equals(etudiant.getId()))
                .findFirst()
                .orElseGet(() -> Candidature.builder()
                        .etudiant(etudiant)
                        .offreDeStage(offre)
                        .dateCandidature(LocalDateTime.now().minusDays(7))
                        .build());
        if (candidature.getStatut() != StatutCandidature.SOUMISE
                && candidature.getStatut() != StatutCandidature.RETENUE_POUR_ENTREVUE) return;
        candidature = candidatureRepository.save(candidature);

        Candidature candidaturePourEntrevue = candidature;
        Entrevue entrevue = entrevueRepository.findByCandidatureId(candidature.getId())
                .orElseGet(() -> Entrevue.builder()
                        .candidature(candidaturePourEntrevue)
                        .format(FormatEntrevue.EN_LIGNE)
                        .dateHeureEntrevue(dateEntrevue)
                        .dateCreation(LocalDateTime.now().minusDays(5))
                        .duree(30)
                        .build());
        entrevue.setStatut(statutEntrevue);
        entrevue.setDateHeureEntrevue(dateEntrevue);
        entrevue.setDateConfirmation(statutEntrevue == StatutEntrevue.A_CONFIRMER
                ? null : LocalDateTime.now().minusDays(4));
        entrevue.setDateReponse(entrevue.getDateConfirmation());
        entrevueRepository.save(entrevue);
        candidature.setStatut(statutCandidature);
        candidatureRepository.save(candidature);
    }

    private EvaluationStagiaire preparationFausseEvaluation(Candidature candidature){
        EvaluationProductivite evaluationProductivite = preparationEvaluationProductivite();
        QualiteTravail qualiteTravail = preparationQualiteTravail();
        QualiteSocial qualiteSocial = preparationQualiteSocial();
        HabiletePersonelle habiletePersonelle = preparationHabiletePersonelle();
        AppreciationGlobal appreciationGlobal = preparationAppreciationGlobal();
        SuperviseurInfo superviseurInfo = preparationSuperviseurInfo();
        return EvaluationStagiaire.builder()
                .candidature(candidature)
                .superviseur(superviseurInfo)
                .evaluationProductivite(evaluationProductivite)
                .qualiteTravail(qualiteTravail)
                .qualiteSociale(qualiteSocial)
                .habiletePersonelle(habiletePersonelle)
                .appreciationGlobal(appreciationGlobal)
                .build();
    }

    private EvaluationProductivite preparationEvaluationProductivite(){
        return EvaluationProductivite.builder()
                .planificationScore(4L)
                .comprehensionScore(0L)
                .rythmeScore(2L)
                .prioriteScore(3L)
                .echeancierScore(4L)
                .commentaire("Généralement à son affaire. Il sait ce qu'il fait, mais il a du mal a comprendre les explications données. Il préfère cherché les solutions lui même.")
                .build();
    }

    private QualiteTravail preparationQualiteTravail(){
        return QualiteTravail.builder()
                .completeTaskScore(4L)
                .minutieScore(1L)
                .checkBoxScore(2L)
                .perfectionnementResearchScore(4L)
                .analystScore(4L)
                .commentaire("Comme dit précédemment, il aime cherché les solutions par lui même. Presqu'un 100% dans cette catégorie. Il fait juste moins attention à son travail en voulant aller trop vite.")
                .build();
    }

    private QualiteSocial preparationQualiteSocial(){
        return QualiteSocial.builder()
                .socialScore(2L)
                .teamWorkScore(2L)
                .adaptationScore(2L)
                .critiqueAcceptationScore(3L)
                .respectScore(4L)
                .listenScore(2L)
                .commentaire("Aime travailler seul et chercher seul. Il n'a pas l'habitude de travailler dans un équipe et cela se ressent. Il est toutefois extrêmement respectueux et espère ne dérangé personne. ")
                .build();
    }

    private HabiletePersonelle preparationHabiletePersonelle(){
        return HabiletePersonelle.builder()
                .motivationScore(4L)
                .tellIdeaScore(1L)
                .initiativeScore(1L)
                .securityScore(0L)
                .responsabiliteScore(0L)
                .ponctuelScore(4L)
                .commentaire("")
                .build();
    }

    private AppreciationGlobal preparationAppreciationGlobal(){
        return AppreciationGlobal.builder()
                .attenteEmployeurScore(3L)
                .descriptionAppreciation("Nous espérions avoir un stagiaire un peu plus ouvert au travail d'équipe étant donné que notre millieu de travail est favorable à cette discipline.")
                .discussionAvecStagiaire(false)
                .supervisionTime(30)
                .renewExperience(ChoixAccueil.PEUT_ETRE)
                .experienceSuffisante("L'experience est selon moi suffisante. Il sait s'organisé seul et résoudre ces problème seul.")
                .build();
    }

    private SuperviseurInfo preparationSuperviseurInfo(){
        return SuperviseurInfo.builder()
                .firstName("Pascal")
                .lastName("Boisbriand")
                .fonction("Gestionnaire de projet")
                .phone("541-632-5869")
                .build();
    }
}