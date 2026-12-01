package com.lacouf.rsbjwt.presentation;

import com.lacouf.rsbjwt.exception.candidature.ActionsCandidatureDesactiveesException;
import com.lacouf.rsbjwt.exception.candidature.CandidatureDejaExistanteException;
import com.lacouf.rsbjwt.exception.candidature.DecisionStageInvalideException;
import com.lacouf.rsbjwt.exception.contrat.ContratIntrouvableException;
import com.lacouf.rsbjwt.exception.cv.CurriculumVitaeDejaApprouveException;
import com.lacouf.rsbjwt.exception.cv.CurriculumVitaeNonApprouveException;
import com.lacouf.rsbjwt.exception.entrevue.ConvocationIntrouvableException;
import com.lacouf.rsbjwt.exception.entrevue.ConvocationInvalideException;
import com.lacouf.rsbjwt.exception.fichier.FichierIntrouvableException;
import com.lacouf.rsbjwt.exception.offre.OffreDeStageIndisponibleException;
import com.lacouf.rsbjwt.exception.offre.OffreNonAutoriseeException;
import com.lacouf.rsbjwt.exception.utilisateur.*;
import com.lacouf.rsbjwt.service.dto.candidature.CandidatureDTO;
import com.lacouf.rsbjwt.service.dto.contrat.ContratDTO;
import com.lacouf.rsbjwt.service.dto.cv.CvEtudiantDTO;
import com.lacouf.rsbjwt.service.dto.entrevue.EntrevueDTO;
import com.lacouf.rsbjwt.service.dto.entrevue.ReponseConvocationDTO;
import com.lacouf.rsbjwt.service.dto.offre.OffreDeStageDTO;
import com.lacouf.rsbjwt.service.dto.session.InscriptionDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.EtudiantDTO;
import com.lacouf.rsbjwt.service.dto.utilisateur.InscriptionEtudiantDTO;
import com.lacouf.rsbjwt.model.Enum.StatutEtudiant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lacouf.rsbjwt.model.Enum.Statut;
import com.lacouf.rsbjwt.model.Enum.Departement;
import com.lacouf.rsbjwt.model.Enum.StatutCandidature;
import com.lacouf.rsbjwt.model.Enum.FormatEntrevue;
import com.lacouf.rsbjwt.model.Enum.StatutEntrevue;
import com.lacouf.rsbjwt.service.EtudiantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.http.MediaType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@SpringBootTest
@ActiveProfiles("test")
public class EtudiantControllerTest {
    @Test
    void contexteCharge() {
        System.out.println("LE TEST ETUDIANT EST LANCE");
    }

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private EtudiantService etudiantService;

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;
    private InscriptionEtudiantDTO inscriptionEtudiantDTO;
    private EtudiantDTO etudiantDTO;
    private EntrevueDTO convocationDTO;

    @BeforeEach
    void init() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .build();

        objectMapper = new ObjectMapper();

        convocationDTO = new EntrevueDTO(
                1L, LocalDateTime.now(), FormatEntrevue.EN_LIGNE,
                LocalDateTime.now().plusDays(2), 30, 10L, 2L,
                "Christelle", "Altineus", "Stage Java",
                null, StatutEntrevue.A_CONFIRMER, null, null, null, null
        );



        inscriptionEtudiantDTO = new InscriptionEtudiantDTO(
                "Christelle",
                "Altineus",
                "438-297-8191",
                "christelle@gmail.com",
                "2226252",
                "INFORMATIQUE",
                "111111",
                "111111"
        );

