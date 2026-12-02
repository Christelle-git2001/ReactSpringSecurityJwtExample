package com.lacouf.rsbjwt.presentation;

import com.lacouf.rsbjwt.exception.candidature.StageDejaTrouveException;
import com.lacouf.rsbjwt.exception.candidature.StatutCandidatureInvalideException;
import com.lacouf.rsbjwt.exception.commun.CommentaireRefusObligatoireException;
import com.lacouf.rsbjwt.exception.dates.DateFinAffichageApresDateDebutException;
import com.lacouf.rsbjwt.exception.contrat.ContratIntrouvableException;
import com.lacouf.rsbjwt.exception.cv.CurriculumVitaeIntrouvable;
import com.lacouf.rsbjwt.exception.cv.CurriculumVitaeNonEnAttente;
import com.lacouf.rsbjwt.exception.donnees.ParametreDonneesInvalideException;
import com.lacouf.rsbjwt.exception.fichier.FichierIntrouvableException;
import com.lacouf.rsbjwt.exception.offre.OffreNonEnAttenteException;
import com.lacouf.rsbjwt.exception.utilisateur.MotDePasseInvalideException;
import com.lacouf.rsbjwt.service.dto.candidature.CandidatureDTO;
import com.lacouf.rsbjwt.service.dto.commun.DepartementDTO;
import com.lacouf.rsbjwt.service.dto.commun.RejectionCommentDTO;
import com.lacouf.rsbjwt.service.dto.commun.SecteurEmployeurDTO;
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
import com.lacouf.rsbjwt.model.Enum.StatutEtudiant;
import com.lacouf.rsbjwt.model.Enum.StatutCandidature;
import com.lacouf.rsbjwt.model.Candidature;
import com.lacouf.rsbjwt.model.Entrevue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lacouf.rsbjwt.model.Enum.Departement;
import com.lacouf.rsbjwt.model.Enum.Statut;
import com.lacouf.rsbjwt.service.GestionnaireService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
public class GestionnaireControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private GestionnaireService gestionnaireService;

    private MockMvc mockMvc;

    private JsonMapper jsonMapper;
    private JsonMapper objectMapper;

    private EtudiantDTO etudiantDTO;
    private OffreDeStageDTO offreDeStageDTO;

    @BeforeEach
    void init(){
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .build();
        jsonMapper = JsonMapper.builder().build();
        objectMapper = JsonMapper.builder().build();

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
                1L,
                "Jean",
                LocalDateTime.now()
        );

        offreDeStageDTO = new OffreDeStageDTO(
                1L,
                "Stage Ciblé Java",
                "Description test",
                25.0,
                Departement.INFORMATIQUE,
                LocalDate.of(2029, 10, 1),
                LocalDate.of(2029, 10, 15),
                LocalDate.of(2029, 10, 1).minusDays(15),
                Statut.EN_ATTENTE,
                "offre.pdf",
                null,
                null,
                null,
                null,
                false, null);
    }


    @Test
    void doitRetournerListeSecteurs() throws Exception {

        List<SecteurEmployeurDTO> secteurs = List.of(
                new SecteurEmployeurDTO("INFORMATIQUE", "Informatique"),
                new SecteurEmployeurDTO("PHARMACEUTIQUE", "Pharmaceutique"),
                new SecteurEmployeurDTO("FINANCE", "Finance")
        );

        when(gestionnaireService.getAllSecteurs()).thenReturn(secteurs);

        mockMvc.perform(get("/gestionnaire/secteurEmployeur")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].name").value("INFORMATIQUE"))
                .andExpect(jsonPath("$[0].label").value("Informatique"))
                .andExpect(jsonPath("$[1].name").value("PHARMACEUTIQUE"))
                .andExpect(jsonPath("$[1].label").value("Pharmaceutique"))
                .andExpect(jsonPath("$[2].name").value("FINANCE"))
                .andExpect(jsonPath("$[2].label").value("Finance"));
    }

    @Test
    void doitRetournerListeDepartement() throws Exception {

        List<DepartementDTO> departement = List.of(
                new DepartementDTO("INFORMATIQUE", "Informatique"),
                new DepartementDTO("PHARMACEUTIQUE", "Pharmaceutique"),
                new DepartementDTO("FINANCE", "Finance")
        );

        when(gestionnaireService.getAllDepartements()).thenReturn(departement);

        mockMvc.perform(get("/gestionnaire/departement")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].name").value("INFORMATIQUE"))
                .andExpect(jsonPath("$[0].label").value("Informatique"))
                .andExpect(jsonPath("$[1].name").value("PHARMACEUTIQUE"))
                .andExpect(jsonPath("$[1].label").value("Pharmaceutique"))
                .andExpect(jsonPath("$[2].name").value("FINANCE"))
                .andExpect(jsonPath("$[2].label").value("Finance"));
    }

    @Test
    void doitRetournerListeOffresEnAttente() throws Exception {

        OffreDeStageDTO offre = new OffreDeStageDTO(
                1L,
                "Développeur Java",
                "Développement d'une application web",
                25.0,
                null,
                null,
                null,
                null,
                Statut.EN_ATTENTE,
                "offre.pdf",
                null,
                null,
                null,
                null,
                false, null);

        when(gestionnaireService.getOffresEnAttente())
                .thenReturn(List.of(offre));

        mockMvc.perform(get("/gestionnaire/offres")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Développeur Java"))
                .andExpect(jsonPath("$[0].statut").value("EN_ATTENTE"))
                .andExpect(jsonPath("$[0].fileName").value("offre.pdf"));
    }

    @Test
    void doitRetournerUnCvParID() throws Exception {
        CvEtudiantDTO cvEtudiantDTO = new CvEtudiantDTO(8L,etudiantDTO,"FileName","application/PDF",8L,LocalDateTime.now(),Statut.EN_ATTENTE, "");
        when(gestionnaireService.getCvParId(8L)).thenReturn(cvEtudiantDTO);

        mockMvc.perform(get("/gestionnaire/cv/8")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value(cvEtudiantDTO.fileName()))
                .andExpect(jsonPath("$.statut").value(Statut.EN_ATTENTE.name()))
                .andExpect(jsonPath("$.id").value(cvEtudiantDTO.id()));
    }

    @Test
    void doitApprouverUneOffre() throws Exception {

        OffreDeStageDTO offre = new OffreDeStageDTO(
                1L,
                "Développeur Java",
                "Développement d'une application web",
                25.0,
                null,
                null,
                null,
                null,
                Statut.ACCEPTEE,
                "offre.pdf",
                null,
                null,
                null,
                null,
                false, null);

        when(gestionnaireService.approuverOffre(1L))
                .thenReturn(offre);

        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .put("/gestionnaire/offres/1/approuver")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.statut").value("ACCEPTEE"))
                .andExpect(jsonPath("$.rejectionComment").isEmpty());
    }

    @Test
    void doitRefuserUneOffre() throws Exception {

        String commentaire = "L'offre ne respecte pas les exigences.";

        OffreDeStageDTO offre = new OffreDeStageDTO(
                1L,
                "Développeur Java",
                "Développement d'une application web",
                25.0,
                null,
                null,
                null,
                null,
                Statut.REFUSEE,
                "offre.pdf",
                null,
                null,
                commentaire,
                null,
                false, null);

        when(gestionnaireService.refuserOffre(1L, commentaire))
                .thenReturn(offre);

        String requestBody = new ObjectMapper().writeValueAsString(
                new RejectionCommentDTO(commentaire)
        );

        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .put("/gestionnaire/offres/1/refuser")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.statut").value("REFUSEE"))
                .andExpect(jsonPath("$.rejectionComment").value(commentaire));
    }

    @Test
    void doitRetournerCurriculumVitaeEnAttente() throws Exception {
        CvEtudiantDTO cvEtudiantDTO = new CvEtudiantDTO(
                -1,
                etudiantDTO,
                "LeRagout",
                "application/pdf",
                18L,
                LocalDateTime.now(),
                Statut.EN_ATTENTE,
                ""
        );

        when(gestionnaireService.getCurriculumVitaeEnAttente()).thenReturn(List.of(cvEtudiantDTO));

        MvcResult mvcResult =  mockMvc.perform(get("/gestionnaire/cvs/attente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(cvEtudiantDTO)))
                .andExpect(status().isOk()).andReturn();
        String jsonResponse = mvcResult.getResponse().getContentAsString();
        List<CvEtudiantDTO> cvEtudiantDTOResult = jsonMapper.readValue(
                jsonResponse,
                new TypeReference<List<CvEtudiantDTO>>() {}
        );

        assertThat(cvEtudiantDTOResult).hasSize(1);
        assertThat(cvEtudiantDTOResult.getFirst()).satisfies(dto -> {
            assertThat(dto.rejectionComment()).isEqualTo(cvEtudiantDTO.rejectionComment());
            assertThat(dto.fileName()).isEqualTo(cvEtudiantDTO.fileName());
            assertThat(dto.statut()).isEqualTo(cvEtudiantDTO.statut());

        });
    }

    @Test
    void doitApprouverUnCurriculumVitae() throws Exception {
        CvEtudiantDTO cvEtudiantDTO = new CvEtudiantDTO(
                1,
                etudiantDTO,
                "LeRagout",
                "application/pdf",
                18L,
                LocalDateTime.now(),
                Statut.ACCEPTEE,
                ""
        );

        when(gestionnaireService.approuverCurriculumVitae(1L)).thenReturn(cvEtudiantDTO);

        MvcResult mvcResult = mockMvc.perform(put("/gestionnaire/cv/" + 1 + "/approuver")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(cvEtudiantDTO)))
                .andExpect(status().isOk()).andReturn();
        String jsonResponse = mvcResult.getResponse().getContentAsString();
        CvEtudiantDTO cvEtudiantDTOResult = jsonMapper.readValue(jsonResponse, CvEtudiantDTO.class);

        assertThat(cvEtudiantDTOResult).isNotNull().satisfies(dto -> {
            assertThat(dto.rejectionComment()).isEqualTo(cvEtudiantDTO.rejectionComment());
            assertThat(dto.fileName()).isEqualTo(cvEtudiantDTO.fileName());
            assertThat(dto.statut()).isEqualTo(cvEtudiantDTO.statut());
        });
    }

    @Test
    void doitRefuserUnCurriculumVitae() throws Exception {
        CvEtudiantDTO cvEtudiantDTO = new CvEtudiantDTO(
                1,
                etudiantDTO,
                "LeRagout",
                "application/pdf",
                18L,
                LocalDateTime.now(),
                Statut.REFUSEE,
                "Illegal Curriculum Vitae"
        );

        when(gestionnaireService.refuserCurriculumVitae(cvEtudiantDTO.id(), cvEtudiantDTO.rejectionComment())).thenReturn(cvEtudiantDTO);

        MvcResult mvcResult = mockMvc.perform(put("/gestionnaire/cv/" + 1 + "/refuser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(cvEtudiantDTO)))
                .andExpect(status().isOk()).andReturn();
        String jsonResponse = mvcResult.getResponse().getContentAsString();
        CvEtudiantDTO cvEtudiantDTOResult = jsonMapper.readValue(jsonResponse, CvEtudiantDTO.class);

        assertThat(cvEtudiantDTOResult).isNotNull().satisfies(dto -> {
            assertThat(dto.rejectionComment()).isEqualTo(cvEtudiantDTO.rejectionComment());
            assertThat(dto.fileName()).isEqualTo(cvEtudiantDTO.fileName());
            assertThat(dto.statut()).isEqualTo(cvEtudiantDTO.statut());
        });
    }

    @Test
    void doitRetournePDFAvecStatutOK() throws Exception {
        byte[] contenuCv = "Contenu du CV".getBytes();
        Resource pdf = new ByteArrayResource(contenuCv);
        when(gestionnaireService.telechargerCvParId(1L)).thenReturn(pdf);

        MvcResult mvcResult = mockMvc.perform(get("/gestionnaire/cv/1/download"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PDF))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"cv.pdf\""))
                .andReturn();

        byte[] responseBytes = mvcResult.getResponse().getContentAsByteArray();
        assertThat(responseBytes).isEqualTo(contenuCv);
    }

    @Test
    void doitRetournerNotFoundQuandCvIntrouvable() throws Exception {
        when(gestionnaireService.telechargerCvParId(99L))
                .thenThrow(new CurriculumVitaeIntrouvable());

        mockMvc.perform(get("/gestionnaire/cv/99/download"))
                .andExpect(status().isNotFound());
    }

    @Test
    void doitRetournerNotFoundQuandFichierPhysiqueIntrouvable() throws Exception {
        when(gestionnaireService.telechargerCvParId(1L))
                .thenThrow(new FichierIntrouvableException());

        mockMvc.perform(get("/gestionnaire/cv/1/download"))
                .andExpect(status().isNotFound());
    }

    @Test
    void doitRetournerBadRequestQuandIdEstInvalide() throws Exception {
        mockMvc.perform(get("/gestionnaire/cv/sdsdww/download"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void doitGererFichierVide() throws Exception {
        Resource pdfVide = new ByteArrayResource(new byte[0]);
        when(gestionnaireService.telechargerCvParId(1L)).thenReturn(pdfVide);

        MvcResult mvcResult = mockMvc.perform(get("/gestionnaire/cv/1/download"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(mvcResult.getResponse().getContentAsByteArray()).isEmpty();
    }

    @Test
    void doitRetournerTousLesCvs() throws Exception {
        CvEtudiantDTO cvEtudiantDTO = new CvEtudiantDTO(
                1L,
                etudiantDTO,
                "cv.pdf",
                "application/pdf",
                18L,
                LocalDateTime.now(),
                Statut.EN_ATTENTE,
                ""
        );

        when(gestionnaireService.getTousLesCvs()).thenReturn(List.of(cvEtudiantDTO));

        MvcResult mvcResult = mockMvc.perform(get("/gestionnaire/cvs")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].fileName").value("cv.pdf"))
                .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        List<CvEtudiantDTO> resultat = jsonMapper.readValue(
                jsonResponse,
                new TypeReference<List<CvEtudiantDTO>>() {}
        );

        assertThat(resultat).hasSize(1);
        assertThat(resultat.getFirst().fileName()).isEqualTo("cv.pdf");
    }

    @Test
    void doitRetournerToutesLesOffres() throws Exception {
        OffreDeStageDTO offre = new OffreDeStageDTO(
                1L,
                "Développeur Java",
                "Développement d'une application web",
                25.0,
                null,
                null,
                null,
                null,
                Statut.EN_ATTENTE,
                "offre.pdf",
                null,
                null,
                null,
                null,
                false, null);

        when(gestionnaireService.getToutesLesOffres()).thenReturn(List.of(offre));

        MvcResult mvcResult = mockMvc.perform(get("/gestionnaire/offres/toutes")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Développeur Java"))
                .andExpect(jsonPath("$[0].statut").value("EN_ATTENTE"))
                .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        List<OffreDeStageDTO> resultat = jsonMapper.readValue(
                jsonResponse,
                new TypeReference<List<OffreDeStageDTO>>() {}
        );

        assertThat(resultat).hasSize(1);
        assertThat(resultat.getFirst().title()).isEqualTo("Développeur Java");
    }

    @Test
    void doitRetournerUneOffreParId() throws Exception {
        OffreDeStageDTO offre = new OffreDeStageDTO(
                1L,
                "Développeur Java",
                "Développement d'une application web",
                25.0,
                null,
                null,
                null,
                null,
                Statut.EN_ATTENTE,
                "offre.pdf",
                null,
                null,
                null,
                null,
                false, null);

        when(gestionnaireService.getOffreParId(1L))
                .thenReturn(offre);

        mockMvc.perform(get("/gestionnaire/offres/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Développeur Java"))
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"));
    }

    @Test
    void doitCreerOffreCibleeAvecFichierPdf() throws DateFinAffichageApresDateDebutException, Exception {
        CreationOffreCibleeDTO creationOffreCibleeDTO = new CreationOffreCibleeDTO(
                "Stage Ciblé Java",
                "Description test",
                25.0,
                Departement.INFORMATIQUE,
                LocalDate.of(2029, 10, 1),
                LocalDate.of(2029, 10, 15),
                LocalDate.of(2029, 10, 1).minusDays(15),
                1L,
                1L
        );

        MockMultipartFile offrePart = new MockMultipartFile(
                "offre",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(creationOffreCibleeDTO)
        );
        MockMultipartFile fichierPart = new MockMultipartFile(
                "file",
                "offre.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "contenu du pdf".getBytes()
        );

        when(gestionnaireService.creerOffreCiblee(any(), any())).thenReturn(offreDeStageDTO);

        mockMvc.perform(multipart("/gestionnaire/offres")
                        .file(offrePart)
                        .file(fichierPart))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(offreDeStageDTO.id()))
                .andExpect(jsonPath("$.title").value(offreDeStageDTO.title()))
                .andExpect(jsonPath("$.statut").value(Statut.EN_ATTENTE.name()));
    }

    @Test
    void doitRetournerListeProfesseurs() throws Exception {

        List<ProfesseurDTO> professeurs = List.of(
                new ProfesseurDTO(
                        1L,
                        "Jean",
                        "Dupont",
                        "jean@test.com",
                        "P001",
                        "5141111111",
                        "Informatique",
                        0,
                        null
                ),
                new ProfesseurDTO(
                        2L,
                        "Marie",
                        "Tremblay",
                        "marie@test.com",
                        "P002",
                        "5142222222",
                        "Informatique",
                        0,
                        null
                )
        );

        when(gestionnaireService.getAllProfesseurs())
                .thenReturn(professeurs);

        mockMvc.perform(get("/gestionnaire/professeurs")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Jean"))
                .andExpect(jsonPath("$[0].lastName").value("Dupont"))
                .andExpect(jsonPath("$[0].email").value("jean@test.com"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].firstName").value("Marie"));}

    @Test
    void doitAssignerProfesseurAPlusieursEtudiants() throws Exception {

        List<EtudiantDTO> etudiants = List.of(
                etudiantDTO,
                new EtudiantDTO(
                        2L,
                        "Alex",
                        "Martin",
                        "alex@test.com",
                        "2226253",
                        "5143333333",
                        "INFORMATIQUE",
                        null,
                        StatutEtudiant.EN_RECHERCHE,
                        1L,
                        "Jean Dupont",
                        LocalDateTime.now()
                )
        );

        AssignationProfesseurDTO dto =
                new AssignationProfesseurDTO(List.of(1L, 2L));

        when(gestionnaireService.assignerProfesseur(1L, dto))
                .thenReturn(etudiants);

        String requestBody = jsonMapper.writeValueAsString(dto);

        mockMvc.perform(put("/gestionnaire/etudiant/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].professeurId").value(1))
                .andExpect(jsonPath("$[0].professeurNom").value("Jean"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].professeurId").value(1));
    }

    @Test
    void doitCreerContratAvecSucces() throws Exception {
        ContratDTO contratDTO = new ContratDTO(
                1L,
                1L,
                1L,
                null,
                null,
                null, null);

        when(gestionnaireService.creerContrat(1L)).thenReturn(contratDTO);

        mockMvc.perform(post("/gestionnaire/candidatures/1/contrat")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.candidatureId").value(1L));
    }


    @Test
    void doitSignerUnContrat() throws Exception {
        Long contratId = 1L;
        String motDePasse = "5858";

        LocalDateTime dateSignature = LocalDateTime.now();

        ContratDTO contratDTO = new ContratDTO(
                contratId,
                10L,
                20L,
                dateSignature,
                null,
                null, null);

        when(gestionnaireService.signerContrat(contratId, motDePasse))
                .thenReturn(contratDTO);

        mockMvc.perform(put("/gestionnaire/contrats/{contratId}/signature", contratId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "motDePasse": "5858"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(contratId))
                .andExpect(jsonPath("$.candidatureId").value(10))
                .andExpect(jsonPath("$.gestionnaireId").value(20))
                .andExpect(jsonPath("$.dateSignatureGestionnaire").exists())
                .andExpect(jsonPath("$.dateSignatureEmployeur").doesNotExist())
                .andExpect(jsonPath("$.dateSignatureEtudiant").doesNotExist());

        verify(gestionnaireService).signerContrat(contratId, motDePasse);
    }

    @Test
    void doitRetournerNotFoundQuandContratIntrouvablePourSignature() throws Exception {
        Long contratId = 99L;
        String motDePasse = "5858";

        when(gestionnaireService.signerContrat(contratId, motDePasse))
                .thenThrow(new ContratIntrouvableException());

        mockMvc.perform(put("/gestionnaire/contrats/{contratId}/signature", contratId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "motDePasse": "5858"
                            }
                            """))
                .andExpect(status().isNotFound());

        verify(gestionnaireService).signerContrat(contratId, motDePasse);
    }

    @Test
    void doitRetournerUnauthorizedQuandMotDePasseInvalidePourSignature() throws Exception {
        Long contratId = 1L;
        String motDePasse = "mauvaisMotDePasse";

        when(gestionnaireService.signerContrat(contratId, motDePasse))
                .thenThrow(new MotDePasseInvalideException());

        mockMvc.perform(put("/gestionnaire/contrats/{contratId}/signature", contratId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "motDePasse": "mauvaisMotDePasse"
                            }
                            """))
                .andExpect(status().isUnauthorized());

        verify(gestionnaireService).signerContrat(contratId, motDePasse);
    }

    @Test
    void doitRetournerBadRequestQuandMotDePasseManquantPourSignature() throws Exception {
        mockMvc.perform(put("/gestionnaire/contrats/{contratId}/signature", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "motDePasse": ""
                            }
                            """))
                .andExpect(status().isBadRequest());
    }


    @Test
    void doitRetournerLesEtudiants() throws Exception {
        when(gestionnaireService.getAllEtudiants()).thenReturn(List.of(etudiantDTO));

        mockMvc.perform(get("/gestionnaire/etudiants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(etudiantDTO.id()))
                .andExpect(jsonPath("$[0].firstName").value(etudiantDTO.firstName()));
        verify(gestionnaireService).getAllEtudiants();
    }

    @Test
    void doitRetournerLesEmployeurs() throws Exception {
        EmployeurDTO employeur = EmployeurDTO.empty();
        when(gestionnaireService.getAllEmployeurs()).thenReturn(List.of(employeur));

        mockMvc.perform(get("/gestionnaire/employeurs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(employeur.id()));
        verify(gestionnaireService).getAllEmployeurs();
    }

    @Test
    void doitRetournerLesCandidaturesDuStatutDemande() throws Exception {
        Candidature candidature = new Candidature();
        candidature.setId(10L);
        candidature.setStatut(StatutCandidature.STAGE_TROUVE);
        when(gestionnaireService.getCandidaturesByStatus("STAGE_TROUVE"))
                .thenReturn(List.of(CandidatureDTO.of(candidature)));

        mockMvc.perform(get("/gestionnaire/candidatures/STAGE_TROUVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10L))
                .andExpect(jsonPath("$[0].statut").value("STAGE_TROUVE"));
        verify(gestionnaireService).getCandidaturesByStatus("STAGE_TROUVE");
    }

    @Test
    void doitRetournerLeContratParCandidature() throws Exception {
        ContratDTO contrat = new ContratDTO(20L, 10L, 1L, null, null, null, null);
        when(gestionnaireService.getContratParCandidatureId(10L)).thenReturn(contrat);

        mockMvc.perform(get("/gestionnaire/candidatures/10/contrat"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(20L))
                .andExpect(jsonPath("$.candidatureId").value(10L));
        verify(gestionnaireService).getContratParCandidatureId(10L);
    }

    @Test
    void doitRetourner404PourUnContratIntrouvableParCandidature() throws Exception {
        when(gestionnaireService.getContratParCandidatureId(10L)).thenThrow(new ContratIntrouvableException());

        mockMvc.perform(get("/gestionnaire/candidatures/10/contrat"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("error.contrat_notfound"));
    }

    @Test
    void doitRetournerLEntrevueParCandidature() throws Exception {
        Candidature candidature = new Candidature();
        candidature.setId(10L);
        Entrevue entrevue = new Entrevue();
        entrevue.setId(30L);
        entrevue.setCandidature(candidature);
        when(gestionnaireService.getEntrevueParCandidatureId(10L)).thenReturn(EntrevueDTO.of(entrevue));

        mockMvc.perform(get("/gestionnaire/candidatures/10/entrevue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(30L))
                .andExpect(jsonPath("$.candidatureId").value(10L));
        verify(gestionnaireService).getEntrevueParCandidatureId(10L);
    }

    @Test
    void doitRetourner400QuandLeCvNestPlusEnAttente() throws Exception {
        when(gestionnaireService.approuverCurriculumVitae(1L)).thenThrow(new CurriculumVitaeNonEnAttente());

        mockMvc.perform(put("/gestionnaire/cv/1/approuver"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("error.curriculum_viate_non_en_attente"));
    }

    @Test
    void doitRetourner400QuandLOffreNestPlusEnAttente() throws Exception {
        when(gestionnaireService.approuverOffre(1L)).thenThrow(new OffreNonEnAttenteException());

        mockMvc.perform(put("/gestionnaire/offres/1/approuver"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("error.offre_not_pending"));
    }

    @Test
    void doitRetourner400QuandLeCommentaireDeRefusEstAbsent() throws Exception {
        when(gestionnaireService.refuserOffre(1L, "")).thenThrow(new CommentaireRefusObligatoireException());

        mockMvc.perform(put("/gestionnaire/offres/1/refuser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rejectionComment":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("error.rejection_comment_required"));
    }

    @Test
    void doitRetourner400PourUnStatutDeCandidatureInconnu() throws Exception {
        when(gestionnaireService.getCandidaturesByStatus("INCONNU")).thenThrow(new StatutCandidatureInvalideException());

        mockMvc.perform(get("/gestionnaire/candidatures/INCONNU"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("error.invalid_candidature"));
    }

    @Test
    void doitRetourner409PourUneOffreCibleeAvecStageDejaTrouve() throws Throwable {
        CreationOffreCibleeDTO dto = new CreationOffreCibleeDTO("Stage Java", "Description", 25.0,
                Departement.INFORMATIQUE, LocalDate.now().plusDays(10), LocalDate.now().plusDays(30),
                LocalDate.now().plusDays(5), 1L, 1L);
        MockMultipartFile offre = new MockMultipartFile("offre", "", MediaType.APPLICATION_JSON_VALUE,
                jsonMapper.writeValueAsBytes(dto));
        when(gestionnaireService.creerOffreCiblee(any(), any())).thenThrow(new StageDejaTrouveException());

        mockMvc.perform(multipart("/gestionnaire/offres").file(offre))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("error.internship_found_locked"));
    }

    @Test
    void doitEnvoyerUnRappelDeSignatureDepuisLeGestionnaire() throws Exception {
        when(gestionnaireService.rappelerSignatureContrat(42L)).thenReturn(2);
        mockMvc.perform(post("/gestionnaire/contrats/42/rappel-signature"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().string("2"));
        verify(gestionnaireService).rappelerSignatureContrat(42L);
    }

    @Test
    void doitRetournerLesMetriquesGestionnaire() throws Exception {
        MetricGestionnaireDTO metricDTO = mock(MetricGestionnaireDTO.class);
        when(gestionnaireService.obtenirMetric()).thenReturn(metricDTO);

        mockMvc.perform(get("/gestionnaire/metric")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(gestionnaireService).obtenirMetric();
    }

    @Test
    void doitRetournerBadRequestQuandParametreMetriqueInvalide() throws Exception {
        when(gestionnaireService.obtenirMetric()).thenThrow(new ParametreDonneesInvalideException(ParametreDonneesInvalideException.Code.STATUT_OFFRE_OBLIGATOIRE));

        mockMvc.perform(get("/gestionnaire/metric")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verify(gestionnaireService).obtenirMetric();
    }

    @Test
    void doitRetournerContratsEnAttenteDeSignatureGestionnaire() throws Exception {
        ResumeContratDTO contrat = mock(ResumeContratDTO.class);
        when(gestionnaireService.obtenirContratEnAttenteSignature()).thenReturn(List.of(contrat));

        mockMvc.perform(get("/gestionnaire/contrat/attente-signature")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));

        verify(gestionnaireService).obtenirContratEnAttenteSignature();
    }

    @Test
    void doitRetournerListeVideQuandAucunContratEnAttenteDeSignatureGestionnaire() throws Exception {
        when(gestionnaireService.obtenirContratEnAttenteSignature()).thenReturn(List.of());

        mockMvc.perform(get("/gestionnaire/contrat/attente-signature")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(gestionnaireService).obtenirContratEnAttenteSignature();
    }

    @Test
    void doitRetournerContratsSignesParGestionnaire() throws Exception {
        ResumeContratDTO contrat = mock(ResumeContratDTO.class);
        when(gestionnaireService.obtenirContratSignee()).thenReturn(List.of(contrat));

        mockMvc.perform(get("/gestionnaire/contrat/contrat-signee")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));

        verify(gestionnaireService).obtenirContratSignee();
    }

    @Test
    void doitRetournerListeVideQuandAucunContratSigneParGestionnaire() throws Exception {
        when(gestionnaireService.obtenirContratSignee()).thenReturn(List.of());

        mockMvc.perform(get("/gestionnaire/contrat/contrat-signee")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(gestionnaireService).obtenirContratSignee();
    }
}
