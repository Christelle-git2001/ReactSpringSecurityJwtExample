package com.lacouf.rsbjwt.service.donnees;

import com.lacouf.rsbjwt.model.Enum.Saison;
import com.lacouf.rsbjwt.model.Etudiant;
import com.lacouf.rsbjwt.model.Professeur;
import com.lacouf.rsbjwt.model.Enum.Departement;
import com.lacouf.rsbjwt.repository.ProfesseurRepository;
import com.lacouf.rsbjwt.service.SessionService;
import com.lacouf.rsbjwt.service.dto.session.SessionDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DonneesProfesseurServiceTest {
    @Mock ProfesseurRepository professeurRepository;
    @Mock
    SessionService sessionService;
    @Mock
    DonneesEtudiantService donneesEtudiantService;
    @InjectMocks DonneesProfesseurService donneesProfesseurService;

    @Test
    void retourneLesProfesseursSousFormeDeDto() {
        var professeur = new Professeur();
        professeur.setId(7L);
        professeur.setFirstName("Toru");
        professeur.setDepartment(Departement.INFORMATIQUE);
        when(professeurRepository.findAll()).thenReturn(List.of(professeur));

        assertThat(donneesProfesseurService.obtenirProfesseurs()).singleElement().satisfies(dto -> {
            assertThat(dto.id()).isEqualTo(7L);
            assertThat(dto.firstName()).isEqualTo("Toru");
            assertThat(dto.department()).isEqualTo(Departement.INFORMATIQUE.getLabel());
        });
    }

    @Test
    void rechercheLesProfesseursSansEtudiants() {
        var professeur = new Professeur();
        professeur.setId(8L);
        professeur.setDepartment(Departement.INFORMATIQUE);
        when(professeurRepository.findByEtudiantsIsEmpty()).thenReturn(List.of(professeur));

        assertThat(donneesProfesseurService.obtenirProfesseursSansEtudiants()).singleElement()
                .satisfies(dto -> assertThat(dto.id()).isEqualTo(8L));
    }

    @Test
    void compteLesProfesseursInscritsDansLaSessionActuelle() {
        SessionDTO session = new SessionDTO(Saison.AUTOMNE, 2026);
        var p1 = new Professeur();
        p1.setId(1L);
        var p2 = new Professeur();
        p2.setId(2L);
        List<Professeur> tous = List.of(p1, p2);

        when(professeurRepository.findAll()).thenReturn(tous);
        when(sessionService.getSessionActuelle()).thenReturn(session);
        when(sessionService.filtrerUtilisateursParSession(tous, Saison.AUTOMNE, 2026))
                .thenReturn(List.of(p1));

        assertThat(donneesProfesseurService.countProfesseurInscritSessionActuelle()).isEqualTo(1L);
    }

    @Test
    void compteLesProfesseursAvecEtudiantDansLaSessionActuelle() {
        SessionDTO session = new SessionDTO(Saison.AUTOMNE, 2026);
        var etudiant = new Etudiant();
        etudiant.setId(10L);

        var p1 = new Professeur();
        p1.setId(1L);
        p1.setDepartment(Departement.INFORMATIQUE);
        p1.setEtudiants(List.of(etudiant));

        List<Professeur> tousLesProfs = List.of(p1);

        when(professeurRepository.findAll()).thenReturn(tousLesProfs);
        when(sessionService.getSessionActuelle()).thenReturn(session);
        when(sessionService.filtrerUtilisateursParSession(tousLesProfs, Saison.AUTOMNE, 2026))
                .thenReturn(tousLesProfs);
        when(donneesEtudiantService.filtrerUtilisateurParSessionActuelle(List.of(etudiant)))
                .thenReturn(List.of(etudiant));

        assertThat(donneesProfesseurService.countProfesseurAvecEtudiantSessionActuelle()).isEqualTo(1L);
    }

    @Test
    void compteLesProfesseursSansEtudiantDansLaSessionActuelle() {
        SessionDTO session = new SessionDTO(Saison.AUTOMNE, 2026);
        var p1 = new Professeur();
        p1.setId(1L);
        p1.setDepartment(Departement.INFORMATIQUE);
        p1.setEtudiants(List.of());

        List<Professeur> tousLesProfs = List.of(p1);

        when(professeurRepository.findAll()).thenReturn(tousLesProfs);
        when(sessionService.getSessionActuelle()).thenReturn(session);
        when(sessionService.filtrerUtilisateursParSession(tousLesProfs, Saison.AUTOMNE, 2026))
                .thenReturn(tousLesProfs);
        when(donneesEtudiantService.filtrerUtilisateurParSessionActuelle(List.of()))
                .thenReturn(List.of());

        assertThat(donneesProfesseurService.countProfesseurSansEtudiantSessionActuelle()).isEqualTo(1L);
    }

    @Test
    void compterMoyenneEtudiantParProfesseurRetourneZeroQuandAucunProfesseurDansLaSession() {
        SessionDTO session = new SessionDTO(Saison.AUTOMNE, 2026);
        var p1 = new Professeur();
        p1.setId(1L);
        List<Professeur> tous = List.of(p1);

        when(professeurRepository.findAll()).thenReturn(tous);
        when(sessionService.getSessionActuelle()).thenReturn(session);
        when(sessionService.filtrerUtilisateursParSession(tous, Saison.AUTOMNE, 2026))
                .thenReturn(List.of());

        assertThat(donneesProfesseurService.compterMoyenneEtudiantParProfesseur()).isEqualTo(0L);
    }

    @Test
    void compterMoyenneEtudiantParProfesseurCalculeLaMoyenneArrondieDansLaSession() {
        SessionDTO session = new SessionDTO(Saison.AUTOMNE, 2026);
        var etudiantsP1 = List.of(new Etudiant(), new Etudiant(), new Etudiant());
        var etudiantsP2 = List.of(new Etudiant(), new Etudiant());

        var p1 = new Professeur();
        p1.setId(1L);
        p1.setDepartment(Departement.INFORMATIQUE);
        p1.setEtudiants(etudiantsP1);

        var p2 = new Professeur();
        p2.setId(2L);
        p2.setDepartment(Departement.INFORMATIQUE);
        p2.setEtudiants(etudiantsP2);

        List<Professeur> tous = List.of(p1, p2);
        when(professeurRepository.findAll()).thenReturn(tous);
        when(sessionService.getSessionActuelle()).thenReturn(session);
        when(sessionService.filtrerUtilisateursParSession(tous, Saison.AUTOMNE, 2026))
                .thenReturn(tous);
        when(donneesEtudiantService.filtrerUtilisateurParSessionActuelle(etudiantsP1))
                .thenReturn(etudiantsP1);
        when(donneesEtudiantService.filtrerUtilisateurParSessionActuelle(etudiantsP2))
                .thenReturn(etudiantsP2);

        assertThat(donneesProfesseurService.compterMoyenneEtudiantParProfesseur()).isEqualTo(3L);
    }
}