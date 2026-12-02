package com.lacouf.rsbjwt.presentation;

import com.lacouf.rsbjwt.exception.utilisateur.UtilisateurIntrouvableException;
import com.lacouf.rsbjwt.model.Enum.Saison;
import com.lacouf.rsbjwt.service.SessionService;
import com.lacouf.rsbjwt.service.dto.session.SessionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class SessionControllerTest {

    private static final String BASE_URL = "/session";

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private SessionService sessionService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .build();
    }

    // --------------------------------------------------
    // SESSIONS DISPONIBLES
    // --------------------------------------------------

    @Test
    void obtenirSessions_retourne200AvecListe() throws Exception {
        SessionDTO s1 = new SessionDTO(Saison.AUTOMNE, 2026);
        SessionDTO s2 = new SessionDTO(Saison.HIVER, 2027);
        when(sessionService.getSessionsDisponibles()).thenReturn(List.of(s1, s2));

        mockMvc.perform(get(BASE_URL + "/disponibles")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));

        verify(sessionService).getSessionsDisponibles();
    }

    @Test
    void obtenirSessions_sansDonnees_retourneListeVide() throws Exception {
        when(sessionService.getSessionsDisponibles()).thenReturn(List.of());

        mockMvc.perform(get(BASE_URL + "/disponibles")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(sessionService).getSessionsDisponibles();
    }

    @Test
    void obtenirSessions_utilisateurIntrouvable_retourne404() throws Exception {
        when(sessionService.getSessionsDisponibles())
                .thenThrow(new UtilisateurIntrouvableException());

        mockMvc.perform(get(BASE_URL + "/disponibles")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(sessionService).getSessionsDisponibles();
    }

    // --------------------------------------------------
    // SESSION ACTUELLE
    // --------------------------------------------------

    @Test
    void obtenirSessionActuelle_retourne200() throws Exception {
        SessionDTO sessionActuelle = new SessionDTO(Saison.AUTOMNE, 2026);
        when(sessionService.getSessionActuelle()).thenReturn(sessionActuelle);

        mockMvc.perform(get(BASE_URL + "/actuelle")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").exists());

        verify(sessionService).getSessionActuelle();
    }
}