        etudiantDTO = new EtudiantDTO(
                1L,
                "Christelle",
                "Altineus",
                "christelle@gmail.com",
                "2226252",
                "438-297-8191",
                "INFORMATIQUE",
                null,
                StatutEtudiant.EN_RECHERCHE,
                1l,
                "Jean",
                LocalDateTime.now()
        );
    }

    @Test
    void doitCreerCompteEtudiant() throws Exception {

        EtudiantDTO etudiantDTO = new EtudiantDTO(
                1L,
                "Christelle",
                "Altineus",
                "christelle@gmail.com",
                "2226252",
                "438-297-8191",
                "INFORMATIQUE",
                null,
                StatutEtudiant.EN_RECHERCHE,
                1l,
                "Jean",
                LocalDateTime.now()
        );

        when(etudiantService.creerCompteEtudiant(any(InscriptionEtudiantDTO.class)))
                .thenReturn(etudiantDTO);

        mockMvc.perform(post("/etudiant/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inscriptionEtudiantDTO)))
                .andExpect(status().isCreated());

    }
    @Test
    void doitRetournerBadRequestMotDePasseNonCorrespondant() throws Exception {

        inscriptionEtudiantDTO = new InscriptionEtudiantDTO(
                "Christelle",
                "Altineus",
                "438-297-8191",
                "christelle@gmail.com",
                "2226252",
                "INFORMATIQUE",
                "111111",
                "222222"
        );

        when(etudiantService.creerCompteEtudiant(any(InscriptionEtudiantDTO.class)))
                .thenThrow(new MotDePasseNonCorrespondantException());

        mockMvc.perform(post("/etudiant/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inscriptionEtudiantDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void doitRetournerConflictEmailExistant() throws Exception {

        when(etudiantService.creerCompteEtudiant(any(InscriptionEtudiantDTO.class)))
                .thenThrow(new EmailExistantException());

        mockMvc.perform(post("/etudiant/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inscriptionEtudiantDTO)))
                .andExpect(status().isConflict());
    }

    @Test
    void doitRetournerConflictMatriculeExistant() throws Exception {

        when(etudiantService.creerCompteEtudiant(any(InscriptionEtudiantDTO.class)))
                .thenThrow(new MatriculeExistantException());

        mockMvc.perform(post("/etudiant/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inscriptionEtudiantDTO)))
                .andExpect(status().isConflict());
    }

    @Test
    void doitRetournerConflictNumeroTelephoneExistant() throws Exception {

        when(etudiantService.creerCompteEtudiant(any(InscriptionEtudiantDTO.class)))
                .thenThrow(new NumeroTelephoneExistantException());

        mockMvc.perform(post("/etudiant/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inscriptionEtudiantDTO)))
                .andExpect(status().isConflict());
    }

    @Test
    void doitRetournerMatriculeNonConforme() throws Exception {
        when(etudiantService.creerCompteEtudiant(any(InscriptionEtudiantDTO.class)))
                .thenThrow(new MatriculeNonConforme());

        mockMvc.perform(post("/etudiant/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inscriptionEtudiantDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void doitTeleverserCv() throws Exception {
        CvEtudiantDTO cvDTO = new CvEtudiantDTO(
                1L,
                etudiantDTO,
                "cv.pdf",
                "application/pdf",
                13L,
                LocalDateTime.now(),
                Statut.EN_ATTENTE,
                ""
        );

        when(etudiantService.televerserCv(any(), anyString()))
                .thenReturn(cvDTO);

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cv.pdf",
                "application/pdf",
                "contenu pdf".getBytes()
        );

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "christelle@gmail.com",
                null);

        mockMvc.perform(multipart("/etudiant/cv")
                .file(file)
                .principal(authentication))
            .andExpect(status().isCreated());
    }

    @Test
    void doitObtenirCv() throws Exception {
        CvEtudiantDTO cvDTO = new CvEtudiantDTO(
                1L,
                etudiantDTO,
                "cv.pdf",
                "application/pdf",
                13L,
                LocalDateTime.now(),
                Statut.EN_ATTENTE,
                ""
        );

        when(etudiantService.getCv("christelle@gmail.com"))
                .thenReturn(cvDTO);

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "christelle@gmail.com",
                null);

        mockMvc.perform(get("/etudiant/cv")
                        .principal(authentication))
                .andExpect(status().isOk());
    }

    @Test
    void doitTelechargerCv() throws Exception {
        Resource resource = new ByteArrayResource("contenu pdf".getBytes());

        when(etudiantService.telechargerCv("christelle@gmail.com"))
                .thenReturn(resource);

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "christelle@gmail.com",
                null);

        mockMvc.perform(get("/etudiant/cv/download")
                        .principal(authentication))
                .andExpect(status().isOk());
    }

    @Test
    void doitRetournerNotFoundQuandCvIntrouvable() throws Exception {
        when(etudiantService.getCv("christelle@gmail.com"))
                .thenThrow(new FichierIntrouvableException());

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "christelle@gmail.com",
                null);

        mockMvc.perform(get("/etudiant/cv")
                        .principal(authentication))
                .andExpect(status().isNotFound());
    }

    @Test
    void doitSupprimerCv() throws Exception {
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "christelle@gmail.com",
                null);

        mockMvc.perform(delete("/etudiant/cv")
                        .principal(authentication))
                .andExpect(status().isNoContent());
    }

    @Test
    void doitRetournerLesOffresDisponibles() throws Exception {
        OffreDeStageDTO offre = new OffreDeStageDTO(
                1L,
                "Développeur Java",
                "Développement d'applications",
                25.0,
                Departement.INFORMATIQUE,
                LocalDate.of(2029, 1, 1),
                LocalDate.of(2029, 4, 30),
                LocalDate.of(2029, 1, 1).minusDays(15),
                Statut.ACCEPTEE,
                null,
                null,
                null,
                null,
                null,
                false, null);

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                inscriptionEtudiantDTO.email(),
                null);

        when(etudiantService.getOffresDisponibles(
                Departement.valueOf(inscriptionEtudiantDTO.department()),
                inscriptionEtudiantDTO.email()))
                .thenReturn(List.of(offre));

        mockMvc.perform(
                        get("/etudiant/offres/" + inscriptionEtudiantDTO.department())
                                .principal(authentication)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Développeur Java"));
    }

    @Test
    void doitRetournerListeVideQuandAucuneOffreDisponible() throws Exception {

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                inscriptionEtudiantDTO.email(),
                null);

        when(etudiantService.getOffresDisponibles(
                Departement.valueOf(inscriptionEtudiantDTO.department()),
                inscriptionEtudiantDTO.email()))
                .thenReturn(List.of());

        mockMvc.perform(
                        get("/etudiant/offres/" + inscriptionEtudiantDTO.department())
                                .principal(authentication)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void doitRefuserAccesAuxOffresSiCvNonApprouve() throws Exception {

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                inscriptionEtudiantDTO.email(),
                null);

        when(etudiantService.getOffresDisponibles(
                Departement.valueOf(inscriptionEtudiantDTO.department()),
                inscriptionEtudiantDTO.email()))
                .thenThrow(new CurriculumVitaeNonApprouveException());

        mockMvc.perform(
                        get("/etudiant/offres/" + inscriptionEtudiantDTO.department())
                                .principal(authentication)
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void doitRetournerLesCandidaturesEtudiant() throws Exception {

        CandidatureDTO candidature = new CandidatureDTO(
                1L,
                1L,
                "Christelle",
                "Test",
                "INFORMATIQUE",
                10L,
                "Développeur Web",
                "TechCorp",
                LocalDateTime.now(),
                1L,
                StatutCandidature.SOUMISE,
                null,
                StatutEtudiant.EN_RECHERCHE,
                false, false
        );

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "christelle@gmail.com",
                        null
                );

        when(etudiantService.getCandidaturesEtudiant())
                .thenReturn(List.of(candidature));

        mockMvc.perform(get("/etudiant/mesCandidatures")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].offreId").value(10))
                .andExpect(jsonPath("$[0].etudiantFirstName").value("Christelle"))
                .andExpect(jsonPath("$[0].etudiantLastName").value("Test"))
                .andExpect(jsonPath("$[0].etudiantDepartment").value("INFORMATIQUE"))
                .andExpect(jsonPath("$[0].offreTitle").value("Développeur Web"))
                .andExpect(jsonPath("$[0].employeurBusinessName").value("TechCorp"));

        verify(etudiantService, times(1))
                .getCandidaturesEtudiant();
    }


    @Test
    void doitRetournerListeVideQuandAucuneCandidature() throws Exception {
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "christelle@gmail.com",
                        null
                );

        when(etudiantService.getCandidaturesEtudiant())
                .thenReturn(List.of());

        mockMvc.perform(get("/etudiant/mesCandidatures")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void doitPostulerAUneOffre() throws Exception {

        CandidatureDTO candidature = new CandidatureDTO(
                1L,
                1L,
                "Christelle",
                "Test",
                "INFORMATIQUE",
                10L,
                "Développeur Web",
                "TechCorp",
                LocalDateTime.now(),
                1L,
                StatutCandidature.SOUMISE,
                null,
                StatutEtudiant.EN_RECHERCHE,
                false, false
        );

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "christelle@gmail.com",
                        null
                );

        when(etudiantService.postuler(10L, "christelle@gmail.com"))
                .thenReturn(candidature);

        mockMvc.perform(post("/etudiant/offres/10/postuler")
                        .principal(authentication))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.offreId").value(10))
                .andExpect(jsonPath("$.etudiantFirstName").value("Christelle"))
                .andExpect(jsonPath("$.offreTitle").value("Développeur Web"))
                .andExpect(jsonPath("$.employeurBusinessName").value("TechCorp"));
    }


    @Test
    void doitRetournerConflictQuandCandidatureDejaExistante() throws Exception {
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "christelle@gmail.com",
                        null
                );

        when(etudiantService.postuler(10L, "christelle@gmail.com"))
                .thenThrow(new CandidatureDejaExistanteException());

        mockMvc.perform(post("/etudiant/offres/10/postuler")
                        .principal(authentication))
                .andExpect(status().isConflict());
    }

    @Test
    void doitRetournerConflictQuandOffreIndisponible() throws Exception {
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "christelle@gmail.com",
                        null
                );

        when(etudiantService.postuler(10L, "christelle@gmail.com"))
                .thenThrow(new OffreDeStageIndisponibleException());

        mockMvc.perform(post("/etudiant/offres/10/postuler")
                        .principal(authentication))
                .andExpect(status().isConflict());
    }

    @Test
    void doitRetournerLesConvocationsEtudiant() throws Exception {
        when(etudiantService.getConvocationsEtudiant()).thenReturn(List.of(convocationDTO));

        mockMvc.perform(get("/etudiant/convocations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].offreTitle").value("Stage Java"));

        verify(etudiantService).getConvocationsEtudiant();
    }

    @Test
    void doitRetournerLesDetailsConvocation() throws Exception {
        when(etudiantService.getConvocationEtudiant(1L)).thenReturn(convocationDTO);

        mockMvc.perform(get("/etudiant/convocations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.offreTitle").value("Stage Java"))
                .andExpect(jsonPath("$.statut").value("A_CONFIRMER"));

        verify(etudiantService).getConvocationEtudiant(1L);
    }

    @Test
    void doitAccepterConvocation() throws Exception {
        LocalDateTime maintenant = LocalDateTime.now();
        ReponseConvocationDTO reponse = new ReponseConvocationDTO(
                1L, convocationDTO.dateHeureEntrevue(), maintenant, true,
                StatutEntrevue.CONFIRMEE, maintenant, null);
        when(etudiantService.accepterConvocationEtudiant(1L)).thenReturn(reponse);

        mockMvc.perform(put("/etudiant/convocations/1/accepter"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entrevueId").value(1))
                .andExpect(jsonPath("$.confirmee").value(true))
                .andExpect(jsonPath("$.statut").value("CONFIRMEE"));

        verify(etudiantService).accepterConvocationEtudiant(1L);
    }

    @Test
    void doitRefuserConvocation() throws Exception {
        ReponseConvocationDTO reponse = new ReponseConvocationDTO(
                1L, convocationDTO.dateHeureEntrevue(), null, false,
                StatutEntrevue.REFUSEE, LocalDateTime.now(), "Indisponible");
        when(etudiantService.refuserConvocationEtudiant(1L, "Indisponible")).thenReturn(reponse);

        mockMvc.perform(put("/etudiant/convocations/1/refuser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motifRefus\":\"Indisponible\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entrevueId").value(1))
                .andExpect(jsonPath("$.confirmee").value(false))
                .andExpect(jsonPath("$.statut").value("REFUSEE"))
                .andExpect(jsonPath("$.motifRefus").value("Indisponible"));

        verify(etudiantService).refuserConvocationEtudiant(1L, "Indisponible");
    }

    @Test
    void doitRetournerNotFoundQuandConvocationIntrouvable() throws Exception {
        when(etudiantService.getConvocationEtudiant(1L)).thenThrow(new ConvocationIntrouvableException());

        mockMvc.perform(get("/etudiant/convocations/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void doitRetournerBadRequestQuandAcceptationInvalide() throws Exception {
        when(etudiantService.accepterConvocationEtudiant(1L)).thenThrow(new ConvocationInvalideException());

        mockMvc.perform(put("/etudiant/convocations/1/accepter"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void doitRetournerBadRequestQuandRefusInvalide() throws Exception {
        when(etudiantService.refuserConvocationEtudiant(1L, "Indisponible")).thenThrow(new ConvocationInvalideException());

        mockMvc.perform(put("/etudiant/convocations/1/refuser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motifRefus\":\"Indisponible\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void doitRefuserUnMotifVide() throws Exception {
        mockMvc.perform(put("/etudiant/convocations/1/refuser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motifRefus\":\"   \"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(etudiantService);
    }


    @Test
    @org.springframework.security.test.context.support.WithMockUser(authorities = "ETUDIANT")
    void doitAccepterLeStage() throws Exception {
        CandidatureDTO candidature = new CandidatureDTO(20L, 1L, "Steve", "Jean", "INFORMATIQUE",
                10L, "Stage Java", "Entreprise", LocalDateTime.now(), null,
                StatutCandidature.STAGE_TROUVE, null, StatutEtudiant.STAGE_TROUVE, false, false);
        when(etudiantService.accepterStage(20L)).thenReturn(candidature);

        mockMvc.perform(put("/etudiant/candidatures/20/stage/accepter"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("STAGE_TROUVE"))
                .andExpect(jsonPath("$.statutEtudiant").value("STAGE_TROUVE"));
        verify(etudiantService).accepterStage(20L);
    }

    @Test
    @org.springframework.security.test.context.support.WithMockUser(authorities = "ETUDIANT")
    void doitRefuserLeStage() throws Exception {
        CandidatureDTO candidature = new CandidatureDTO(20L, 1L, "Steve", "Jean", "INFORMATIQUE",
                10L, "Stage Java", "Entreprise", LocalDateTime.now(), null,
                StatutCandidature.REFUSEE, "stage.refused_by_student", StatutEtudiant.EN_RECHERCHE, false, false);
        when(etudiantService.refuserStage(20L)).thenReturn(candidature);

        mockMvc.perform(put("/etudiant/candidatures/20/stage/refuser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("REFUSEE"));
        verify(etudiantService).refuserStage(20L);
    }

    @Test
    void doitSignerContratEtudiant() throws Exception {
        Long contratId = 1L;
        String motDePasse = "111111";

        ContratDTO contratDTO = new ContratDTO(
                contratId,
                1L,
                1L,
                null,
                null,
                LocalDateTime.now(), null);

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "christelle@gmail.com",
                        null
                );

        when(etudiantService.signerContrat(contratId, motDePasse))
                .thenReturn(contratDTO);

        mockMvc.perform(put("/etudiant/contrats/{contratId}/signature", contratId)
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "motDePasse": "111111"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(contratId))
                .andExpect(jsonPath("$.candidatureId").value(1))
                .andExpect(jsonPath("$.dateSignatureEtudiant").exists());

        verify(etudiantService, times(1))
                .signerContrat(contratId, motDePasse);
    }

    @Test
    void doitRetournerNotFoundQuandContratIntrouvablePourSignature() throws Exception {
        Long contratId = 99L;
        String motDePasse = "111111";

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "christelle@gmail.com",
                        null
                );

        when(etudiantService.signerContrat(contratId, motDePasse))
                .thenThrow(new ContratIntrouvableException());

        mockMvc.perform(put("/etudiant/contrats/{contratId}/signature", contratId)
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "motDePasse": "111111"
                            }
                            """))
                .andExpect(status().isNotFound());

        verify(etudiantService)
                .signerContrat(contratId, motDePasse);
    }

    @Test
    void doitRetournerForbiddenQuandEtudiantNonAutorisePourSignature() throws Exception {
        Long contratId = 1L;
        String motDePasse = "111111";

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "christelle@gmail.com",
                        null
                );

        when(etudiantService.signerContrat(contratId, motDePasse))
                .thenThrow(new OffreNonAutoriseeException());

        mockMvc.perform(put("/etudiant/contrats/{contratId}/signature", contratId)
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "motDePasse": "111111"
                            }
                            """))
                .andExpect(status().isForbidden());

        verify(etudiantService)
                .signerContrat(contratId, motDePasse);
    }

    @Test
    void doitRetournerUnauthorizedQuandMotDePasseInvalidePourSignature() throws Exception {
        Long contratId = 1L;
        String motDePasse = "mauvaisMotDePasse";

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "christelle@gmail.com",
                        null
                );

        when(etudiantService.signerContrat(contratId, motDePasse))
                .thenThrow(new MotDePasseInvalideException());

        mockMvc.perform(put("/etudiant/contrats/{contratId}/signature", contratId)
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "motDePasse": "mauvaisMotDePasse"
                            }
                            """))
                .andExpect(status().isUnauthorized());

        verify(etudiantService)
                .signerContrat(contratId, motDePasse);
    }

    @Test
    void doitRetournerBadRequestQuandMotDePasseManquantPourSignature() throws Exception {
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        "christelle@gmail.com",
                        null
                );

        mockMvc.perform(put("/etudiant/contrats/{contratId}/signature", 1L)
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "motDePasse": ""
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(etudiantService);
    }

    @Test
    void doitRetourner409PourUnCvDejaApprouve() throws Exception {
        MockMultipartFile cv = new MockMultipartFile("file", "cv.pdf", "application/pdf", new byte[]{1});
        when(etudiantService.televerserCv(any(), anyString())).thenThrow(new CurriculumVitaeDejaApprouveException());
        Authentication authentication = new UsernamePasswordAuthenticationToken("etudiant@test.local", null);

        mockMvc.perform(multipart("/etudiant/cv").file(cv).principal(authentication))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("cv.cv_already_approved"));
    }

    @Test
    @org.springframework.security.test.context.support.WithMockUser(authorities = "ETUDIANT")
    void doitRetourner409PourUneDecisionDeStageInvalide() throws Exception {
        when(etudiantService.accepterStage(20L)).thenThrow(new DecisionStageInvalideException());

        mockMvc.perform(put("/etudiant/candidatures/20/stage/accepter"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("error.stage_decision_invalid"));
    }

    @Test
    void doitRetourner409QuandLesActionsDeCandidatureSontDesactivees() throws Exception {
        when(etudiantService.accepterConvocationEtudiant(1L)).thenThrow(new ActionsCandidatureDesactiveesException());

        mockMvc.perform(put("/etudiant/convocations/1/accepter"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("error.internship_found_locked"));
    }

    @Test
    void doitReinscrireEtudiantAvecSucces() throws Exception {
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "christelle@gmail.com",
                null
        );

        mockMvc.perform(post("/etudiant/reinscription")
                        .principal(authentication))
                .andExpect(status().isOk());

        verify(etudiantService).reinscrireEtudiant();
    }

    @Test
    void doitRetournerNotFoundQuandEtudiantIntrouvablePourReinscription() throws Exception {
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "christelle@gmail.com",
                null
        );

        doThrow(new EtudiantIntrouvableException())
                .when(etudiantService).reinscrireEtudiant();

        mockMvc.perform(post("/etudiant/reinscription")
                        .principal(authentication))
                .andExpect(status().isNotFound());

        verify(etudiantService).reinscrireEtudiant();
    }

    @Test
    void doitRetournerLesInscriptionsEtudiant() throws Exception {
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "christelle@gmail.com",
                null
        );

        InscriptionDTO inscription = mock(InscriptionDTO.class);
        when(etudiantService.getInscriptionsEtudiant())
                .thenReturn(List.of(inscription));

        mockMvc.perform(get("/etudiant/inscriptions")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));

        verify(etudiantService).getInscriptionsEtudiant();
    }

    @Test
    void doitRetournerListeVideQuandAucuneInscription() throws Exception {
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "christelle@gmail.com",
                null
        );

        when(etudiantService.getInscriptionsEtudiant())
                .thenReturn(List.of());

        mockMvc.perform(get("/etudiant/inscriptions")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(etudiantService).getInscriptionsEtudiant();
    }

    @Test
    void doitRetournerNotFoundQuandEtudiantIntrouvablePourInscriptions() throws Exception {
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "christelle@gmail.com",
                null
        );

        when(etudiantService.getInscriptionsEtudiant())
                .thenThrow(new EtudiantIntrouvableException());

        mockMvc.perform(get("/etudiant/inscriptions")
                        .principal(authentication))
                .andExpect(status().isNotFound());

        verify(etudiantService).getInscriptionsEtudiant();
    }
}