package com.lacouf.rsbjwt.presentation;

import com.lacouf.rsbjwt.exception.utilisateur.AucunGestionnaireTrouver;
import com.lacouf.rsbjwt.exception.utilisateur.EmployeurIntrouvable;
import com.lacouf.rsbjwt.exception.utilisateur.EtudiantIntrouvableException;
import com.lacouf.rsbjwt.model.*;
import com.lacouf.rsbjwt.model.auth.Credentials;
import com.lacouf.rsbjwt.model.auth.Role;
import com.lacouf.rsbjwt.repository.*;
import com.lacouf.rsbjwt.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class DevAuthControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private GestionnaireRepository gestionnaireRepository;

    @MockitoBean
    private EtudiantRepository etudiantRepository;

    @MockitoBean
    private EmployeurRepository employeurRepository;

    @MockitoBean
    private ProfesseurRepository professeurRepository;

    @MockitoBean
    private OffreDeStageRepository offreDeStageRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void init(){
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .build();
    }

    @Test
    void doitRetournerTokenQuandGestionnaireExiste() throws Exception {
        Gestionnaire mockGestionnaire = Gestionnaire.builder()
                .email("gestionnaire@lacouf.com")
                .password("encoded_pass")
                .build();

        String expectedToken = "fake.jwt.token.value";

        when(gestionnaireRepository.findAll()).thenReturn(List.of(mockGestionnaire));
        when(jwtTokenProvider.generateToken(any(Authentication.class))).thenReturn(expectedToken);

        MvcResult mvcResult = mockMvc.perform(post("/api/auth/login/gestionnaire"))
                .andExpect(status().isOk())
                .andReturn();

        String actualToken = mvcResult.getResponse().getContentAsString();
        assertThat(actualToken).isEqualTo(expectedToken);

        verify(gestionnaireRepository).findAll();
        verify(jwtTokenProvider).generateToken(any(Authentication.class));
    }

    @Test
    void doitLancerExceptionQuandAucunGestionnaire()  {
        when(gestionnaireRepository.findAll()).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> mockMvc.perform(post("/api/auth/login/gestionnaire")))
                .hasCauseInstanceOf(AucunGestionnaireTrouver.class);
    }

    // --------------------------------------------------
    // LOGIN ÉTUDIANTS (1 à 5)
    // --------------------------------------------------

    private Etudiant etudiantMock(String matricule, String email) {
        Etudiant etudiant = new Etudiant();
        etudiant.setMatricule(matricule);
        etudiant.setCredentials(new Credentials(email,"password", Role.ETUDIANT));
        return etudiant;
    }

    @Test
    void doitRetournerTokenQuandEtudiantExiste() throws Exception {
        Etudiant etudiant = etudiantMock("6565656", "etudiant1@test.com");
        String expectedToken = "fake.jwt.etudiant1";

        when(etudiantRepository.findByMatricule("6565656")).thenReturn(Optional.of(etudiant));
        when(jwtTokenProvider.generateToken(any(Authentication.class))).thenReturn(expectedToken);

        MvcResult mvcResult = mockMvc.perform(post("/api/auth/login/etudiant"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(mvcResult.getResponse().getContentAsString()).isEqualTo(expectedToken);
        verify(etudiantRepository).save(etudiant);
        verify(jwtTokenProvider).generateToken(any(Authentication.class));
    }

    @Test
    void doitLancerExceptionQuandEtudiant1Introuvable() throws Exception {
        when(etudiantRepository.findByMatricule("6565656")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/login/etudiant"))
                .andExpect(status().isNotFound());
    }

    @Test
    void doitRetournerTokenQuandEtudiant2Existe() throws Exception {
        Etudiant etudiant = etudiantMock("1111111", "etudiant2@test.com");
        String expectedToken = "fake.jwt.etudiant2";

        when(etudiantRepository.findByMatricule("1111111")).thenReturn(Optional.of(etudiant));
        when(jwtTokenProvider.generateToken(any(Authentication.class))).thenReturn(expectedToken);

        MvcResult mvcResult = mockMvc.perform(post("/api/auth/login/etudiant2"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(mvcResult.getResponse().getContentAsString()).isEqualTo(expectedToken);
        verify(etudiantRepository).save(etudiant);
    }

    @Test
    void doitLancerExceptionQuandEtudiant2Introuvable() throws Exception {
        when(etudiantRepository.findByMatricule("1111111")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/login/etudiant2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void doitRetournerTokenQuandEtudiant3Existe() throws Exception {
        Etudiant etudiant = etudiantMock("2222222", "etudiant3@test.com");
        String expectedToken = "fake.jwt.etudiant3";

        when(etudiantRepository.findByMatricule("2222222")).thenReturn(Optional.of(etudiant));
        when(jwtTokenProvider.generateToken(any(Authentication.class))).thenReturn(expectedToken);

        MvcResult mvcResult = mockMvc.perform(post("/api/auth/login/etudiant3"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(mvcResult.getResponse().getContentAsString()).isEqualTo(expectedToken);
        verify(etudiantRepository).save(etudiant);
    }

    @Test
    void doitLancerExceptionQuandEtudiant3Introuvable() throws Exception {
        when(etudiantRepository.findByMatricule("2222222")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/login/etudiant3"))
                .andExpect(status().isNotFound());
    }

    @Test
    void doitRetournerTokenQuandEtudiant4Existe() throws Exception {
        Etudiant etudiant = etudiantMock("4444444", "etudiant4@test.com");
        String expectedToken = "fake.jwt.etudiant4";

        when(etudiantRepository.findByMatricule("4444444")).thenReturn(Optional.of(etudiant));
        when(jwtTokenProvider.generateToken(any(Authentication.class))).thenReturn(expectedToken);

        MvcResult mvcResult = mockMvc.perform(post("/api/auth/login/etudiant4"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(mvcResult.getResponse().getContentAsString()).isEqualTo(expectedToken);
        verify(etudiantRepository).save(etudiant);
    }

    @Test
    void doitRetournerNotFoundQuandEtudiant4Introuvable() throws Exception {
        when(etudiantRepository.findByMatricule("4444444")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/login/etudiant4"))
                .andExpect(status().isNotFound());
    }

    @Test
    void doitRetournerTokenQuandEtudiant5Existe() throws Exception {
        Etudiant etudiant = etudiantMock("1010101", "etudiant5@test.com");
        String expectedToken = "fake.jwt.etudiant5";

        when(etudiantRepository.findByMatricule("1010101")).thenReturn(Optional.of(etudiant));
        when(jwtTokenProvider.generateToken(any(Authentication.class))).thenReturn(expectedToken);

        MvcResult mvcResult = mockMvc.perform(post("/api/auth/login/etudiant5"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(mvcResult.getResponse().getContentAsString()).isEqualTo(expectedToken);
        verify(etudiantRepository).save(etudiant);
    }

    @Test
    void doitRetournerNotFoundQuandEtudiant5Introuvable() throws Exception {
        when(etudiantRepository.findByMatricule("1010101")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/login/etudiant5"))
                .andExpect(status().isNotFound());
    }

    // --------------------------------------------------
    // LOGIN EMPLOYEUR & PROFESSEUR
    // --------------------------------------------------

    @Test
    void doitRetournerTokenQuandEmployeurExiste() throws Exception {
        Employeur employeur = new Employeur();
        employeur.setCredentials(new Credentials("fake.employeur@hotmail.com","password", Role.EMPLOYEUR));
        String expectedToken = "fake.jwt.employeur";

        when(employeurRepository.findAll()).thenReturn(List.of(employeur));
        when(jwtTokenProvider.generateToken(any(Authentication.class))).thenReturn(expectedToken);

        MvcResult mvcResult = mockMvc.perform(post("/api/auth/login/employeur"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(mvcResult.getResponse().getContentAsString()).isEqualTo(expectedToken);
        verify(employeurRepository).save(employeur);
    }

    @Test
    void doitLancerExceptionQuandAucunEmployeur() {
        when(employeurRepository.findAll()).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> mockMvc.perform(post("/api/auth/login/employeur")))
                .hasCauseInstanceOf(EmployeurIntrouvable.class);
    }

    @Test
    void doitRetournerTokenQuandProfesseurExiste() throws Exception {
        Professeur professeur = new Professeur();
        professeur.setCredentials(new Credentials("professeur@test.com","password",Role.PROFESSEUR));
        String expectedToken = "fake.jwt.professeur";

        when(professeurRepository.findAll()).thenReturn(List.of(professeur));
        when(jwtTokenProvider.generateToken(any(Authentication.class))).thenReturn(expectedToken);

        MvcResult mvcResult = mockMvc.perform(post("/api/auth/login/professeur"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(mvcResult.getResponse().getContentAsString()).isEqualTo(expectedToken);
        verify(professeurRepository).save(professeur);
    }

    @Test
    void doitLancerExceptionQuandAucunProfesseur() {
        when(professeurRepository.findAll()).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> mockMvc.perform(post("/api/auth/login/professeur")))
                .hasCauseInstanceOf(EmployeurIntrouvable.class);
    }

    // --------------------------------------------------
    // CRÉATION D'OFFRE DEV
    // --------------------------------------------------

    @Test
    void doitCreerOffreDevAvecSucces() throws Exception {
        Employeur employeur = new Employeur();
        employeur.setCredentials(new Credentials("fake.employeur@hotmail.com","password", Role.EMPLOYEUR));


        when(employeurRepository.findAll()).thenReturn(List.of(employeur));
        when(offreDeStageRepository.save(any(OffreDeStage.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/auth/create/offre"))
                .andExpect(status().isOk());

        verify(offreDeStageRepository).save(any(OffreDeStage.class));
    }

    @Test
    void doitLancerExceptionQuandAucunEmployeurPourCreerOffreDev() {
        when(employeurRepository.findAll()).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> mockMvc.perform(post("/api/auth/create/offre")))
                .hasCauseInstanceOf(EmployeurIntrouvable.class);
    }
}